package com.example.marketgo.data1.remote

import com.example.marketgo.model.Product

private const val USD_TO_KZT = 450

fun ProductDto.toProduct(): Product {
    val categoryId = detectCategoryId(title)
    return Product(
        id = id,
        name = title,
        price = (price * USD_TO_KZT).toInt(),
        categoryId = categoryId,
        emoji = emojiFor(categoryId),
        imageUrl = imageUrl
    )
}

private fun detectCategoryId(title: String): Int {
    val name = title.lowercase()
    return when {
        listOf("pizza", "burger", "fries").any { it in name } -> 4
        listOf("bread", "cake", "croissant", "donut").any { it in name } -> 5
        listOf("milk", "egg", "cheese", "ice cream", "yogurt").any { it in name } -> 6
        listOf("fish", "beef", "chicken", "steak", "meat").any { it in name } -> 7
        listOf("juice", "drink", "water", "coffee", "tea", "cola").any { it in name } -> 3
        listOf("apple", "kiwi", "lemon", "strawberry", "mulberry", "banana", "orange").any { it in name } -> 1
        listOf("cucumber", "onion", "pepper", "potato", "tomato", "carrot", "chili").any { it in name } -> 2
        listOf("vitamin", "medicine").any { it in name } -> 9
        else -> 8
    }
}

private fun emojiFor(categoryId: Int): String = when (categoryId) {
    1 -> "🍎"
    2 -> "🥕"
    3 -> "🥤"
    4 -> "🍔"
    5 -> "🍞"
    6 -> "🥛"
    7 -> "🥩"
    9 -> "💊"
    else -> "🛒"
}