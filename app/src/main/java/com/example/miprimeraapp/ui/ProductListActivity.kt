package com.example.miprimeraapp.ui

import android.content.Intent
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.ListView
import androidx.appcompat.app.AppCompatActivity
import com.example.miprimeraapp.data.InventoryDbHelper
import com.example.miprimeraapp.model.Product
import com.example.miprimeraapp.R

class ProductListActivity : AppCompatActivity() {
    private lateinit var db: InventoryDbHelper
    private lateinit var listView: ListView
    private var products: List<Product> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_product_list)

        db = InventoryDbHelper(this)
        listView = findViewById(R.id.listViewProducts)

        findViewById<com.google.android.material.floatingactionbutton.FloatingActionButton>(R.id.fabAdd)
            .setOnClickListener {
                startActivity(Intent(this, AddProductActivity::class.java))
            }

        listView.setOnItemClickListener { _, _, position, _ ->
            // For now, clicking could show details or edit; leave for later
        }

        loadProducts()
    }

    override fun onResume() {
        super.onResume()
        loadProducts()
    }

    private fun loadProducts() {
        products = db.getAllProducts()
        val currency = db.getCurrencySymbol()
        val items = products.map { p -> "${p.name} - ${currency} ${String.format("%.2f", p.salePrice)} (stock: ${p.stock})" }
        val adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, items)
        listView.adapter = adapter
    }
}

