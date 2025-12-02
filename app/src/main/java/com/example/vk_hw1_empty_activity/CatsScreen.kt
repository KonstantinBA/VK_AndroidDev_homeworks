package com.example.vk_hw1_empty_activity

import android.content.res.Configuration
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.toMutableStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.integerResource
import androidx.compose.ui.res.stringResource
import coil.compose.AsyncImage
import coil.request.ImageRequest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch

/**
 * Главный экран: сетка котиков, состояния загрузки, пагинация и обработка ошибок.
 */
@Composable
fun CatsScreen(
    onCatClick: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val baseUrl = stringResource(R.string.cataas_base_url)
    val pageSize = integerResource(R.integer.page_size)

    // Настройки сетки по ориентации экрана
    val configuration = LocalConfiguration.current
    val columns = if (configuration.orientation == Configuration.ORIENTATION_PORTRAIT) {
        integerResource(R.integer.grid_columns_portrait)
    } else {
        integerResource(R.integer.grid_columns_landscape)
    }

    val gridState = rememberLazyGridState()
    val scope = rememberCoroutineScope()

    // Состояния экрана
    val catIds = rememberSaveable(
        saver = listSaver(
            save = { it.toList() },
            restore = { it.toMutableStateList() }
        )
    ) {
        mutableStateListOf<String>()
    }

    var isLoading by rememberSaveable { mutableStateOf(false) }
    var isLoadingMore by rememberSaveable { mutableStateOf(false) }
    var isLastPage by rememberSaveable { mutableStateOf(false) }
    var isError by rememberSaveable { mutableStateOf(false) }
    var currentPage by rememberSaveable { mutableStateOf(0) }

    // Загрузка первой страницы
    suspend fun loadFirstPage() {
        isLoading = true
        isError = false
        try {
            val newIds = loadCatsPage(baseUrl, 0, pageSize)
            catIds.clear()
            catIds.addAll(newIds)
            currentPage = 0
            isLastPage = newIds.isEmpty()
        } catch (_: Exception) {
            isError = true
        } finally {
            isLoading = false
        }
    }

    // Догрузка последующих страниц
    suspend fun loadNextPage() {
        if (isLoadingMore || isLastPage || isLoading) return

        isLoadingMore = true
        isError = false
        try {
            val nextPage = currentPage + 1
            val newIds = loadCatsPage(baseUrl, nextPage, pageSize)
            if (newIds.isEmpty()) {
                isLastPage = true
            } else {
                catIds.addAll(newIds)
                currentPage = nextPage
            }
        } catch (_: Exception) {
            isError = true
        } finally {
            isLoadingMore = false
        }
    }

    // Стартовая загрузка, если списка ещё нет
    LaunchedEffect(catIds.isEmpty()) {
        if (catIds.isEmpty() && !isLoading) {
            loadFirstPage()
        }
    }

    // Бесконечная пагинация: на видимость помледнего элемента
    LaunchedEffect(gridState) {
        snapshotFlow { gridState.layoutInfo.visibleItemsInfo.lastOrNull()?.index }
            .distinctUntilChanged()
            .collect { lastVisibleIndex ->
                if (lastVisibleIndex == null) return@collect

                val shouldLoadMore =
                    lastVisibleIndex >= catIds.size - 4 &&
                            !isLoading &&
                            !isLoadingMore &&
                            !isLastPage

                if (shouldLoadMore) {
                    loadNextPage()
                }
            }
    }


    // UI
    Box(
        modifier = modifier.fillMaxSize()
    ) {
        when {
            isLoading && catIds.isEmpty() -> {
                CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.Center)
                )
            }

            isError && catIds.isEmpty() -> {
                ErrorPlaceholder(
                    message = stringResource(R.string.error_message),
                    onRetryClick = { scope.launch { loadNextPage() } },
                    modifier = Modifier.align(Alignment.Center)
                )
            }

            else -> {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(columns),
                    modifier = Modifier.fillMaxSize(),
                    state = gridState,
                    horizontalArrangement = Arrangement.spacedBy(
                        dimensionResource(R.dimen.lazy_grid_horizontal_spacing)
                    ),
                    verticalArrangement = Arrangement.spacedBy(
                        dimensionResource(R.dimen.lazy_grid_vertical_spacing)
                    ),
                    contentPadding = PaddingValues(
                        top = dimensionResource(R.dimen.grid_content_padding_top),
                        start = dimensionResource(R.dimen.grid_content_padding_start),
                        end = dimensionResource(R.dimen.grid_content_padding_end),
                        bottom = dimensionResource(R.dimen.grid_content_padding_bottom)
                    )
                ) {
                    itemsIndexed(catIds) { index, id ->
                        CatGridItem(
                            imageUrl = "$baseUrl/cat/$id",
                            index = index,
                            onClick = { onCatClick(index) }
                        )
                    }

                    if (isLoadingMore) {
                        item(span = { GridItemSpan(maxLineSpan) }) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(
                                        vertical = dimensionResource(
                                            R.dimen.pagination_progress_padding
                                        )
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator()
                            }
                        }
                    }
                }

                if (isError && catIds.isNotEmpty()) {
                    ErrorPlaceholder(
                        message = stringResource(R.string.error_message),
                        onRetryClick = { scope.launch { loadFirstPage() } },
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(
                                horizontal = dimensionResource(
                                    R.dimen.error_placeholder_horizontal_padding
                                )
                            )
                    )
                }
            }
        }
    }
}

/**
 * Элемент сетки с картинкой котика.
 */
@Composable
private fun CatGridItem(
    imageUrl: String,
    index: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    Card(
        modifier = modifier
            .aspectRatio(1f)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(dimensionResource(R.dimen.cat_item_corner_radius))
    ) {
        AsyncImage(
            model = ImageRequest.Builder(context)
                .data(imageUrl)
                .crossfade(true)
                .build(),
            contentDescription = stringResource(
                R.string.content_description_cat_item,
                index + 1
            ),
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )
    }
}

/**
 * Заглушка ошибки с кнопкой повтора.
 */
@Composable
private fun ErrorPlaceholder(
    message: String,
    onRetryClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodyLarge
        )
        Spacer(modifier = Modifier.height(dimensionResource(R.dimen.error_placeholder_spacing)))
        Button(onClick = onRetryClick) {
            Text(text = stringResource(R.string.retry))
        }
    }
}
