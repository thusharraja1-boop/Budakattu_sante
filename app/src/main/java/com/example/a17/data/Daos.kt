package com.example.a17.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {
    @Query("SELECT * FROM users WHERE username = :username LIMIT 1")
    suspend fun getUserByUsername(username: String): User?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: User)
}

@Dao
interface ProductDao {
    @Query("SELECT * FROM products")
    fun getAllProducts(): Flow<List<Product>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProduct(product: Product)

    @Query("UPDATE products SET quantity = quantity - :quantity WHERE id = :productId")
    suspend fun reduceStock(productId: Int, quantity: Int)
}

@Dao
interface OrderDao {
    @Query("SELECT * FROM orders")
    fun getAllOrders(): Flow<List<Order>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrder(order: Order)

    @Query("SELECT SUM(quantity) FROM orders WHERE productId = :productId")
    suspend fun getTotalOrderedQuantity(productId: Int): Int?
}

@Dao
interface SupplyLogDao {
    @Query("SELECT * FROM supply_logs")
    fun getAllLogs(): Flow<List<SupplyLog>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLog(log: SupplyLog)
}
