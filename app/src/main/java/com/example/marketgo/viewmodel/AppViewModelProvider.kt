package com.example.marketgo.viewmodel

import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.marketgo.MarketApplication

object AppViewModelProvider {
    val Factory = viewModelFactory {
        initializer {
            MarketViewModel(
                productsRepository = marketApplication().container.productsRepository,
                basketRepository = marketApplication().container.basketRepository,
                userPreferencesRepository = marketApplication().container.userPreferencesRepository
            )
        }
    }
}

fun CreationExtras.marketApplication(): MarketApplication =
    this[AndroidViewModelFactory.APPLICATION_KEY] as MarketApplication