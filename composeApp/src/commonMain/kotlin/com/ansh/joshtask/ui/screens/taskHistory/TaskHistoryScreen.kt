package com.ansh.joshtask.ui.screens.taskHistory

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Inbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import cafe.adriel.voyager.core.screen.Screen
import cafe.adriel.voyager.navigator.LocalNavigator
import cafe.adriel.voyager.navigator.currentOrThrow
import com.ansh.joshtask.theme.Dimens
import com.ansh.joshtask.theme.NeoBackground
import com.ansh.joshtask.theme.NeoPrimary
import com.ansh.joshtask.theme.NeoTextDark
import com.ansh.joshtask.theme.NeoTextMedium
import com.ansh.joshtask.ui.screens.components.NeoCard
import com.ansh.joshtask.ui.screens.components.StatCard

object TaskHistoryScreen : Screen {
    @Composable
    override fun Content() {
        val  navigator = LocalNavigator.currentOrThrow
        val screenModel = remember { TaskHistoryScreenModel() }
        val uiState by screenModel.uiState.collectAsState()

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(NeoBackground)
        ) {
            Column(modifier = Modifier.fillMaxSize()) {

                // 1. Top Bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = Dimens.paddingLarge, vertical = Dimens.paddingMedium),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    NeoCard(
                        modifier = Modifier
                            .padding(top = 20.dp)
                            .size(48.dp)
                            .clickable { navigator.pop() },
                        shape = CircleShape
                    ) {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = NeoTextDark)
                        }
                    }
                    Spacer(Modifier.width(16.dp))
                    Text(
                        text = "Your History",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = NeoTextDark
                    )
                }

                // 2. Stats Section (Horizontal Scroll or Row)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = Dimens.paddingLarge),
                    horizontalArrangement = Arrangement.spacedBy(Dimens.paddingMedium)
                ) {
                    // Total Tasks Card
                    StatCard(
                        label = "Tasks Completed",
                        value = uiState.totalTasks.toString(),
                        modifier = Modifier.weight(1f)
                            .height(70.dp)
                    )

                    // Duration Card
                    StatCard(
                        label = "Time Spent",
                        value = "${uiState.totalDuration}s",
                        modifier = Modifier.weight(1f)
                            .height(70.dp)
                    )
                }

                Spacer(Modifier.height(Dimens.paddingLarge))

                Text(
                    text = "Recent Activity",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = NeoTextDark,
                    modifier = Modifier.padding(horizontal = Dimens.paddingLarge)
                )

                if (uiState.isLoading) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = NeoPrimary)
                    }
                } else if (uiState.tasks.isEmpty()) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.Default.Inbox,
                                contentDescription = null,
                                tint = NeoTextMedium.copy(alpha = 0.5f),
                                modifier = Modifier.size(64.dp)
                            )
                            Spacer(Modifier.height(8.dp))
                            Text("No tasks yet", color = NeoTextMedium)
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(
                            start = Dimens.paddingLarge,
                            end = Dimens.paddingLarge,
                            top = Dimens.paddingSmall,
                            bottom = Dimens.paddingLarge
                        ),
                        verticalArrangement = Arrangement.spacedBy(Dimens.paddingMedium)
                    ) {
                        items(uiState.tasks) { task ->
                            TaskListItem(task = task)
                        }
                    }
                }
            }
        }
    }
}
