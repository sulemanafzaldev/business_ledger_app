package com.bkuc.businessledger.data

import kotlinx.serialization.Serializable

@Serializable
data class Category(
    val id: String,
    val name: String,
    val description: String? = null
)

@Serializable
data class CategoryInput(
    val name: String,
    val description: String?
)
