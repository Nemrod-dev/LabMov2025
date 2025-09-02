package com.example.miprimeraapp.data

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.example.miprimeraapp.model.Invoice
import com.example.miprimeraapp.model.InvoiceItem
import com.example.miprimeraapp.model.Product
import java.lang.Exception

class InventoryDbHelper(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        const val DATABASE_NAME = "inventory.db"
        const val DATABASE_VERSION = 1

        // Tables
        const val TABLE_SUPPLIERS = "suppliers"
        const val TABLE_CATEGORIES = "categories"
        const val TABLE_PRODUCTS = "products"
        const val TABLE_CUSTOMERS = "customers"
        const val TABLE_INVOICES = "invoices"
        const val TABLE_INVOICE_ITEMS = "invoice_items"
        const val TABLE_METADATA = "metadata"
    }

    override fun onConfigure(db: SQLiteDatabase) {
        super.onConfigure(db)
        db.setForeignKeyConstraintsEnabled(true)
    }

    override fun onCreate(db: SQLiteDatabase) {
        // Normalized schema
        db.execSQL("""
            CREATE TABLE $TABLE_SUPPLIERS (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                name TEXT NOT NULL,
                contact TEXT
            );
        """.trimIndent())

        db.execSQL("""
            CREATE TABLE $TABLE_CATEGORIES (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                name TEXT NOT NULL
            );
        """.trimIndent())

        db.execSQL("""
            CREATE TABLE $TABLE_PRODUCTS (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                sku TEXT UNIQUE,
                name TEXT NOT NULL,
                description TEXT,
                category_id INTEGER,
                supplier_id INTEGER,
                cost_price REAL,
                sale_price REAL,
                currency TEXT DEFAULT 'C$',
                stock INTEGER DEFAULT 0,
                FOREIGN KEY(category_id) REFERENCES $TABLE_CATEGORIES(id),
                FOREIGN KEY(supplier_id) REFERENCES $TABLE_SUPPLIERS(id)
            );
        """.trimIndent())

        db.execSQL("""
            CREATE TABLE $TABLE_CUSTOMERS (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                name TEXT NOT NULL,
                address TEXT,
                phone TEXT
            );
        """.trimIndent())

        db.execSQL("""
            CREATE TABLE $TABLE_INVOICES (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                customer_id INTEGER,
                date TEXT,
                total REAL,
                currency TEXT DEFAULT 'C$',
                exchange_rate REAL DEFAULT 1.0,
                FOREIGN KEY(customer_id) REFERENCES $TABLE_CUSTOMERS(id)
            );
        """.trimIndent())

        db.execSQL("""
            CREATE TABLE $TABLE_INVOICE_ITEMS (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                invoice_id INTEGER NOT NULL,
                product_id INTEGER NOT NULL,
                quantity INTEGER NOT NULL,
                unit_price REAL NOT NULL,
                subtotal REAL NOT NULL,
                FOREIGN KEY(invoice_id) REFERENCES $TABLE_INVOICES(id) ON DELETE CASCADE,
                FOREIGN KEY(product_id) REFERENCES $TABLE_PRODUCTS(id)
            );
        """.trimIndent())

        // Simple metadata table to store exchange rate and other settings
        db.execSQL("""
            CREATE TABLE $TABLE_METADATA (
                key TEXT PRIMARY KEY,
                value TEXT
            );
        """.trimIndent())

        // Initialize default currency symbol
        val cv = ContentValues().apply {
            put("key", "currency_symbol")
            put("value", "C$")
        }
        db.insert(TABLE_METADATA, null, cv)
        // Default exchange rate: 1 (user must set real official rate)
        val ev = ContentValues().apply {
            put("key", "exchange_rate_usd")
            put("value", "1.0")
        }
        db.insert(TABLE_METADATA, null, ev)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        // For initial version, drop and recreate. Use migrations for production.
        db.execSQL("DROP TABLE IF EXISTS $TABLE_INVOICE_ITEMS")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_INVOICES")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_PRODUCTS")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_CATEGORIES")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_SUPPLIERS")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_CUSTOMERS")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_METADATA")
        onCreate(db)
    }

    // --- Metadata helpers ---
    fun setExchangeRateUsd(rate: Double) {
        writableDatabase.use { db ->
            val cv = ContentValues().apply { put("key", "exchange_rate_usd"); put("value", rate.toString()) }
            db.insertWithOnConflict(TABLE_METADATA, null, cv, SQLiteDatabase.CONFLICT_REPLACE)
        }
    }

    fun getExchangeRateUsd(): Double {
        readableDatabase.use { db ->
            val c = db.query(TABLE_METADATA, arrayOf("value"), "key = ?", arrayOf("exchange_rate_usd"), null, null, null)
            c.use {
                if (it.moveToFirst()) return it.getString(0).toDoubleOrNull() ?: 1.0
            }
        }
        return 1.0
    }

    fun getCurrencySymbol(): String {
        readableDatabase.use { db ->
            val c = db.query(TABLE_METADATA, arrayOf("value"), "key = ?", arrayOf("currency_symbol"), null, null, null)
            c.use {
                if (it.moveToFirst()) return it.getString(0) ?: "C$"
            }
        }
        return "C$"
    }

    // --- Product operations ---
    fun addProduct(product: Product): Long {
        val cv = ContentValues().apply {
            put("sku", product.sku)
            put("name", product.name)
            put("description", product.description)
            put("category_id", product.categoryId)
            put("supplier_id", product.supplierId)
            put("cost_price", product.costPrice)
            put("sale_price", product.salePrice)
            put("currency", product.currency ?: "C$")
            put("stock", product.stock)
        }
        return writableDatabase.insert(TABLE_PRODUCTS, null, cv)
    }

    fun getAllProducts(): List<Product> {
        val list = mutableListOf<Product>()
        val c: Cursor = readableDatabase.query(TABLE_PRODUCTS, null, null, null, null, null, "name ASC")
        c.use {
            while (it.moveToNext()) {
                val p = Product(
                    id = it.getLong(it.getColumnIndexOrThrow("id")),
                    sku = it.getStringOrNull(it.getColumnIndexOrThrow("sku")),
                    name = it.getString(it.getColumnIndexOrThrow("name")),
                    description = it.getStringOrNull(it.getColumnIndexOrThrow("description")),
                    categoryId = it.getLongOrNull(it.getColumnIndexOrThrow("category_id")),
                    supplierId = it.getLongOrNull(it.getColumnIndexOrThrow("supplier_id")),
                    costPrice = it.getDoubleOrNull(it.getColumnIndexOrThrow("cost_price")) ?: 0.0,
                    salePrice = it.getDoubleOrNull(it.getColumnIndexOrThrow("sale_price")) ?: 0.0,
                    currency = it.getStringOrNull(it.getColumnIndexOrThrow("currency")) ?: "C$",
                    stock = it.getInt(it.getColumnIndexOrThrow("stock"))
                )
                list.add(p)
            }
        }
        return list
    }

    // --- Invoice operations (transactional) ---
    fun addInvoiceWithItems(invoice: Invoice, items: List<InvoiceItem>): Long {
        var invoiceId = -1L
        writableDatabase.use { db ->
            db.beginTransaction()
            try {
                val cv = ContentValues().apply {
                    put("customer_id", invoice.customerId)
                    put("date", invoice.date)
                    put("total", invoice.total)
                    put("currency", invoice.currency ?: "C$")
                    put("exchange_rate", invoice.exchangeRate ?: getExchangeRateUsd())
                }
                invoiceId = db.insert(TABLE_INVOICES, null, cv)
                for (item in items) {
                    val icv = ContentValues().apply {
                        put("invoice_id", invoiceId)
                        put("product_id", item.productId)
                        put("quantity", item.quantity)
                        put("unit_price", item.unitPrice)
                        put("subtotal", item.subtotal)
                    }
                    db.insert(TABLE_INVOICE_ITEMS, null, icv)

                    // Decrease stock
                    db.execSQL("UPDATE $TABLE_PRODUCTS SET stock = stock - ? WHERE id = ?", arrayOf(item.quantity, item.productId))
                }
                db.setTransactionSuccessful()
            } catch (ex: Exception) {
                ex.printStackTrace()
            } finally {
                db.endTransaction()
            }
        }
        return invoiceId
    }

}

// Extension helpers for Cursor
private fun Cursor.getLongOrNull(columnIndex: Int): Long? = if (isNull(columnIndex)) null else getLong(columnIndex)
private fun Cursor.getDoubleOrNull(columnIndex: Int): Double? = if (isNull(columnIndex)) null else getDouble(columnIndex)
private fun Cursor.getStringOrNull(columnIndex: Int): String? = if (isNull(columnIndex)) null else getString(columnIndex)
