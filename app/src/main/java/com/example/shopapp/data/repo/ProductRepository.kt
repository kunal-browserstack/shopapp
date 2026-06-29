package com.example.shopapp.data.repo

import com.example.shopapp.R
import com.example.shopapp.data.model.Product

object ProductRepository {

    val products: List<Product> = listOf(
        Product(1, "Aurora Headphones", "Audio", 129.99, "Over-ear wireless headphones with active noise cancelling.", R.drawable.ic_launcher_foreground),
        Product(2, "Pulse Earbuds", "Audio", 79.99, "Compact true-wireless earbuds with 24h battery case.", R.drawable.ic_launcher_foreground),
        Product(3, "Nimbus Speaker", "Audio", 99.50, "Portable Bluetooth speaker, water resistant.", R.drawable.ic_launcher_foreground),
        Product(4, "Vertex Laptop Stand", "Accessories", 39.00, "Aluminium adjustable laptop stand.", R.drawable.ic_launcher_foreground),
        Product(5, "Glide Mouse", "Accessories", 24.99, "Silent ergonomic wireless mouse.", R.drawable.ic_launcher_foreground),
        Product(6, "Clack Keyboard", "Accessories", 89.00, "Mechanical keyboard with hot-swap switches.", R.drawable.ic_launcher_foreground),
        Product(7, "Lumen Monitor", "Displays", 219.00, "27-inch QHD IPS monitor.", R.drawable.ic_launcher_foreground),
        Product(8, "Pocket Projector", "Displays", 159.99, "Mini 1080p projector for travel.", R.drawable.ic_launcher_foreground),
        Product(9, "Volt Power Bank", "Power", 45.00, "20000mAh fast-charge power bank.", R.drawable.ic_launcher_foreground),
        Product(10, "Spark Charger", "Power", 29.99, "65W GaN USB-C wall charger.", R.drawable.ic_launcher_foreground),
        Product(11, "Trail Backpack", "Bags", 69.00, "Water-resistant 25L tech backpack.", R.drawable.ic_launcher_foreground),
        Product(12, "Sling Case", "Bags", 34.50, "Padded sling for tablets and accessories.", R.drawable.ic_launcher_foreground),
    )

    fun getById(id: Int): Product? = products.firstOrNull { it.id == id }

    fun search(query: String): List<Product> {
        val q = query.trim()
        if (q.isEmpty()) return emptyList()
        return products.filter {
            it.name.contains(q, ignoreCase = true) ||
                it.category.contains(q, ignoreCase = true)
        }
    }
}
