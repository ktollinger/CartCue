package com.rendox.grocerygenius.di

import javax.inject.Qualifier
import kotlin.annotation.AnnotationRetention.RUNTIME

@Qualifier
@Retention(RUNTIME)
annotation class Dispatcher(val dispatcher: GroceryGeniusDispatchers)

enum class GroceryGeniusDispatchers {
    Default,
    IO
}
