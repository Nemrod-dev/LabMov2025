package com.example.miprimeraapp.model

data class Product(
    val id: Long? = null,
    val sku: String? = null,
    val name: String,
    val description: String? = null,
    val categoryId: Long? = null,
    val supplierId: Long? = null,
    val costPrice: Double = 0.0,
    val salePrice: Double = 0.0,
    val currency: String? = "C$",
    val stock: Int = 0
)

