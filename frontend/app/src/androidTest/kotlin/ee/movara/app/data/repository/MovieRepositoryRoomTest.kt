package ee.movara.app.data.repository

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import ee.movara.app.data.local.MovaraDatabase
import ee.movara.app.data.local.MovieListType
import ee.movara.app.data.local.SavedMovieEntity
import ee.movara.app.data.remote.tmdbJson
import ee.movara.app.domain.model.Movie
import ee.movara.app.domain.model.MovieLists
import java.io.IOException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.json.JSONObject
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import kotlin.time.Duration.Companion.seconds

@RunWith(AndroidJUnit4::class)
class MovieRepositoryRoomTest {
  private val context: Context = ApplicationProvider.getApplicationContext()

  private fun repository(api: FakeTmdbApiService, db: MovaraDatabase) =
    DefaultMovieRepository(api, db.tmdbCacheDao(), db.savedMovieDao())

  @Test
  fun successfulResponsesAreStoredInRoomAndAvailableOffline() = runBlocking {
    val db = Room.inMemoryDatabaseBuilder(context, MovaraDatabase::class.java).build()
    try {
      val api = FakeTmdbApiService()
      val repository = repository(api, db)
      val fresh = repository.searchMovies("Matrix") as RepositoryResult.Success
      val entry = requireNotNull(db.tmdbCacheDao().get("search:matrix:1"))
      val serialized = tmdbJson.decodeFromString<ee.movara.app.data.remote.MoviePageDto>(entry.responseJson)
      assertEquals(603, serialized.results.single().id)
      assertEquals(fresh.fetchedAt, entry.fetchedAt)

      repository.searchMovies("Alien")
      repository.searchMovies("Matrix", 2)
      repository.moviesInGenre(28)
      repository.moviesInGenre(35)
      repository.moviesInGenre(28, 2)
      repository.trendingMovies()
      repository.recommendedMovies(603)
      repository.movieDetails(603)
      val before = db.tmdbCacheDao().get("search:matrix:1")

      api.failure = IOException()
      // A new repository proves that fallback uses Room rather than instance memory.
      val offline = repository(api, db)
      val cached = offline.searchMovies(" MATRIX ") as RepositoryResult.Success
      assertEquals(DataSource.CACHE, cached.source)
      assertEquals(fresh.data, cached.data)
      assertEquals(before, db.tmdbCacheDao().get("search:matrix:1"))
      for (result in listOf(
        offline.searchMovies("Alien"), offline.searchMovies("matrix", 2),
        offline.moviesInGenre(28), offline.moviesInGenre(35), offline.moviesInGenre(28, 2),
        offline.trendingMovies(), offline.recommendedMovies(603), offline.movieDetails(603)
      )) {
        assertEquals(DataSource.CACHE, (result as RepositoryResult.Success).source)
      }
      assertTrue(offline.searchMovies("Uncached") is RepositoryResult.Error)
      assertTrue(offline.moviesInGenre(99) is RepositoryResult.Error)
      assertTrue(offline.searchMovies("matrix", 3) is RepositoryResult.Error)
    } finally {
      db.close()
    }
  }

  @Test
  fun savedListsExposeDomainMoviesCountsMembershipAndReactiveUpdates() = runBlocking {
    val db = Room.inMemoryDatabaseBuilder(context, MovaraDatabase::class.java).build()
    try {
      val repository = repository(FakeTmdbApiService(), db)
      val matrix = Movie(603, "The Matrix", "/matrix.jpg", 1999)
      assertEquals(emptyList<Movie>(), (repository.observeLikedMovies().first() as RepositoryResult.Success).data)
      val update = async(Dispatchers.IO) {
        withTimeout(10.seconds) {
          repository.observeLikedMovies().filter {
            it is RepositoryResult.Success && it.data.isNotEmpty()
          }.first()
        }
      }
      for (list in MovieListType.entries) {
        assertTrue(repository.saveMovie(matrix, list) is RepositoryResult.Success)
      }
      assertEquals(listOf(matrix), (update.await() as RepositoryResult.Success).data)
      assertEquals(emptyList<Movie>(), (repository.observeWatchLaterMovies().first() as RepositoryResult.Success).data)
      assertEquals(1, (repository.observeCount(MovieListType.LIKED).first() as RepositoryResult.Success).data)
      assertEquals(true, (repository.observeMembership(603, MovieListType.LIKED).first() as RepositoryResult.Success).data)

      repository.saveMovie(matrix.copy(title = "Updated"), MovieListType.LIKED)
      assertEquals(1, (repository.observeCount(MovieListType.LIKED).first() as RepositoryResult.Success).data)
      assertEquals("Updated", (repository.observeLikedMovies().first() as RepositoryResult.Success).data.single().title)
      repository.removeMovie(603, MovieListType.LIKED)
      assertEquals(false, (repository.observeMembership(603, MovieListType.LIKED).first() as RepositoryResult.Success).data)
      assertEquals(0, (repository.observeCount(MovieListType.LIKED).first() as RepositoryResult.Success).data)
      assertEquals(listOf(matrix), (repository.observeWatchedMovies().first() as RepositoryResult.Success).data)
      assertEquals(emptyList<Movie>(), (repository.observeWatchLaterMovies().first() as RepositoryResult.Success).data)
      // Saving a list entry must never add or replace a TMDB cache entry.
      assertNull(db.tmdbCacheDao().get("details:603"))
    } finally {
      db.close()
    }
  }

