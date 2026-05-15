package com.example.a17.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class User(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val username: String, // Mobile or Email
    val passwordHash: String,
    val role: String, // "LEADER" or "BUYER"
    val village: String? = null,
    val cooperativeId: String? = null,
    val fullName: String
)

@Entity(tableName = "products")
data class Product(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val description: String,
    val quantity: Int,
    val harvestSeason: String,
    val mspPrice: Double,
    val listingPrice: Double,
    val imageUrl: String,
    val audioUrl: String? = null,
    val isSynced: Boolean = false
)

@Entity(tableName = "orders")
data class Order(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val productId: Int,
    val buyerName: String,
    val quantity: Int,
    val orderDate: Long = System.currentTimeMillis(),
    val isSynced: Boolean = false
)

@Entity(tableName = "supply_logs")
data class SupplyLog(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val familyName: String,
    val productId: Int,
    val quantity: Int,
    val supplyDate: Long = System.currentTimeMillis(),
    val village: String,
    val isSynced: Boolean = false
)
