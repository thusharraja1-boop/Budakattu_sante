package com.example.a17.viewmodel

import android.app.Application
import android.speech.tts.TextToSpeech
import androidx.lifecycle.*
import androidx.work.*
import com.example.a17.data.*
import com.example.a17.sync.SyncWorker
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.util.*
import java.util.concurrent.TimeUnit

class MarketplaceViewModel(application: Application) : AndroidViewModel(application), TextToSpeech.OnInitListener {
    private val repository: MarketplaceRepository
    val allProducts: Flow<List<Product>>
    val allOrders: Flow<List<Order>>
    val allLogs: Flow<List<SupplyLog>>

    private val _currentUser = MutableLiveData<User?>(null)
    val currentUser: LiveData<User?> = _currentUser

    private var tts: TextToSpeech? = null
    private var isTtsReady = false

    init {
        val database = AppDatabase.getDatabase(application)
        repository = MarketplaceRepository(
            database.userDao(),
            database.productDao(),
            database.orderDao(),
            database.supplyLogDao()
        )
        allProducts = repository.allProducts
        allOrders = repository.allOrders
        allLogs = repository.allLogs
        tts = TextToSpeech(application, this)
        
        scheduleSync()
    }

    private fun scheduleSync() {
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()

        val syncRequest = PeriodicWorkRequestBuilder<SyncWorker>(15, TimeUnit.MINUTES)
            .setConstraints(constraints)
            .build()

        WorkManager.getInstance(getApplication()).enqueueUniquePeriodicWork(
            "BudakattuSync",
            ExistingPeriodicWorkPolicy.KEEP,
            syncRequest
        )
    }

    // User Authentication
    fun registerUser(user: User) = viewModelScope.launch {
        repository.insertUser(user)
    }

    fun login(username: String, passwordHash: String, onResult: (Boolean) -> Unit) = viewModelScope.launch {
        val user = repository.getUserByUsername(username)
        if (user != null && user.passwordHash == passwordHash) {
            _currentUser.postValue(user)
            onResult(true)
        } else {
            onResult(false)
        }
    }

    fun logout() {
        _currentUser.value = null
    }

    // Product Management
    fun addProduct(product: Product) = viewModelScope.launch {
        repository.insertProduct(product)
        triggerOneTimeSync()
    }

    fun placeOrder(order: Order) = viewModelScope.launch {
        val products = allProducts.first()
        val product = products.find { it.id == order.productId }
        if (product != null && product.quantity >= order.quantity) {
            repository.insertOrder(order)
            val productDao = AppDatabase.getDatabase(getApplication()).productDao()
            productDao.reduceStock(product.id, order.quantity)
            triggerOneTimeSync()
        }
    }

    // Supply Logging
    fun addSupplyLog(log: SupplyLog) = viewModelScope.launch {
        repository.insertSupplyLog(log)
        triggerOneTimeSync()
    }

    private fun triggerOneTimeSync() {
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()
        val syncRequest = OneTimeWorkRequestBuilder<SyncWorker>()
            .setConstraints(constraints)
            .build()
        WorkManager.getInstance(getApplication()).enqueue(syncRequest)
    }

    // Accessibility (Audio Descriptions)
    fun speak(text: String) {
        if (isTtsReady) {
            tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, null)
        }
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            tts?.language = Locale.US
            isTtsReady = true
        }
    }

    override fun onCleared() {
        tts?.stop()
        tts?.shutdown()
        super.onCleared()
    }
}

class MarketplaceViewModelFactory(private val application: Application) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(MarketplaceViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return MarketplaceViewModel(application) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
