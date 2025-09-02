package com.example.miprimeraapp.ui

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.miprimeraapp.R
import com.example.miprimeraapp.data.InventoryDbHelper
import com.example.miprimeraapp.model.Product

class AddProductActivity : AppCompatActivity() {
    private lateinit var db: InventoryDbHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_product)

        db = InventoryDbHelper(this)

        val etName = findViewById<EditText>(R.id.etName)
        val etSku = findViewById<EditText>(R.id.etSku)
        val etPrice = findViewById<EditText>(R.id.etPrice)
        val etStock = findViewById<EditText>(R.id.etStock)
        val btnSave = findViewById<Button>(R.id.btnSave)

        btnSave.setOnClickListener {
            val name = etName.text.toString().trim()
            val sku = etSku.text.toString().trim().ifEmpty { null }
            val price = etPrice.text.toString().toDoubleOrNull() ?: 0.0
            val stock = etStock.text.toString().toIntOrNull() ?: 0

            if (name.isEmpty()) {
                Toast.makeText(this, R.string.enter_name, Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val product = Product(name = name, sku = sku, salePrice = price, stock = stock)
            val id = db.addProduct(product)
            if (id > 0) {
                Toast.makeText(this, R.string.product_saved, Toast.LENGTH_SHORT).show()
                finish()
            } else {
                Toast.makeText(this, R.string.error_saving, Toast.LENGTH_SHORT).show()
            }
        }
    }
}

