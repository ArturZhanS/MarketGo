package com.example.marketgo.viewmodel

import com.example.marketgo.model.Product

sealed interface ProductsUiState {
    data object Loading : ProductsUiState
    data class Success(val products: List<Product>) : ProductsUiState
    data object Empty : ProductsUiState
    data class Error(val message: String) : ProductsUiState
}