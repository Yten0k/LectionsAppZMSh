package com.yten0chek.lectionsappzmsh

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.lifecycleScope
import com.yten0chek.lectionsappzmsh.core.network.HttpClientFactory
import com.yten0chek.lectionsappzmsh.feature.schedule.data.remote.ScheduleRemoteDataSourceImpl
import com.yten0chek.lectionsappzmsh.feature.schedule.data.remote.parser.ScheduleHtmlParser
import com.yten0chek.lectionsappzmsh.ui.theme.LectionsAppZMShTheme
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.yten0chek.lectionsappzmsh.feature.schedule.presentation.ScheduleScreen
import com.yten0chek.lectionsappzmsh.feature.schedule.presentation.ScheduleViewModel
import org.koin.androidx.viewmodel.ext.android.viewModel


class MainActivity : ComponentActivity() {

    private val scheduleViewModel: ScheduleViewModel by viewModel()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            val state by scheduleViewModel.state.collectAsStateWithLifecycle()

            ScheduleScreen(
                state = state,
                onAction = scheduleViewModel::onAction
            )
        }
    }
}