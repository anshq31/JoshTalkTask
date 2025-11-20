package com.ansh.joshtask.ui.screens.taskHistory

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Article
import androidx.compose.material.icons.filled.Article
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.ansh.joshtask.domain.TaskType
import com.ansh.joshtask.theme.Dimens
import com.ansh.joshtask.theme.NeoPrimary
import com.ansh.joshtask.theme.NeoTextDark
import com.ansh.joshtask.theme.NeoTextMedium
import com.ansh.joshtask.ui.screens.components.NeoCard
import comanshjoshtask.db.TaskEntity

@Composable
fun TaskListItem(task : TaskEntity) {
    NeoCard(
        modifier = Modifier.fillMaxWidth()
            .wrapContentHeight()
            .padding(all = 5.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {

            Box(
                modifier = Modifier
                    .size(64.dp)
                    .background(Color.Transparent),
                contentAlignment = Alignment.Center
            ){
                if (task.image_path_or_url != null) {
                    AsyncImage(
                        model = task.image_path_or_url,
                        contentDescription = null,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                }else{
                    val icon = when(task.task_type){
                        TaskType.TEXT_READING -> Icons.AutoMirrored.Filled.Article
                        TaskType.IMAGE_DESCRIPTION -> Icons.Default.Image
                        TaskType.PHOTO_CAPTURE -> Icons.Default.CameraAlt
                    }
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = NeoPrimary,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }

            Spacer(Modifier.width(Dimens.paddingMedium))

            Column(modifier = Modifier.weight(1f)) {
                val title = when(task.task_type) {
                    TaskType.TEXT_READING -> "Reading Task"
                    TaskType.IMAGE_DESCRIPTION -> "Image Description"
                    TaskType.PHOTO_CAPTURE -> "Photo Capture"
                }

                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = NeoTextDark
                )

                Spacer(Modifier.height(4.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Timer,
                        contentDescription = null,
                        tint = NeoTextMedium,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = "${task.duration_sec}s",
                        style = MaterialTheme.typography.labelMedium,
                        color = NeoTextMedium
                    )

                    Spacer(Modifier.width(12.dp))

                    // Date (Simple parsing)
                    val date = task.timestamp.take(10)
                    Text(
                        text = date,
                        style = MaterialTheme.typography.labelMedium,
                        color = NeoTextMedium.copy(alpha = 0.7f)
                    )
                }

                if (task.text_content != null) {
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = task.text_content,
                        style = MaterialTheme.typography.bodySmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        color = NeoTextMedium,
                        modifier = Modifier
                            .background(NeoPrimary.copy(alpha = 0.05f), RoundedCornerShape(4.dp))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }

        }
    }
}