  @Test
  fun cachedPagesAndDetailsSurvivePersistentDatabaseReopening() = runBlocking {
    val name = "repository-reopen-${System.nanoTime()}.db"
    fun open() = Room.databaseBuilder(context, MovaraDatabase::class.java, name)
      .addMigrations(MovaraDatabase.MIGRATION_1_2).build()
    try {
      val api = FakeTmdbApiService()
      val first = open()
      val expectedPage: Any?
      val expectedDetails: Any?
      try {
        val repository = repository(api, first)
        assertTrue(repository.saveMovie(Movie(603, "The Matrix", null, 1999), MovieListType.WATCHED)
          is RepositoryResult.Success)
        expectedPage = (repository.trendingMovies() as RepositoryResult.Success).data
        expectedDetails = (repository.movieDetails(603) as RepositoryResult.Success).data
      } finally {
        first.close()
      }
      api.failure = IOException()
      val reopened = open()
      try {
        val repository = repository(api, reopened)
        val page = repository.trendingMovies() as RepositoryResult.Success
        val details = repository.movieDetails(603) as RepositoryResult.Success
        assertEquals(expectedPage, page.data)
        assertEquals(expectedDetails, details.data)
        assertEquals(DataSource.CACHE, page.source)
        assertEquals(DataSource.CACHE, details.source)
        val lists = (repository.observeLists().first() as RepositoryResult.Success).data
        assertEquals(listOf(603), lists.watched.map { it.id })
        assertTrue(lists.watchLater.isEmpty())
      } finally {
        reopened.close()
      }
    } finally {
      context.deleteDatabase(name)
    }
  }

  @Test
  fun markingWatchedRemovesWatchLaterButKeepsLiked() = runBlocking {
    val db = Room.inMemoryDatabaseBuilder(
      context,
      MovaraDatabase::class.java
    ).build()

    try {
      val repository = repository(FakeTmdbApiService(), db)
      val movie = Movie(603, "The Matrix", "/matrix.jpg", 1999)

      assertTrue(
        repository.saveMovie(movie, MovieListType.LIKED)
                is RepositoryResult.Success
      )
      assertTrue(
        repository.saveMovie(movie, MovieListType.WATCH_LATER)
                is RepositoryResult.Success
      )

      // Kontrollime, et Watch Lateri kirje oli enne olemas.
      assertEquals(
        listOf(movie),
        (repository.observeWatchLaterMovies().first()
                as RepositoryResult.Success).data
      )

      assertTrue(
        repository.saveMovie(movie, MovieListType.WATCHED)
                is RepositoryResult.Success
      )

      assertEquals(
        emptyList<Movie>(),
        (repository.observeWatchLaterMovies().first()
                as RepositoryResult.Success).data
      )
      assertEquals(
        listOf(movie),
        (repository.observeWatchedMovies().first()
                as RepositoryResult.Success).data
      )
      assertEquals(
        listOf(movie),
        (repository.observeLikedMovies().first()
                as RepositoryResult.Success).data
      )
    } finally {
      db.close()
    }
  }

  @Test
  fun unmarkingWatchedDoesNotRestoreWatchLater() = runBlocking {
    val db = Room.inMemoryDatabaseBuilder(context, MovaraDatabase::class.java).build()
    try {
      val repository = repository(FakeTmdbApiService(), db)
      val movie = Movie(603, "The Matrix", null, 1999)
      assertTrue(repository.saveMovie(movie, MovieListType.WATCH_LATER) is RepositoryResult.Success)
      assertTrue(repository.saveMovie(movie, MovieListType.WATCHED) is RepositoryResult.Success)
      assertTrue(repository.removeMovie(movie.id, MovieListType.WATCHED) is RepositoryResult.Success)
      val lists = (repository.observeLists().first() as RepositoryResult.Success).data
      assertTrue(lists.watched.isEmpty())
      assertTrue(lists.watchLater.isEmpty())
      assertEquals(false, (repository.observeMembership(movie.id, MovieListType.WATCHED).first()
        as RepositoryResult.Success).data)
    } finally {
      db.close()
    }
  }

