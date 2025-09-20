package com.abood.store.presentation.onboarding


import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp


@Composable
fun PageIndicator(pageSize: Int, selectedPage: Int) {
    Row(
        modifier = Modifier.width(80.dp),
        horizontalArrangement = Arrangement.SpaceAround
    ) {
        repeat(pageSize) { page ->
            val color = if (page == selectedPage) Color(0xFF4285F4) else Color.LightGray
            Box(
                modifier = Modifier
                    .padding(horizontal = 1.dp)
                    .size(15.dp)
                    .clip(CircleShape)
                    .background(color)
            )
        }
    }
}