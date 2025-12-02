package com.example.vk_hw1_empty_activity

import android.content.res.Configuration
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.toMutableStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.integerResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.example.vk_hw1_empty_activity.ui.theme.VK_HW1_Empty_activityTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            VK_HW1_Empty_activityTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    MyScreen(
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}

@Composable
fun MyScreen(
    modifier: Modifier = Modifier,
) {
    val list = rememberSaveable(
        saver = listSaver(
            save = { it.toList() },
            restore = { it.toMutableStateList() }
        )
    ) { mutableStateListOf(0) }
    val configuration = LocalConfiguration.current
    val columns = if (configuration.orientation == Configuration.ORIENTATION_PORTRAIT) {
        integerResource(R.integer.grid_columns_portrait)
    } else {
        integerResource(R.integer.grid_columns_landscape)
    }

    Box(
        modifier = modifier
    ) {
        LazyVerticalGrid(
            columns = GridCells
                .Fixed(columns),
            modifier = Modifier
                .fillMaxSize(),
            state = rememberLazyGridState(),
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
            items(
                items = list,

            ) { item ->
                Box(
                    modifier = Modifier
                        .background(if (item%2==0) {
                            colorResource(R.color.red)
                        } else {
                            colorResource(R.color.blue)
                        }
                        )
                        .aspectRatio(1f)
                        .clickable {list.remove(item)},
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = item.toString(),
                        color = Color.White
                    )
                }
            }
        }

        FloatingActionButton(
            onClick = { list.add((list.lastOrNull() ?: -1) + 1) },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(dimensionResource(R.dimen.action_button_padding))
        ) {
            Icon(
                Icons.Filled.Add,
                contentDescription = stringResource(R.string.fab_add),
            )
        }
    }
}

@Preview(
    showBackground = true
)
@Composable
fun GreetingPreview() {
    VK_HW1_Empty_activityTheme {
        MyScreen()
    }
}