  @Test
  fun listSnapshotsReactToWatchedUpdate() = runBlocking {
    val db = Room.inMemoryDatabaseBuilder(context, MovaraDatabase::class.java).build()
    try {
      val repository = repository(FakeTmdbApiService(), db)
      val movie = Movie(603, "The Matrix", null, 1999)
      assertTrue(repository.saveMovie(movie, MovieListType.LIKED) is RepositoryResult.Success)
      assertTrue(repository.saveMovie(movie, MovieListType.WATCH_LATER) is RepositoryResult.Success)
      val snapshots = Channel<MovieLists>(Channel.UNLIMITED)
      val observer = launch {
        repository.observeLists().collect { result ->
          assertTrue(result is RepositoryResult.Success)
          snapshots.send((result as RepositoryResult.Success).data)
        }
      }
      try {
        withTimeout(10.seconds) {
          // Wait for this collector's initial query before changing the database.
          val initial = snapshots.receive()
          assertEquals(listOf(movie), initial.liked)
          assertEquals(listOf(movie), initial.watchLater)
          assertTrue(initial.watched.isEmpty())

          assertTrue(repository.saveMovie(movie, MovieListType.WATCHED) is RepositoryResult.Success)
          var snapshot: MovieLists
          do {
            snapshot = snapshots.receive()
            assertEquals(listOf(movie), snapshot.liked)
            // Check every emission, including any intermediate invalidation.
            assertFalse(snapshot.watched.isNotEmpty() && snapshot.watchLater.isNotEmpty())
          } while (snapshot.watched.isEmpty())
          assertEquals(listOf(movie), snapshot.watched)
          assertTrue(snapshot.watchLater.isEmpty())
        }
      } finally {
        observer.cancel()
        observer.join()
        snapshots.close()
      }
    } finally {
      db.close()
    }
  }

  @Test
  fun failedWatchLaterRemovalRollsBackWatchedInsert() = runBlocking(Dispatchers.IO) {
    val db = Room.inMemoryDatabaseBuilder(context, MovaraDatabase::class.java).build()
    try {
      val repository = repository(FakeTmdbApiService(), db)
      val movie = Movie(603, "The Matrix", null, 1999)
      assertTrue(repository.saveMovie(movie, MovieListType.LIKED) is RepositoryResult.Success)
      assertTrue(repository.saveMovie(movie, MovieListType.WATCH_LATER) is RepositoryResult.Success)
      val before = (repository.observeLists().first() as RepositoryResult.Success).data
      assertEquals(listOf(movie), before.liked)
      assertEquals(listOf(movie), before.watchLater)
      assertTrue(before.watched.isEmpty())
      // Force the second operation to fail, proving the first is rolled back too.
      db.openHelper.writableDatabase.execSQL("""
        CREATE TRIGGER reject_watch_later_removal BEFORE DELETE ON saved_movie
        WHEN OLD.listType = 'WATCH_LATER'
        BEGIN SELECT RAISE(ABORT, 'test failure'); END
      """.trimIndent())
      val result = repository.saveMovie(movie, MovieListType.WATCHED) as RepositoryResult.Error
      assertEquals(ErrorCategory.DATABASE, result.category)
      val lists = (repository.observeLists().first() as RepositoryResult.Success).data
      // Without @Transaction, WATCHED remains inserted after the DELETE fails.
      assertEquals(before, lists)
    } finally {
      db.close()
    }
  }

