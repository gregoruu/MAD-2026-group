package ee.movara.app.ui.movies

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.Modifier
import androidx.compose.runtime.*
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import ee.movara.app.data.local.MovieListType
import ee.movara.app.domain.model.Movie
import ee.movara.app.domain.model.MovieLists
import ee.movara.app.ui.theme.MovaraTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.runners.Parameterized

@RunWith(Parameterized::class)
class SavedMoviesTabLayoutTest(
  private val width: Int,
  private val fontScale: Float,
  private val count: Int
) {
  @get:Rule val compose = createComposeRule()
  private val labels = listOf("Liked", "Watch Later", "Watched")
  private val countLabel get() = if (count < 0) "…" else count.toString()

  private fun showTabs() {
    val movies = List(count.coerceAtLeast(0)) { Movie(it + 1, "Movie $it", null, 2025) }
    compose.setContent {
      DeviceConfigurationOverride(
        DeviceConfigurationOverride.ForcedSize(DpSize(width.dp, 840.dp)) then
          DeviceConfigurationOverride.FontScale(fontScale)
      ) {
        MovaraTheme {
          var selected by remember { mutableStateOf(MovieListType.LIKED) }
          Box(Modifier.padding(horizontal = 16.dp)) {
            SavedMoviesTabs(
              MovieListsUiState(MovieLists(movies, movies, movies), isLoading = count < 0),
              selected,
              onSelect = { selected = it }
            )
          }
        }
      }
    }
  }

  @Test fun labelsAndCountsFitTheirTextLayouts() {
    showTabs()
    labels.forEach { label ->
      compose.onNode(hasText(label) and isSelectable()).performScrollTo()
      assertTextFits(compose.onNodeWithText(label, useUnmergedTree = true))
      assertTextFits(countNode(label))
    }
  }

  @Test fun tabsAndCountsStayAlignedWithAccessibleTouchTargets() {
    showTabs()
    val tabs = labels.map {
      compose.onNode(hasText(it) and isSelectable()).getUnclippedBoundsInRoot()
    }
    labels.forEachIndexed { index, label ->
      val tab = tabs[index]
      val counter = countNode(label).getUnclippedBoundsInRoot()
      val text = compose.onNodeWithText(label, useUnmergedTree = true).getUnclippedBoundsInRoot()
      assertEquals(tabs.first().top.value, tab.top.value, 1f)
      assertEquals(tabs.first().bottom.value, tab.bottom.value, 1f)
      assertEquals((tabs.first().right - tabs.first().left).value, (tab.right - tab.left).value, 1f)
      // Framework bounds include pixel rounding; use Compose's size assertions
      // with their standard tolerance instead of comparing converted dp exactly.
      compose.onNode(hasText(label) and isSelectable())
        .assertWidthIsAtLeast(48.dp)
        .assertHeightIsAtLeast(48.dp)
      assertTrue(counter.top >= text.bottom)
      assertTrue(counter.bottom <= tab.bottom)
      assertEquals((tab.left + tab.right).value / 2, (counter.left + counter.right).value / 2, 1f)
    }
  }

  @Test fun equalTabsFillAvailableWidthAndOnlyScrollWhenNeeded() {
    showTabs()
    val viewport = compose.onNodeWithTag("saved_movies_tabs")
    val range = viewport.fetchSemanticsNode().config[SemanticsProperties.HorizontalScrollAxisRange]
    if (width == 320 && fontScale <= 1.5f) {
      assertEquals("Tabs should fit by wrapping Watch Later between words", 0f, range.maxValue(), 1f)
    }
    val tabs = labels.map {
      compose.onNode(hasText(it) and isSelectable()).getUnclippedBoundsInRoot()
    }
    val totalWidth = tabs.last().right - tabs.first().left
    tabs.zipWithNext().forEach { (first, second) ->
      assertEquals(8f, (second.left - first.right).value, 1f)
    }
    val viewportBounds = viewport.getUnclippedBoundsInRoot()
    val available = viewportBounds.right - viewportBounds.left
    assertEquals(viewportBounds.left.value, tabs.first().left.value, 1f)
    if (totalWidth > available + 1.dp) {
      assertTrue(range.maxValue() > 0f)
      compose.onNodeWithTag("saved_movies_tabs_scrollbar").assertIsDisplayed()
    } else {
      assertEquals(available.value, totalWidth.value, 1f)
      assertEquals(0f, range.maxValue(), 1f)
      compose.onNodeWithTag("saved_movies_tabs_scrollbar").assertDoesNotExist()
      labels.forEach { compose.onNode(hasText(it) and isSelectable()).assertIsDisplayed() }
    }
  }

  private fun countNode(label: String) = compose.onNode(
    hasText(countLabel) and hasAnyAncestor(
      isSelectable() and hasAnyDescendant(hasText(label))
    ),
    useUnmergedTree = true
  )

  private fun assertTextFits(node: SemanticsNodeInteraction) {
    val results = mutableListOf<TextLayoutResult>()
    node.performSemanticsAction(SemanticsActions.GetTextLayoutResult) { it(results) }
    val layout = results.single()
    assertTrue(
      "Text must not overflow: ${layout.layoutInput.text}; size=${layout.size}",
      !layout.hasVisualOverflow
    )
    repeat(layout.lineCount) { line ->
      assertTrue(layout.getLineLeft(line) >= -1f)
      assertTrue(
        "Text must fit: ${layout.layoutInput.text}; size=${layout.size}, right=${layout.getLineRight(line)}",
        layout.getLineRight(line) <= layout.size.width + 1f
      )
      assertTrue(layout.getLineBottom(line) <= layout.size.height + 1f)
    }
  }

  companion object {
    @JvmStatic
    @Parameterized.Parameters(name = "{0}dp_font{1}_count{2}")
    fun configurations(): List<Array<Any>> =
      listOf(320, 412, 700).flatMap { width ->
        listOf(1f, 1.5f, 2f).flatMap { scale ->
          listOf(-1, 0, 1, 128).map { count -> arrayOf<Any>(width, scale, count) }
        }
      }
  }
}

