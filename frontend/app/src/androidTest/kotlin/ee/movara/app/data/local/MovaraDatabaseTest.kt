package ee.movara.app.data.local

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class MovaraDatabaseTest {

    private val context: Context =
        ApplicationProvider.getApplicationContext()

    private fun movie(
        id: Int,
        type: MovieListType,
        time: Long
    ) = SavedMovieEntity(
        tmdbId = id,
        title = "Movie $id",
        posterPath = null,
        year = null,
        listType = type,
        addedAt = time
    )

    @Test
    fun listsHaveCorrectOrderCountsAndIndependentMemberships() = runBlocking {
        val database = Room.inMemoryDatabaseBuilder(
            context,
            MovaraDatabase::class.java
        ).build()

        try {
            val dao = database.savedMovieDao()

            dao.upsert(movie(603, MovieListType.LIKED, 100L))
            dao.upsert(movie(604, MovieListType.LIKED, 200L))
            dao.upsert(movie(603, MovieListType.WATCHED, 300L))

            assertEquals(
                listOf(604, 603),
                dao.observeMovies(MovieListType.LIKED)
                    .first()
                    .map { it.tmdbId }
            )

            assertEquals(
                2,
                dao.observeCount(MovieListType.LIKED).first()
            )
            assertEquals(
                1,
                dao.observeCount(MovieListType.WATCHED).first()
            )
            assertEquals(
                0,
                dao.observeCount(MovieListType.WATCH_LATER).first()
            )

            // Updating an existing entry must not create a duplicate.
            dao.upsert(
                movie(603, MovieListType.LIKED, 400L)
                    .copy(title = "Updated title")
            )

            val liked = dao.observeMovies(MovieListType.LIKED).first()
            assertEquals(2, liked.size)
            assertEquals(603, liked.first().tmdbId)
            assertEquals("Updated title", liked.first().title)

            // Removing from one list must preserve the other membership.
            dao.remove(603, MovieListType.LIKED)

            assertEquals(
                listOf(604),
                dao.observeMovies(MovieListType.LIKED)
                    .first()
                    .map { it.tmdbId }
            )
            assertEquals(
                listOf(603),
                dao.observeMovies(MovieListType.WATCHED)
                    .first()
                    .map { it.tmdbId }
            )
            assertEquals(
                1,
                dao.observeCount(MovieListType.LIKED).first()
            )
        } finally {
            database.close()
        }
    }

    @Test
    fun savedMovieSurvivesDatabaseReopening() = runBlocking {
        val name = "room-test-${System.nanoTime()}.db"
        val original = movie(603, MovieListType.LIKED, 100L)
        val updated = original.copy(title = "Amélie: 'updated'", posterPath = "/poster.jpg", year = 2001)
        val watched = movie(603, MovieListType.WATCHED, 200L)
        val watchLater = movie(550, MovieListType.WATCH_LATER, 300L)
        val removed = movie(999, MovieListType.LIKED, 400L)
        val expected = listOf(watchLater, watched, updated)

        try {
            val firstDatabase = Room.databaseBuilder(
                context,
                MovaraDatabase::class.java,
                name
            ).build()

            try {
                val dao = firstDatabase.savedMovieDao()
                for (entry in listOf(original, watched, watchLater, removed)) {
                    dao.upsert(entry)
                }
                dao.upsert(updated)
                dao.remove(removed.tmdbId, removed.listType)
            } finally {
                firstDatabase.close()
            }

            repeat(2) {
                val reopenedDatabase = Room.databaseBuilder(
                    context,
                    MovaraDatabase::class.java,
                    name
                ).build()

                try {
                    val dao = reopenedDatabase.savedMovieDao()
                    assertEquals(expected, dao.observeAllMovies().first())
                    for (type in MovieListType.entries) {
                        assertEquals(1, dao.observeCount(type).first())
                    }
                    assertEquals(false, dao.observeMembership(removed.tmdbId, removed.listType).first())
                } finally {
                    reopenedDatabase.close()
                }
            }
        } finally {
            context.deleteDatabase(name)
        }
    }
}