  @Test
  fun failedDeletionPreservesSavedListsAndCanBeRetried() = runBlocking(Dispatchers.IO) {
    val db = Room.inMemoryDatabaseBuilder(context, MovaraDatabase::class.java).build()
    try {
      val repository = repository(FakeTmdbApiService(), db)
      val movie = Movie(603, "The Matrix", "/matrix.jpg", 1999)
      for (list in listOf(MovieListType.LIKED, MovieListType.WATCHED)) {
        assertTrue(repository.saveMovie(movie, list) is RepositoryResult.Success)
      }
      val before = (repository.observeLists().first() as RepositoryResult.Success).data
      db.openHelper.writableDatabase.execSQL("""
        CREATE TRIGGER reject_liked_removal BEFORE DELETE ON saved_movie
        WHEN OLD.listType = 'LIKED'
        BEGIN SELECT RAISE(ABORT, 'test failure'); END
      """.trimIndent())

      val failure = repository.removeMovie(movie.id, MovieListType.LIKED) as RepositoryResult.Error
      assertEquals(ErrorCategory.DATABASE, failure.category)
      assertEquals(before, (repository.observeLists().first() as RepositoryResult.Success).data)

      db.openHelper.writableDatabase.execSQL("DROP TRIGGER reject_liked_removal")
      assertTrue(repository.removeMovie(movie.id, MovieListType.LIKED) is RepositoryResult.Success)
      val after = (repository.observeLists().first() as RepositoryResult.Success).data
      assertTrue(after.liked.isEmpty())
      assertEquals(before.watched, after.watched)
      assertEquals(before.watchLater, after.watchLater)
    } finally {
      db.close()
    }
  }

  @Test
  fun migrationFromExportedVersionOnePreservesAllSavedLists() = runBlocking(Dispatchers.IO) {
    val name = "repository-migration-${System.nanoTime()}.db"
    // Include shared memberships, nullable metadata, Unicode and distinct sort timestamps.
    val expected = MovieListType.entries.flatMap { list ->
      listOf(
        SavedMovieEntity(603, "The Matrix", "/matrix.jpg", 1999, list, 123L),
        SavedMovieEntity(550, "Amélie: 'café edition'", null, null, list, 456L)
      )
    }
    fun open() = Room.databaseBuilder(context, MovaraDatabase::class.java, name)
      .addMigrations(MovaraDatabase.MIGRATION_1_2).build()
    try {
      // Build the actual committed v1 schema, including its Room identity and indices.
      val assetContext = InstrumentationRegistry.getInstrumentation().context
      val schema = assetContext.assets.open("ee.movara.app.data.local.MovaraDatabase/1.json")
        .bufferedReader().use { JSONObject(it.readText()).getJSONObject("database") }
      context.openOrCreateDatabase(name, Context.MODE_PRIVATE, null).use { old ->
        val entities = schema.getJSONArray("entities")
        for (i in 0 until entities.length()) {
          val entity = entities.getJSONObject(i)
          val table = entity.getString("tableName")
          old.execSQL(entity.getString("createSql").replace("${'$'}{TABLE_NAME}", table))
          val indices = entity.getJSONArray("indices")
          for (j in 0 until indices.length()) {
            old.execSQL(indices.getJSONObject(j).getString("createSql").replace("${'$'}{TABLE_NAME}", table))
          }
        }
        val setup = schema.getJSONArray("setupQueries")
        for (i in 0 until setup.length()) old.execSQL(setup.getString(i))
        for (entry in expected) {
          old.execSQL(
            "INSERT INTO saved_movie (tmdbId, title, posterPath, year, listType, addedAt) VALUES (?, ?, ?, ?, ?, ?)",
            arrayOf<Any?>(
              entry.tmdbId, entry.title, entry.posterPath, entry.year, entry.listType.name, entry.addedAt
            )
          )
        }
        old.version = 1
      }
      // Room opens v1, executes the production migration and validates the whole v2 schema.
      val migrated = open()
      val cachedDetails: ee.movara.app.data.local.TmdbCacheEntity
      try {
        val api = FakeTmdbApiService()
        val repository = repository(api, migrated)
        for (list in MovieListType.entries) {
          val entries = migrated.savedMovieDao().observeMovies(list).first()
          assertEquals(expected.filter { it.listType == list }.sortedByDescending { it.addedAt }, entries)
          assertEquals(2, migrated.savedMovieDao().observeCount(list).first())
        }
        assertEquals(2, migrated.openHelper.writableDatabase.version)
        assertNull(migrated.tmdbCacheDao().get("details:603"))
        assertTrue(repository.movieDetails(603) is RepositoryResult.Success)
        cachedDetails = requireNotNull(migrated.tmdbCacheDao().get("details:603"))
      } finally {
        migrated.close()
      }

      // Reopening v2 must retain both the migrated rows and newly written cache.
      val reopened = open()
      try {
        assertEquals(expected.toSet(), reopened.savedMovieDao().observeAllMovies().first().toSet())
        assertEquals(expected.size, reopened.savedMovieDao().observeAllMovies().first().size)
        assertEquals(cachedDetails, reopened.tmdbCacheDao().get("details:603"))
      } finally {
        reopened.close()
      }
    } finally {
      context.deleteDatabase(name)
    }
  }
}
