package com.abood.store.presentation.onboarding.compontes



import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp



@Composable
fun NextBackButton(
    currentPage: Int,
    onNextClick: () -> Unit,
    onBackClick: () -> Unit,
    onGetStartClick: () -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        if (currentPage > 0) {
            TextButton(onClick = onBackClick) {
                Text("Back")
            }
        } else {
            Spacer(modifier = Modifier.width(64.dp))
        }

        if (currentPage < 2) {
            Button(onClick = onNextClick) {
                Text("Next")
            }
        } else {
            Button(onClick = onGetStartClick) {
                Text("Get Started")
            }
        }
    }
}