class SavedMoviesTabScrollTest {
  @get:Rule val compose = createComposeRule()
  private val selected = mutableStateOf(MovieListType.LIKED)

  private fun showTabs() {
    compose.setContent {
      DeviceConfigurationOverride(
        DeviceConfigurationOverride.ForcedSize(DpSize(320.dp, 840.dp)) then
          DeviceConfigurationOverride.FontScale(2f)
      ) {
        MovaraTheme {
          Box(Modifier.padding(horizontal = 16.dp)) {
            SavedMoviesTabs(MovieListsUiState(isLoading = false), selected.value) { selected.value = it }
          }
        }
      }
    }
  }

  @Test fun clickingPartiallyVisibleTabRevealsWholeTab() {
    showTabs()
    val viewport = compose.onNodeWithTag("saved_movies_tabs")
    val visible = viewport.getUnclippedBoundsInRoot()
    val partial = MovieListType.entries.first { type ->
      val bounds = compose.onNode(hasText(type.label) and isSelectable()).getUnclippedBoundsInRoot()
      bounds.left < visible.right && bounds.right > visible.right
    }
    val tab = compose.onNode(hasText(partial.label) and isSelectable())
    val viewportPixels = viewport.fetchSemanticsNode().boundsInRoot
    val clippedTab = tab.fetchSemanticsNode().boundsInRoot
    viewport.performTouchInput { click(clippedTab.center - viewportPixels.topLeft) }
    tab.assertIsSelected()
    assertFullyVisible(tab, viewport)
  }

  @Test fun programmaticSelectionRevealsOffscreenTab() {
    showTabs()
    compose.onNodeWithTag("saved_movies_tabs_scrollbar").assertIsDisplayed()
    compose.runOnIdle { selected.value = MovieListType.WATCHED }
    val tab = compose.onNode(hasText("Watched") and isSelectable())
    tab.assertIsSelected()
    assertFullyVisible(tab, compose.onNodeWithTag("saved_movies_tabs"))
  }

  private fun assertFullyVisible(tab: SemanticsNodeInteraction, viewport: SemanticsNodeInteraction) {
    val bounds = tab.getUnclippedBoundsInRoot()
    val visible = viewport.getUnclippedBoundsInRoot()
    assertTrue("Selected tab starts outside viewport", bounds.left >= visible.left - 1.dp)
    assertTrue("Selected tab ends outside viewport", bounds.right <= visible.right + 1.dp)
  }
}
