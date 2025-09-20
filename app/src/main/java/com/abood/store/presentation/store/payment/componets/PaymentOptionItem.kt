package com.abood.store.presentation.store.payment.componets

import android.util.Log
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.abood.store.R
import com.abood.store.presentation.store.payment.OrderSuccessScreen
import com.abood.store.ui.theme.StoreTheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.hilt.navigation.compose.hiltViewModel
import com.abood.store.presentation.store.cart.CartViewModel
import com.abood.store.presentation.store.cart.CheckoutEvent


sealed class PaymentOption(val title: String) {
    object CardPayment : PaymentOption("Payment via card (Visa/MasterCard)")
    object CashOnDelivery : PaymentOption("Payment on delivery")
    object CashOnShop : PaymentOption("Payment in store upon receipt")

}

@Composable
fun PaymentSelectionScreen(
    couponCode: String?,
    cartViewModel: CartViewModel = hiltViewModel(),
    onBackClick: () -> Unit,
    onCheckoutSuccess: () -> Unit,
) {
    val context = LocalContext.current
    val paymentOptions = listOf(
        PaymentOption.CardPayment,
        PaymentOption.CashOnDelivery,
        PaymentOption.CashOnShop
    )


    val isCheckingOut by cartViewModel.isCheckingOut.collectAsState()
    val actionMessage by cartViewModel.actionMessage.collectAsState()

    var selectedOption by remember { mutableStateOf<PaymentOption?>(null) }


    LaunchedEffect(Unit) {
        cartViewModel.checkoutEvent.collect { event ->
            when (event) {
                is CheckoutEvent.Success -> {
                    onCheckoutSuccess()
                }
                is CheckoutEvent.Error -> {

                }
            }
        }
    }

    // LaunchedEffect لعرض رسائل Toast
    LaunchedEffect(actionMessage) {
        actionMessage?.let {
            Toast.makeText(context, it, Toast.LENGTH_SHORT).show()
            cartViewModel.clearActionMessage()
        }
    }

    Scaffold(
        bottomBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Button(
                    onClick = {
                        selectedOption?.let {
                            // المنطق الجديد: استدعاء دالة الدفع النهائية مباشرة
                            // لا حاجة للتحقق من الكوبون هنا، الـ ViewModel مسؤول عن ذلك
                            cartViewModel.placeOrder()
                        } ?: run {
                            Toast.makeText(context, "الرجاء اختيار طريقة الدفع", Toast.LENGTH_SHORT).show()
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    // تعطيل الزر إذا لم يتم اختيار طريقة دفع أو كانت عملية الدفع جارية
                    enabled = selectedOption != null && !isCheckingOut
                ) {
                    if (isCheckingOut) {
                        CircularProgressIndicator(
                            color = MaterialTheme.colorScheme.onPrimary,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(24.dp)
                        )
                    } else {
                        Text(stringResource(R.string.complete), style = MaterialTheme.typography.titleMedium)
                    }
                }
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 24.dp)
        ) {

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 24.dp)
            ) {
                IconButton(onClick = onBackClick) {
                    Icon(
                        imageVector = Icons.Default.ArrowBack,
                        contentDescription = "رجوع",
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "اختر طريقة الدفع",
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            // قائمة خيارات الدفع
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .selectableGroup(),
                verticalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                paymentOptions.forEach { option ->
                    PaymentOptionItem(
                        paymentOption = option,
                        isSelected = selectedOption == option,
                        onOptionSelected = { selectedOption = it }
                    )
                }
            }
        }
    }
}

@Composable
fun PaymentOptionItem(
    paymentOption: PaymentOption,
    isSelected: Boolean,
    onOptionSelected: (PaymentOption) -> Unit
) {
    val imageRes = when (paymentOption) {
        is PaymentOption.CardPayment -> R.drawable.cartvisa
        is PaymentOption.CashOnDelivery -> R.drawable.deli
        is PaymentOption.CashOnShop -> R.drawable.cashcash
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onOptionSelected(paymentOption) }
            .padding(horizontal = 4.dp)
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .height(210.dp),
            shape = RoundedCornerShape(16.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
            colors = CardDefaults.cardColors(
                containerColor = if (isSelected)
                    MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)
                else
                    MaterialTheme.colorScheme.surface
            )
        ) {
            Column(
                modifier = Modifier.fillMaxSize()
            ) {

                Spacer(modifier = Modifier.height(30.dp))
                Image(
                    painter = painterResource(id = imageRes),
                    contentDescription = paymentOption.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp)
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = paymentOption.title,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp),
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.bodyLarge.copy(
                        fontWeight = FontWeight.Medium
                    ),
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }

        if (isSelected) {
            Icon(
                imageVector = Icons.Default.CheckCircle,
                contentDescription = "Selected",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(10.dp)
                    .size(26.dp)
            )
        }
    }
}

