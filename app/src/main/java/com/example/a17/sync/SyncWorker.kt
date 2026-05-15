package com.example.a17.sync

import android.content.Context
import android.util.Log
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.a17.data.AppDatabase
import kotlinx.coroutines.flow.first

class SyncWorker(appContext: Context, workerParams: WorkerParameters) :
    CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        val database = AppDatabase.getDatabase(applicationContext)
        val productDao = database.productDao()
        val orderDao = database.orderDao()
        val supplyLogDao = database.supplyLogDao()

        return try {
            // Simulate syncing products
            val products = productDao.getAllProducts().first()
            Log.d("SyncWorker", "Syncing ${products.size} products to remote...")
            // In a real app, you'd send data to Firebase/API here and update 'isSynced' flag.

            // Simulate syncing orders
            val orders = orderDao.getAllOrders().first()
            Log.d("SyncWorker", "Syncing ${orders.size} orders to remote...")

            // Simulate syncing logs
            val logs = supplyLogDao.getAllLogs().first()
            Log.d("SyncWorker", "Syncing ${logs.size} supply logs to remote...")

            Result.success()
        } catch (e: Exception) {
            Log.e("SyncWorker", "Sync failed", e)
            Result.retry()
        }
    }
}
