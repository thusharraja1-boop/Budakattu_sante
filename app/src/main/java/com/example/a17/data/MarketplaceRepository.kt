package com.example.a17.data

import kotlinx.coroutines.flow.Flow

class MarketplaceRepository(
    private val userDao: UserDao,
    private val productDao: ProductDao,
    private val orderDao: OrderDao,
    private val supplyLogDao: SupplyLogDao
) {
    val allProducts: Flow<List<Product>> = productDao.getAllProducts()
    val allOrders: Flow<List<Order>> = orderDao.getAllOrders()
    val allLogs: Flow<List<SupplyLog>> = supplyLogDao.getAllLogs()

    suspend fun insertUser(user: User) {
        userDao.insertUser(user)
    }

    suspend fun getUserByUsername(username: String): User? {
        return userDao.getUserByUsername(username)
    }

    suspend fun insertProduct(product: Product) {
        productDao.insertProduct(product)
    }

    suspend fun insertOrder(order: Order) {
        orderDao.insertOrder(order)
    }

    suspend fun insertSupplyLog(log: SupplyLog) {
        supplyLogDao.insertLog(log)
    }

    suspend fun getTotalOrderedQuantity(productId: Int): Int {
        return orderDao.getTotalOrderedQuantity(productId) ?: 0
    }
}
