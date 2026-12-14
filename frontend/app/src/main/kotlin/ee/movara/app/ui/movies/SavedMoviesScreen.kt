package ee.movara.app.ui.movies

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import kotlinx.coroutines.launch
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import ee.movara.app.R
import ee.movara.app.data.local.MovieListType
import ee.movara.app.domain.model.Movie
import ee.movara.app.ui.components.MovieRow
import ee.movara.app.ui.components.MovieAction
import ee.movara.app.ui.components.MovieActionButton
import ee.movara.app.ui.components.EmptyState
import ee.movara.app.ui.components.PulsingPlaceholder
import ee.movara.app.ui.layout.LocalScreenLayout
import ee.movara.app.ui.theme.*

internal val MovieListType.label: String
  get() = when (this) {
    MovieListType.LIKED -> "Liked"
    MovieListType.WATCH_LATER -> "Watch Later"
    MovieListType.WATCHED -> "Watched"
  }

@Composable
fun SavedMoviesScreen(
  state: MovieListsUiState,
  onMembershipChange: (Movie, MovieListType, Boolean) -> Unit,
  onOpenMovie: (Int) -> Unit,
  onAbout: () -> Unit,
  onRetry: () -> Unit
) {
  var selected by rememberSaveable { mutableStateOf(MovieListType.LIKED) }
  val tabStates = rememberSaveableStateHolder()
  val layout = LocalScreenLayout.current
  Box(Modifier.fillMaxSize()) {
    val columns = layout.savedMovieColumns
    val margin = layout.screenMargin
    Column(
      Modifier.fillMaxSize().padding(horizontal = margin).padding(top = 16.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
      Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(stringResource(R.string.my_movies_title), Modifier.weight(1f), style = MaterialTheme.typography.displayMedium)
        IconButton(onClick = onAbout) {
          Icon(painterResource(R.drawable.ic_ui_info), contentDescription = stringResource(R.string.about_title))
        }
      }
      SavedMoviesTabs(state, selected) { selected = it }
      val movies = state.lists.movies(selected)
      // Each tab retains its own scroll position, including after opening movie details.
      tabStates.SaveableStateProvider(selected.name) {
        when {
          state.isLoading -> {
            val loadingLabel = stringResource(R.string.my_movies_loading)
            LazyVerticalGrid(
              columns = GridCells.Fixed(columns),
              modifier = Modifier.weight(1f).semantics { contentDescription = loadingLabel },
              horizontalArrangement = Arrangement.spacedBy(16.dp),
              verticalArrangement = Arrangement.spacedBy(16.dp),
              contentPadding = PaddingValues(bottom = margin)
            ) {
              items(6) { PulsingPlaceholder(Modifier.fillMaxWidth().height(96.dp)) }
            }
          }
          state.storageError != null -> {
            Column(
              Modifier.weight(1f).fillMaxWidth(),
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.Center
            ) {
              EmptyState(stringResource(R.string.my_movies_storage_error))
              TextButton(onClick = onRetry) { Text(stringResource(R.string.home_retry)) }
            }
          }
          movies.isEmpty() -> {
            Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
              EmptyState(
                message = stringResource(when (selected) {
                  MovieListType.LIKED -> R.string.my_movies_empty_liked
                  MovieListType.WATCH_LATER -> R.string.my_movies_empty_watch_later
                  MovieListType.WATCHED -> R.string.my_movies_empty_watched
                }),
                iconRes = when (selected) {
                  MovieListType.LIKED -> R.drawable.ic_ui_favorite_outline
                  MovieListType.WATCH_LATER -> R.drawable.ic_ui_bookmark_outline
                  MovieListType.WATCHED -> R.drawable.ic_ui_visibility
                }
              )
            }
          }
          else -> {
            LazyVerticalGrid(
              columns = GridCells.Fixed(columns),
              modifier = Modifier.weight(1f),
              contentPadding = PaddingValues(bottom = margin),
              horizontalArrangement = Arrangement.spacedBy(16.dp),
              verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
              items(movies, key = { it.id }) { movie ->
                SavedMovieItem(movie, selected, state, onOpenMovie, onMembershipChange)
              }
            }
          }
        }
      }
    }
  }
}

