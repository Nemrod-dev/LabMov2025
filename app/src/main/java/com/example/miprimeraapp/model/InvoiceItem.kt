package com.example.miprimeraapp.model

data class InvoiceItem(
    val id: Long? = null,
    val invoiceId: Long? = null,
    val productId: Long,
    val quantity: Int,
    val unitPrice: Double,
    val subtotal: Double
)

