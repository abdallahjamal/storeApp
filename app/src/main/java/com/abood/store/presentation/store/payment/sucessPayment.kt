package com.abood.store.presentation.store.payment

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.abood.store.R
import com.abood.store.presentation.store.payment.componets.PaymentSelectionScreen
import com.abood.store.ui.theme.StoreTheme


@Composable
fun OrderSuccessScreen(
    onContinueShopping: () -> Unit
) {
    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Image(
                painter = painterResource(id = R.drawable.success),
                contentDescription = "Order Success",
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .size(180.dp)
                    .padding(bottom = 24.dp)
            )

            Text(
                text = "تم الطلب بنجاح!",
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                ),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "شكرًا لطلبك! سيتم تجهيز المنتج وشحنه في أقرب وقت ممكن.",
                style = MaterialTheme.typography.bodyLarge.copy(
                    color = MaterialTheme.colorScheme.onBackground
                ),
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 16.dp)
            )

            Spacer(modifier = Modifier.height(32.dp))

            Button(
                onClick = onContinueShopping,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
            ) {
                Text("العودة للتسوق", fontSize = 18.sp)
            }
        }
    }
}


@Preview(name = "Light Mode", showBackground = true)
@Composable
fun OrderSuccessScreenPreviewLight() {
    StoreTheme(darkTheme = false) { // استخدم اسم الثيم الخاص فيك
        OrderSuccessScreen { }
    }
}

@Preview(name = "Dark Mode", showBackground = true)
@Composable
fun OrderSuccessScreenPreviewDark() {
    StoreTheme(darkTheme = true) {
        OrderSuccessScreen { }
    }
}


@Preview(name = "Light Mode", showBackground = true)
@Composable
fun OrderSuccessScreenPreviewLight1() {
    StoreTheme(darkTheme = false) { // استخدم اسم الثيم الخاص فيك
//        PaymentSelectionScreen { }
    }
}

@Preview(name = "Dark Mode", showBackground = true)
@Composable
fun OrderSuccessScreenPreviewDark1() {
    StoreTheme(darkTheme = true) {
//        PaymentSelectionScreen { }
    }
}
