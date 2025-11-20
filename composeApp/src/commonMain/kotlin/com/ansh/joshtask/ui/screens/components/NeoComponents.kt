package com.ansh.joshtask.ui.screens.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Button
import androidx.compose.material.ButtonDefaults
import androidx.compose.material.Checkbox
import androidx.compose.material.CheckboxDefaults
import androidx.compose.material.Icon
import androidx.compose.material.Surface
import androidx.compose.material.Text
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ansh.joshtask.theme.Dimens
import com.ansh.joshtask.theme.NeoPrimary
import com.ansh.joshtask.theme.NeoSuccess
import com.ansh.joshtask.theme.NeoSurface
import com.ansh.joshtask.theme.NeoTextDark
import com.ansh.joshtask.theme.NeoTextMedium
import com.ansh.joshtask.theme.NeoWhite

@Composable
fun NeoCard(
    modifier : Modifier = Modifier,
    shape : Shape = RoundedCornerShape(Dimens.cornerRadiusLarge),
    backGroundColor : Color = NeoSurface,
    content : @Composable ()-> Unit
    )
{
    Surface(
        modifier = modifier
            .shadow(
                elevation = 12.dp,
                shape = shape,
                spotColor = Color(0x1A000000),
                ambientColor = Color(0x0D000000)
            ),
        color = backGroundColor,
        shape = shape
    ) {
        Box(modifier = Modifier.padding(Dimens.paddingMedium))
        content()
    }
}

@Composable
fun NeoButton(
    onClick : ()-> Unit,
    text : String,
    modifier: Modifier = Modifier,
    enabled : Boolean = true,
    containerColor : Color = NeoPrimary
){

    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val scale by animateFloatAsState(if (isPressed) 0.95f else 1f)

    Button(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .height(56.dp)
            .scale(scale),
        enabled = enabled,
        shape = RoundedCornerShape(50),
        colors = ButtonDefaults.buttonColors(
            backgroundColor = containerColor,
            contentColor = NeoWhite,
            disabledBackgroundColor = Color(0xFFE0E0E0),
            disabledContentColor = Color(0xFF9E9E9E)
        ),
        elevation = ButtonDefaults.elevation(
            defaultElevation = 8.dp,
            pressedElevation = 2.dp
        ),
        interactionSource = interactionSource
    ){
        Text(
            text = text,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
    }
}

private fun Modifier.height(height: Dp) =
    this.then(height(height))

@Composable
 fun TaskOptionCard(
    title: String,
    description: String,
    icon: ImageVector,
    onClick: () -> Unit
){
    NeoCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(vertical = 8.dp)
                .padding(start = 10.dp)
        ) {

                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = NeoPrimary,
                    modifier = Modifier.size(32.dp)
                )


            Spacer(Modifier.width(Dimens.paddingMedium))

            // Text Content
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = NeoTextDark
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = NeoTextMedium,
                    lineHeight = 20.sp
                )
            }
        }
    }
}

@Composable
fun NeoCheckBox(text: String, checked : Boolean, onClick: (Boolean) -> Unit ){
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.padding(vertical = 3.dp)
    ) {
        Checkbox(
            checked = checked,
            onCheckedChange = onClick,
            colors = CheckboxDefaults.colors(checkedColor = NeoSuccess)
        )
        Text(text, style = MaterialTheme.typography.bodyMedium, color = NeoTextDark)
    }
}

@Composable
fun StatCard(label:String , value : String,modifier: Modifier= Modifier) {
    NeoCard(modifier = modifier){
        Box(contentAlignment = Alignment.Center
        ){
            Column {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                    color = NeoTextMedium
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = value,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = NeoPrimary
                )
            }

        }
    }
}