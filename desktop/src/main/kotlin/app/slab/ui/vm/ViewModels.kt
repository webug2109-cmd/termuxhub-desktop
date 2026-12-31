package app.slab.ui.vm

import app.slab.data.repository.CatalogRepository
import app.slab.data.repository.HallRepository
import app.slab.domain.model.HallOfFameMember
import app.slab.domain.model.Tool
import app.slab.domain.model.ToolDetails
import app.slab.domain.model.getPublishedDate
import app.slab.ui.SortType
import app.slab.ui.UiState
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class HomeUiState(
    val tools: List<Tool> = emptyList(),
    val categories: List<Pair<String, Int>> = emptyList(),
    val isRefreshing: Boolean = false,
    val searchQuery: String = "",
    val selectedCategoryIndex: Int = 0,
    val currentSort: SortType = SortType.NEWEST_FIRST,
)

class HomeViewModel(
    private val catalog: CatalogRepository,
    private val scope: CoroutineScope,
) {
    private val refreshing = MutableStateFlow(false)
    private val searchQuery = MutableStateFlow("")
    private val selectedCategoryIndex = MutableStateFlow(0)
    private val currentSort = MutableStateFlow(SortType.NEWEST_FIRST)

    val uiState: StateFlow<UiState<HomeUiState>> = combine(
        catalog.observeTools(),
        refreshing,
        searchQuery,
        selectedCategoryIndex,
        currentSort,
    ) { tools, isRefreshing, query, categoryIndex, sort ->
        val categoryCounts = tools.groupingBy { it.category }.eachCount()
        val categories = listOf("All" to tools.size) + categoryCounts.keys.sorted().map { it to (categoryCounts[it] ?: 0) }
        val filtered = tools.filter { tool ->
            val matchesQuery = query.isBlank() ||
                tool.name.contains(query, true) ||
                tool.description.contains(query, true)
            val matchesCategory = categoryIndex == 0 ||
                tool.category.equals(categories.getOrNull(categoryIndex)?.first, true)
            matchesQuery && matchesCategory
        }.let { list ->
            when (sort) {
                SortType.NEWEST_FIRST -> list.sortedByDescending { it.getPublishedDate() }
                SortType.OLDEST_FIRST -> list.sortedBy { it.getPublishedDate() }
                SortType.MOST_STARRED -> list.sortedByDescending { it.stars }
                SortType.LEAST_STARRED -> list.sortedBy { it.stars }
            }
        }
        UiState.Success(
            HomeUiState(
                tools = filtered,
                categories = categories,
                isRefreshing = isRefreshing,
                searchQuery = query,
                selectedCategoryIndex = categoryIndex,
                currentSort = sort,
            ),
        ) as UiState<HomeUiState>
    }.catch { emit(UiState.Error(it.message ?: "Failed to load tools")) }
        .stateIn(scope, SharingStarted.Eagerly, UiState.Loading)

    fun refresh() {
        scope.launch {
            refreshing.value = true
            try {
                catalog.refreshFromRemote()
            } finally {
                refreshing.value = false
            }
        }
    }

    fun toggleFavorite(toolId: String) {
        scope.launch { catalog.toggleFavorite(toolId) }
    }

    fun onSearchQueryChanged(query: String) {
        searchQuery.value = query
    }

    fun onCategorySelected(index: Int) {
        selectedCategoryIndex.value = index
    }

    fun onSortTypeSelected(sort: SortType) {
        currentSort.value = sort
    }
}

class SavedViewModel(
    catalog: CatalogRepository,
    private val scope: CoroutineScope,
) {
    val uiState: StateFlow<UiState<List<Tool>>> = catalog.observeFavorites()
        .combine(MutableStateFlow(Unit)) { tools, _ -> UiState.Success(tools) as UiState<List<Tool>> }
        .catch { emit(UiState.Error(it.message ?: "Failed to load saved tools")) }
        .stateIn(scope, SharingStarted.Eagerly, UiState.Loading)

    fun unsave(toolId: String, catalog: CatalogRepository) {
        scope.launch { catalog.setFavorite(toolId, false) }
    }
}

class DetailViewModel(
    private val catalog: CatalogRepository,
    private val scope: CoroutineScope,
) {
    private val _uiState = MutableStateFlow<UiState<ToolDetails>>(UiState.Loading)
    val uiState: StateFlow<UiState<ToolDetails>> = _uiState

    fun load(toolId: String) {
        scope.launch {
            _uiState.value = UiState.Loading
            try {
                val details = catalog.getToolDetails(toolId)
                _uiState.value = if (details != null) UiState.Success(details) else UiState.Error("Tool not found")
            } catch (e: Exception) {
                _uiState.value = UiState.Error(e.message ?: "Failed to load tool details")
            }
        }
    }

    fun toggleFavorite(toolId: String) {
        scope.launch {
            catalog.toggleFavorite(toolId)
            load(toolId)
        }
    }
}

class HallViewModel(
    private val hall: HallRepository,
    scope: CoroutineScope,
) {
    val members: StateFlow<List<HallOfFameMember>> = hall.observeMembers()
        .stateIn(scope, SharingStarted.Eagerly, emptyList())
}
