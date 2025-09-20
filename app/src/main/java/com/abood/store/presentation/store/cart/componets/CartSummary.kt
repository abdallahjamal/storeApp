package com.abood.store.presentation.store.cart.componets

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.abood.store.R
import com.abood.store.data.model.store.copone.CartResponseData
import com.abood.store.utils.UiState




@Composable
fun CartSummary(
    totalQuantity: Int,
    subtotal: Double,
    totalDiscount: Double,
    totalAfterDiscount: Double,
    appliedCouponCode: String?,
    isApplyingCoupon: Boolean,
    onApplyCoupon: (String) -> Unit,
    onProceedToCheckout: () -> Unit,
    isCartSuccess: Boolean
) {
    var couponCodeInput by remember { mutableStateOf(appliedCouponCode ?: "") }
    val focusManager = LocalFocusManager.current

    // Sync input with appliedCouponCode
    LaunchedEffect(appliedCouponCode) {
        couponCodeInput = appliedCouponCode ?: ""
    }

    Surface(
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 8.dp,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surface)
                .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
                .padding(20.dp)
        ) {

            // Coupon Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = couponCodeInput,
                    onValueChange = { couponCodeInput = it },
                    label = { Text(stringResource(R.string.coupon_code)) },
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    readOnly = isApplyingCoupon,
                    textStyle = MaterialTheme.typography.bodyMedium,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                        focusedLabelColor = MaterialTheme.colorScheme.primary,
                        unfocusedLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        focusedTextColor = MaterialTheme.colorScheme.onSurface,
                        unfocusedTextColor = MaterialTheme.colorScheme.onSurface
                    ),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(
                        onDone = {
                            if (couponCodeInput.isNotBlank() && !isApplyingCoupon) {
                                focusManager.clearFocus()
                                onApplyCoupon(couponCodeInput.trim())
                            }
                        }
                    )
                )

                Spacer(modifier = Modifier.width(12.dp))

                Button(
                    onClick = {
                        focusManager.clearFocus()
                        onApplyCoupon(couponCodeInput.trim())
                    },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                        contentColor = MaterialTheme.colorScheme.onTertiaryContainer
                    ),
                    modifier = Modifier.height(56.dp),
                    enabled = couponCodeInput.isNotBlank() && !isApplyingCoupon
                ) {
                    if (isApplyingCoupon) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(24.dp),
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.onTertiaryContainer
                        )
                    } else {
                        Text(stringResource(R.string.apply))
                    }
                }
            }

            if (!appliedCouponCode.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "✅ ${stringResource(R.string.coupon_appliedd)} ✅: $appliedCouponCode",
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Medium,
                    fontSize = 14.sp
                )
            }


            Spacer(modifier = Modifier.height(24.dp))

            CartDetailRow(stringResource(R.string.total_quantity), totalQuantity.toString())
            CartDetailRow(stringResource(R.string.subtotal), "SAR %.2f".format(subtotal))

            if (totalDiscount > 0) {
                CartDetailRow(stringResource(R.string.discount), "- SAR %.2f".format(totalDiscount), valueColor = MaterialTheme.colorScheme.tertiary)
            } else {
                CartDetailRow(stringResource(R.string.discount), "SAR 0.00")
            }

            Divider(
                modifier = Modifier.padding(vertical = 12.dp),
                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)
            )

            CartDetailRow(
                label = stringResource(R.string.grand_total),
                value = "SAR %.2f".format(totalAfterDiscount),
                valueColor = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp
            )

            Spacer(modifier = Modifier.height(20.dp))

            Button(
                onClick = onProceedToCheckout,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ),
                enabled = (totalQuantity > 0 && isCartSuccess)
            ) {
                Text(
                    text = stringResource(R.string.proceed_to_payment),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}



