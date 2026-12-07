package com.aliernfrog.ensimanager.ui.screen

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.PullToRefreshDefaults
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.aliernfrog.ensimanager.R
import com.aliernfrog.ensimanager.data.api.APIStringsCategory
import com.aliernfrog.ensimanager.ui.component.LazyListControlButtons
import com.aliernfrog.ensimanager.ui.component.SearchField
import com.aliernfrog.ensimanager.ui.component.SettingsButton
import com.aliernfrog.ensimanager.ui.sheet.AddStringSheet
import com.aliernfrog.ensimanager.ui.sheet.StringSheet
import com.aliernfrog.ensimanager.ui.viewmodel.StringsViewModel
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState
import io.github.aliernfrog.shared.ui.component.AppScaffoldNoContentPadding
import io.github.aliernfrog.shared.ui.component.AppTopBar
import io.github.aliernfrog.shared.ui.component.SingleChoiceConnectedButtonGroup
import io.github.aliernfrog.shared.ui.component.util.BottomSpacer
import io.github.aliernfrog.shared.ui.theme.AppFABPadding
import kotlinx.coroutines.launch
import org.koin.androidx.compose.koinViewModel

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3Api::class)
@Composable
fun StringsScreen(
    bottomPadding: Dp,
    vm: StringsViewModel = koinViewModel(),
    onNavigateSettingsRequest: () -> Unit
) {
    val scope = rememberCoroutineScope()
    val hazeState = rememberHazeState()

    LaunchedEffect(vm.categories) {
        if (vm.categories.isEmpty()) vm.fetchStrings()
    }

    AppScaffoldNoContentPadding(
        topBar = {
            AppTopBar(
                title = stringResource(R.string.strings),
                hazeState = hazeState,
                scrollBehavior = it,
                actions = {
                    SettingsButton(
                        onNavigateSettingsRequest = onNavigateSettingsRequest
                    )
                }
            )
        },
        topAppBarState = vm.topAppBarState
    ) { paddingValues ->
        Box(
            contentAlignment = Alignment.TopCenter,
            modifier = Modifier
                .fillMaxWidth()
                .hazeSource(hazeState)
        ) {
            val pullToRefreshState = rememberPullToRefreshState()
            PullToRefreshBox(
                state = pullToRefreshState,
                isRefreshing = vm.isFetching,
                onRefresh = { scope.launch {
                    vm.fetchStrings()
                } },
                indicator = {
                    PullToRefreshDefaults.Indicator(
                        state = pullToRefreshState,
                        isRefreshing = vm.isFetching,
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .padding(top = paddingValues.calculateTopPadding())
                    )
                }
            ) {
                StringsList(
                    vm = vm,
                    extraBottomPadding = bottomPadding,
                    paddingValues = paddingValues
                )
            }

            LazyListControlButtons(
                lazyListState = vm.lazyListState,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(
                        bottom = maxOf(bottomPadding, AppFABPadding) + 8.dp
                    )
            )
        }
    }

    AddStringSheet(
        state = vm.addStringSheetState,
        currentCategory = vm.currentCategory,
        onAddStringRequest = { scope.launch {
            vm.addString(it)
            vm.addStringSheetState.hide()
        } }
    )
    StringSheet(
        state = vm.stringSheetState,
        string = vm.chosenString,
        stringCategory = vm.chosenStringCategory,
        onDeleteStringRequest = { scope.launch {
            vm.deleteChosenWord()
            vm.stringSheetState.hide()
        } }
    )
}

@Composable
private fun StringsList(
    vm: StringsViewModel,
    extraBottomPadding: Dp,
    paddingValues: PaddingValues
) {
    val list = vm.currentCategoryList
    val scope = rememberCoroutineScope()
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        state = vm.lazyListState
    ) {
        item {
            Spacer(Modifier.height(paddingValues.calculateTopPadding()))
        }

        item {
            ListControls(
                stringsShown = list.size,
                categories = vm.categories,
                currentCategoryIndex = vm.currentCategoryIndex,
                onCategoryIndexChange = { vm.currentCategoryIndex = it },
                filter = vm.filter,
                onFilterChange = { vm.filter = it }
            )
        }

        items(list) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        vertical = 4.dp,
                        horizontal = 12.dp
                    ),
                onClick = { scope.launch {
                    vm.showStringSheet(it)
                } }
            ) {
                Text(
                    text = it,
                    modifier = Modifier.padding(
                        vertical = 8.dp,
                        horizontal = 12.dp
                    )
                )
            }
        }

        item {
            BottomSpacer(Modifier.padding(
                bottom = paddingValues.calculateBottomPadding() + extraBottomPadding
            ))
        }
    }
}

@Composable
private fun ListControls(
    stringsShown: Int,
    categories: List<APIStringsCategory>,
    currentCategoryIndex: Int,
    onCategoryIndexChange: (Int) -> Unit,
    filter: String,
    onFilterChange: (String) -> Unit
) {
    SearchField(
        value = filter,
        onValueChange = onFilterChange,
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                start = 12.dp,
                end = 12.dp,
                top = 8.dp
            )
    )

    SingleChoiceConnectedButtonGroup(
        choices = categories.map { it.title },
        selectedIndex = currentCategoryIndex,
        onSelect = onCategoryIndexChange,
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                vertical = 8.dp,
                horizontal = 12.dp
            )
    )

    Text(
        text = stringResource(R.string.strings_shownStrings).replace("{COUNT}", stringsShown.toString()),
        modifier = Modifier.padding(horizontal = 12.dp)
    )
}