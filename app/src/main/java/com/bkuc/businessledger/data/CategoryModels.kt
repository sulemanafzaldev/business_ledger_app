package com.bkuc.businessledger.data

data class Category(
    val id: String,
    val name: String,
    val description: String? = null
)

data class CategoryInput(
    val name: String,
    val description: String?
)
