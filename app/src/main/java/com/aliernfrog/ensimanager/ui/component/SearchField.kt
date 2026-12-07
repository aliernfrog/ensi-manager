package com.aliernfrog.ensimanager.ui.component

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.res.stringResource
import com.aliernfrog.ensimanager.R
import io.github.aliernfrog.shared.ui.component.BasicSearchField
import io.github.aliernfrog.shared.ui.component.IconButtonWithTooltip

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    BasicSearchField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier,
        leadingIcon = {
            Icon(
                imageVector = Icons.Outlined.Search,
                contentDescription = null
            )
        },
        trailingIcon = {
            if (value.isNotEmpty()) IconButtonWithTooltip(
                icon = rememberVectorPainter(Icons.Default.Clear),
                contentDescription = stringResource(R.string.action_clear),
                onClick = { onValueChange("") }
            )
        },
        placeholder = {
            Text(stringResource(R.string.action_search_placeholder))
        }
    )
}