@Composable
internal fun SavedMoviesTabs(
  state: MovieListsUiState,
  selected: MovieListType,
  onSelect: (MovieListType) -> Unit
) {
  val scroll = rememberScrollState()
  val scope = rememberCoroutineScope()
  val requesters = remember { MovieListType.entries.associateWith { BringIntoViewRequester() } }
  // Also reveal a restored selection and keep it visible after a size/count change.
  LaunchedEffect(selected, scroll.maxValue) {
    requesters.getValue(selected).bringIntoView()
  }
  val textMeasurer = rememberTextMeasurer()
  val density = LocalDensity.current
  val labelStyle = MaterialTheme.typography.labelSmall
  // Keep whole words and counts readable at large font scales. Only scroll when
  // even wrapping at word boundaries cannot fit three equal touch targets.
  val minimumTabWidth = with(density) {
    MovieListType.entries.flatMap { type ->
      type.label.split(" ") + if (state.isLoading) "…" else state.lists.movies(type).size.toString()
    }.maxOf { text ->
      textMeasurer.measure(text, style = labelStyle, softWrap = false).size.width
    }.toDp() + 9.dp // Extra slack for each 4.dp padding side rounding separately.
  }.coerceAtLeast(48.dp)
  BoxWithConstraints(Modifier.fillMaxWidth()) {
    val rowWidth = maxOf(maxWidth, minimumTabWidth * MovieListType.entries.size + 16.dp)
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
      Row(
        Modifier.testTag("saved_movies_tabs").fillMaxWidth()
          .horizontalScroll(scroll).width(rowWidth).selectableGroup().height(IntrinsicSize.Min),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        MovieListType.entries.forEach { type ->
          val active = selected == type
          Surface(
            modifier = Modifier.weight(1f).bringIntoViewRequester(requesters.getValue(type))
              .fillMaxHeight().sizeIn(minWidth = 48.dp, minHeight = 48.dp)
              .selectable(
                selected = active,
                role = Role.Tab,
                onClick = {
                  onSelect(type)
                  scope.launch { requesters.getValue(type).bringIntoView() }
                }
              ),
            shape = RoundedCornerShape(8.dp),
            color = if (active) MovaraGold else MovaraSurface,
            contentColor = if (active) MovaraBackground else MovaraTextSecondary,
            border = BorderStroke(1.dp, if (active) MovaraGold else MovaraBorder)
          ) {
            Column(
              Modifier.padding(horizontal = 4.dp, vertical = 8.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.SpaceBetween
            ) {
              Text(type.label, Modifier.fillMaxWidth(), style = labelStyle, maxLines = 2, textAlign = TextAlign.Center)
              Text(
                if (state.isLoading) "…" else state.lists.movies(type).size.toString(),
                modifier = Modifier.fillMaxWidth(),
                style = labelStyle,
                textAlign = TextAlign.Center,
                maxLines = 1,
                softWrap = false
              )
            }
          }
        }
      }
      if (scroll.maxValue > 0) {
        // A persistent track and thumb reveal overflow even when the next tab is offscreen.
        Canvas(Modifier.testTag("saved_movies_tabs_scrollbar").fillMaxWidth().height(4.dp)) {
          val total = scroll.viewportSize + scroll.maxValue
          val thumbWidth = size.width * scroll.viewportSize / total
          val fraction = scroll.value.toFloat() / scroll.maxValue
          val position = if (layoutDirection == LayoutDirection.Rtl) 1f - fraction else fraction
          drawRoundRect(MovaraBorder, cornerRadius = CornerRadius(size.height / 2))
          drawRoundRect(
            MovaraGold,
            topLeft = Offset((size.width - thumbWidth) * position, 0f),
            size = Size(thumbWidth, size.height),
            cornerRadius = CornerRadius(size.height / 2)
          )
        }
      }
    }
  }
}

@Composable
private fun SavedMovieItem(
  movie: Movie,
  selected: MovieListType,
  state: MovieListsUiState,
  onOpenMovie: (Int) -> Unit,
  onMembershipChange: (Movie, MovieListType, Boolean) -> Unit
) {
  MovieRow(
    movie = movie,
    onClick = { onOpenMovie(movie.id) },
    actions = if (selected == MovieListType.WATCH_LATER) {
      {
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          MovieActionButton(
            action = MovieAction.WATCHED,
            isSelected = false,
            onClick = { onMembershipChange(movie, MovieListType.WATCHED, true) },
            enabled = state.actionsEnabled && movie.id !in state.pendingIds
          )
          IconButton(
            onClick = { onMembershipChange(movie, MovieListType.WATCH_LATER, false) },
            enabled = state.actionsEnabled && movie.id !in state.pendingIds
          ) {
            Icon(
              painterResource(R.drawable.ic_ui_close),
              stringResource(R.string.my_movies_remove, movie.title),
              Modifier.size(20.dp)
            )
          }
        }
      }
    } else null
  )
}
