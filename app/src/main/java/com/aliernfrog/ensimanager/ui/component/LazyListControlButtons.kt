package com.aliernfrog.ensimanager.ui.component

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListLayoutInfo
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material3.Icon
import androidx.compose.material3.SmallFloatingActionButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.aliernfrog.ensimanager.R
import kotlinx.coroutines.launch

@Composable
fun LazyListControlButtons(
    lazyListState: LazyListState,
    modifier: Modifier = Modifier
) {
    val scope = rememberCoroutineScope()

    val firstVisibleItemIndex by remember {
        derivedStateOf { lazyListState.firstVisibleItemIndex }
    }
    val layoutInfo by remember {
        derivedStateOf { lazyListState.layoutInfo }
    }

    val isAtTop = firstVisibleItemIndex == 0
    val isAtBottom = isAtBottom(layoutInfo)

    Column(
        modifier = modifier.padding(horizontal = 8.dp)
    ) {
        AnimatedVisibility(
            visible = !isAtTop,
            enter = fadeIn() + slideInHorizontally { it },
            exit = fadeOut() + slideOutHorizontally { it }
        ) {
            SmallFloatingActionButton(
                onClick = {
                    scope.launch {
                        lazyListState.animateScrollToItem(0)
                    }
                },
                modifier = Modifier.padding(bottom = 4.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.ArrowUpward,
                    contentDescription = stringResource(R.string.action_scroll_top)
                )
            }
        }

        AnimatedVisibility(
            visible = !isAtBottom,
            enter = fadeIn() + slideInHorizontally { it } + expandVertically(),
            exit = fadeOut() + slideOutHorizontally { it } + shrinkVertically()
        ) {
            SmallFloatingActionButton(
                onClick = {
                    scope.launch {
                        lazyListState.animateScrollToItem(lazyListState.layoutInfo.totalItemsCount-1)
                    }
                }
            ) {
                Icon(
                    imageVector = Icons.Default.ArrowDownward,
                    contentDescription = stringResource(R.string.action_scroll_bottom)
                )
            }
        }
    }
}

private fun isAtBottom(layoutInfo: LazyListLayoutInfo): Boolean {
    val lastItem = layoutInfo.visibleItemsInfo.lastOrNull() ?: return true
    return lastItem.index >= layoutInfo.totalItemsCount-1
}