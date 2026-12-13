package com.yagmurdlr.motioniq.ui.workout

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.unit.dp
import com.yagmurdlr.motioniq.pose.Keypoint
import com.yagmurdlr.motioniq.pose.Pose

private val BoneColor = Color(0xFF4ADE80)   //kemik çizgileri
private val JointColor = Color.White        //eklem noktası
private val JointBorder = Color(0xFF0F1222) //eklem kenarlığı

@Composable
fun SkeletonOverlay(pose: Pose, modifier: Modifier = Modifier, imageAspect: Float? = null) {
    Canvas(modifier = modifier) {

        fun toScreen(point: Keypoint): Offset {
            if (imageAspect == null) {
                return Offset(point.x * size.width, point.y * size.height)
            }
            val imgW: Float
            val imgH: Float
            if (size.width / size.height > imageAspect) {
                imgW = size.width
                imgH = size.width / imageAspect
            } else {
                imgH = size.height
                imgW = size.height * imageAspect
            }
            val offsetX = (size.width - imgW) / 2f
            val offsetY = (size.height - imgH) / 2f
            return Offset(offsetX + point.x * imgW, offsetY + point.y * imgH)
        }

        pose.bones.forEach { bone ->
            drawLine(
                color = BoneColor,
                start = toScreen(bone.first),
                end = toScreen(bone.second),
                strokeWidth = 5.dp.toPx(),
                cap = StrokeCap.Round
            )
        }

        pose.allPoints.forEach { point ->
            drawCircle(
                color = JointBorder,
                radius = 8.dp.toPx(),
                center = toScreen(point)
            )
            drawCircle(
                color = JointColor,
                radius = 6.dp.toPx(),
                center = toScreen(point)
            )
        }
    }
}