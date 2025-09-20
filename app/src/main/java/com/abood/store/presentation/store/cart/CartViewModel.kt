package com.abood.store.presentation.store.cart

import android.annotation.SuppressLint
import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.abood.store.R
import com.abood.store.data.model.store.Products
import com.abood.store.data.model.store.cart.AddUpdateCartRequest
import com.abood.store.data.model.store.cart.CartItem
import com.abood.store.data.model.store.cart.CartItemApi
import com.abood.store.data.model.store.copone.ApplyCouponRequest
import com.abood.store.data.model.store.copone.CartResponseData
import com.abood.store.data.repository.StoreRepositoryImpl
import com.abood.store.domin.model.AppUseCase
import com.abood.store.utils.ApiResult
import com.abood.store.utils.NetworkUtils
import com.abood.store.utils.NetworkUtilsIn
import com.abood.store.utils.UiState

import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject



sealed class CheckoutEvent {
    object Success : CheckoutEvent()
    data class Error(val message: String) : CheckoutEvent()
}



@HiltViewModel
class CartViewModel @Inject constructor(
    private val storeRepository: StoreRepositoryImpl,
    private val appUseCase: AppUseCase,
    application: Application,
    private val networkUtils: NetworkUtilsIn
) : AndroidViewModel(application) {

    @SuppressLint("StaticFieldLeak")
    private val context = getApplication<Application>().applicationContext


    private val _cartState = MutableStateFlow<UiState<CartResponseData>>(UiState.Loading)
    val cartState = _cartState.asStateFlow()


    private val _cartData = MutableStateFlow<CartResponseData?>(null)
    val cartData = _cartData.asStateFlow()


    val totalQuantity = cartData.map { it?.cartItems?.sumOf { item -> item.quantity } ?: 1}
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 1)

    val subtotal = cartData.map { it?.subtotal ?: 0.0 }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val totalDiscount = cartData.map { it?.totalDiscount ?: 0.0 }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val totalAfterDiscount = cartData.map { it?.totalAfterDiscount ?: 0.0 }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val appliedCouponCode = cartData.map { it?.appliedCouponCode }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)


    private val _actionMessage = MutableStateFlow<String?>(null)
    val actionMessage = _actionMessage.asStateFlow()

    private val _isAddingToCart = MutableStateFlow(false)
    val isAddingToCart = _isAddingToCart.asStateFlow()

    private val _deletingItemIds = MutableStateFlow<Set<String>>(emptySet())
    val deletingItemIds = _deletingItemIds.asStateFlow()

    private val _isApplyingCoupon = MutableStateFlow(false)
    val isApplyingCoupon = _isApplyingCoupon.asStateFlow()

    // حالة جديدة لتتبع عملية الدفع
    private val _isCheckingOut = MutableStateFlow(false)
    val isCheckingOut = _isCheckingOut.asStateFlow()


    private val _checkoutEvent = MutableSharedFlow<CheckoutEvent>()
    val checkoutEvent = _checkoutEvent.asSharedFlow()



    private val _isInternetAvailable = MutableStateFlow(true)
    val isInternetAvailable: StateFlow<Boolean> = _isInternetAvailable.asStateFlow()

    private val _isCouponUsedSuccessfully = MutableStateFlow(false)
    val isCouponUsedSuccessfully = _isCouponUsedSuccessfully.asStateFlow()



    private var isCartLoaded = false


    init {
        observeInternet()
    }


    private fun observeInternet() {
        networkUtils.observeInternetAvailability()
            .onEach { available ->
                _isInternetAvailable.value = available
                if (!available) {
                    if (_cartState.value is UiState.Success) {
                        _cartState.value = UiState.Error(Exception(context.getString(R.string.no_internet_connection)))
                    }
                } else {
                    if (_cartState.value is UiState.Error && (_cartState.value as UiState.Error).exception.message == context.getString(R.string.no_internet_connection)) {
                        fetchCartItems()
                    }
                }
            }
            .launchIn(viewModelScope)
    }

    fun loadCartOnce() {
        if (isCartLoaded) return
        isCartLoaded = true
        fetchCartItems()
    }

    private fun fetchCartItems(showLoading: Boolean = true) {
        executeApiCall(
            loadingState = { if (showLoading) _cartState.value = UiState.Loading },
            apiCall = {
                val token = appUseCase.readAuthToken().firstOrNull().orEmpty()
                storeRepository.getCartItems("Bearer $token")
            },
            onSuccess = { response ->
                val data = response.data
                if (data != null) {
                    _cartData.value = data
                    _cartState.value = UiState.Success(data)
                } else {
                    _cartState.value = UiState.Error(Exception(context.getString(R.string.failed_to_load_cart)))
                }
            },
            onError = { exception ->
                _cartState.value = UiState.Error(exception)
            }
        )
    }

    fun addProductToCart(productId: String, quantity: Int, size: String?) {
        executeApiCall(
            loadingState = { _isAddingToCart.value = true; _actionMessage.value = null },
            apiCall = {
                val token = appUseCase.readAuthToken().firstOrNull().orEmpty()
                if (token.isEmpty()) {
                    throw Exception(context.getString(R.string.please_login))
                }
                storeRepository.addUpdateCart(
                    "Bearer $token",
                    AddUpdateCartRequest(productId, quantity, size)
                )
            },
            onSuccess = { response ->
                _actionMessage.value = response.status.message ?: context.getString(R.string.added_successfully)
                fetchCartItems(showLoading = false)
            },
            onError = { exception ->
                _actionMessage.value = exception.message ?: context.getString(R.string.an_error_occurred)
            },
            finallyBlock = { _isAddingToCart.value = false }
        )
    }

    fun deleteCartItem(cartItemId: String) {
        executeApiCall(
            loadingState = { _deletingItemIds.value += cartItemId },
            apiCall = {
                val token = appUseCase.readAuthToken().firstOrNull().orEmpty()
                if (token.isEmpty()) {
                    throw Exception(context.getString(R.string.please_login))
                }
                storeRepository.deleteCartItem("Bearer $token", cartItemId)
            },
            onSuccess = { response ->
                val current = _cartData.value
                if (current != null) {
                    val updatedItems = current.cartItems.filterNot { it.id == cartItemId }
                    val newSubtotal = updatedItems.sumOf { (it.productPrice ?: 0.0) * it.quantity }

                    val newTotalDiscount = current.totalDiscount
                    val newTotalAfterDiscount = newSubtotal - newTotalDiscount

                    _cartData.value = current.copy(
                        cartItems = updatedItems,
                        subtotal = newSubtotal,
                        totalDiscount = newTotalDiscount,
                        totalAfterDiscount = newTotalAfterDiscount
                    )
                    _cartState.value = UiState.Success(_cartData.value!!)
                } else {
                    fetchCartItems(showLoading = false) // Fallback to full fetch if _cartData is null
                }
                _actionMessage.value = response.status.message ?: context.getString(R.string.deleted_successfully)
            },
            onError = { exception ->
                _actionMessage.value = exception.message ?: context.getString(R.string.failed_to_delete)
            },
            finallyBlock = { _deletingItemIds.value -= cartItemId }
        )
    }

    fun applyCoupon(couponCode: String) {
        executeApiCall(
            loadingState = { _isApplyingCoupon.value = true; _actionMessage.value = null },
            apiCall = {
                val token = appUseCase.readAuthToken().firstOrNull().orEmpty()
                if (token.isEmpty()) {
                    throw Exception(context.getString(R.string.please_login))
                }
                storeRepository.applyCoupon("Bearer $token", ApplyCouponRequest(couponCode))
            },
            onSuccess = { response ->
                val data = response.data
                if (data != null) {
                    _cartData.value = data
                    _cartState.value = UiState.Success(data)
                    _actionMessage.value = response.status.message ?: context.getString(R.string.coupon_applied)
                } else {
                    _actionMessage.value = context.getString(R.string.invalid_coupon_code)
                }
            },
            onError = { exception ->
                _actionMessage.value = exception.message ?: context.getString(R.string.an_error_occurred)
            },
            finallyBlock = { _isApplyingCoupon.value = false }
        )
    }

    fun clearActionMessage() {
        _actionMessage.value = null
    }


    fun useCouponCode(couponCode: String) {
        Log.d("CartViewModel", "useCouponCode called with code: $couponCode")
        executeApiCall(
            loadingState = {
                _isApplyingCoupon.value = true
                _actionMessage.value = null
                Log.d("CartViewModel", "Loading started")
            },
            apiCall = {
                val token = appUseCase.readAuthToken().firstOrNull().orEmpty()
                Log.d("CartViewModel", "Auth token: $token")
                if (token.isEmpty()) {
                    throw Exception(context.getString(R.string.please_login))
                }
                val result = storeRepository.useCoupon("Bearer $token", couponCode)
                Log.d("CartViewModel", "API Result: $result")
                result
            },
            onSuccess = {
                Log.d("CartViewModel", "Coupon used successfully")
                _actionMessage.value = context.getString(R.string.coupon_used_successfully)
                _isCouponUsedSuccessfully.value = true
                fetchCartItems(showLoading = false)
            },
            onError = { exception ->
                Log.e("CartViewModel", "Error using coupon", exception)
                _actionMessage.value = exception.message ?: context.getString(R.string.an_error_occurred)
                _isCouponUsedSuccessfully.value = false
            },
            finallyBlock = {
                _isApplyingCoupon.value = false
                Log.d("CartViewModel", "Loading finished")
            }
        )
    }

    fun resetCouponUsedSuccess() {
        _isCouponUsedSuccessfully.value = false
    }


    // تعديل دالة placeOrder
    fun placeOrder() {
        executeApiCall(
            loadingState = { _isCheckingOut.value = true },
            apiCall = {
                val token = appUseCase.readAuthToken().firstOrNull().orEmpty()
                if (token.isEmpty()) {
                    throw Exception(context.getString(R.string.please_login))
                }
                storeRepository.checkout("Bearer $token")
            },
            onSuccess = { response ->
                if (response.status.status) {
                    // إرسال حدث النجاح
                    _actionMessage.value = response.status.message
                    viewModelScope.launch { _checkoutEvent.emit(CheckoutEvent.Success) }
                } else {
                    // إرسال حدث الخطأ
                    _actionMessage.value = response.status.message
                    viewModelScope.launch { _checkoutEvent.emit(CheckoutEvent.Error(response.status.message ?: "An error occurred")) }
                }
            },
            onError = { exception ->
                // إرسال حدث الخطأ
                _actionMessage.value = exception.message ?: context.getString(R.string.an_error_occurred)
                viewModelScope.launch { _checkoutEvent.emit(CheckoutEvent.Error(exception.message ?: "An error occurred")) }
            },
            finallyBlock = { _isCheckingOut.value = false }
        )
    }


    private fun <T> executeApiCall(
        loadingState: () -> Unit = {},
        apiCall: suspend () -> ApiResult<T>,
        onSuccess: (T) -> Unit,
        onError: (Throwable) -> Unit,
        finallyBlock: () -> Unit = {}
    ) {
        viewModelScope.launch {
            if (!NetworkUtils.isInternetAvailable(context)) {
                onError(Exception(context.getString(R.string.no_internet_connection)))
                return@launch
            }

            loadingState()
            try {
                when (val response = apiCall()) {
                    is ApiResult.Success -> {
                        onSuccess(response.data)
                    }
                    is ApiResult.Error -> {
                        onError(response.exception)
                    }
                    else -> Unit
                }
            } catch (e: Exception) {
                onError(e)
            } finally {
                finallyBlock()
            }
        }
    }
}



