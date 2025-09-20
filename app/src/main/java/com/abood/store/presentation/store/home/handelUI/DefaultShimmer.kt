package com.abood.store.presentation.store.home.handelUI

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.abood.store.presentation.store.compont.shimmerEffect

@Composable
fun DefaultShimmer() {
    LazyRow(contentPadding = PaddingValues(16.dp)) {
        items(6) {
            Box(
                modifier = Modifier
                    .size(100.dp, 40.dp)
                    .padding(4.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .shimmerEffect()
            )
        }
    }
}
