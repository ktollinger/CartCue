package com.rendox.grocerygenius.filestorage

import android.content.Context
import android.util.Log
import com.rendox.grocerygenius.di.Dispatcher
import com.rendox.grocerygenius.di.GroceryGeniusDispatchers
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.IOException
import javax.inject.Inject
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import kotlinx.serialization.DeserializationStrategy
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json

class JsonAssetDecoder @Inject constructor(
    @ApplicationContext val appContext: Context,
    @Dispatcher(GroceryGeniusDispatchers.IO) val ioDispatcher: CoroutineDispatcher,
    private val json: Json
) {
    suspend fun <T> decodeFromFile(
        deserializer: DeserializationStrategy<T>,
        fileName: String
    ): T? = withContext(ioDispatcher) {
        try {
            val rawJson = appContext.assets
                .open(fileName)
                .bufferedReader()
                .use { it.readText() }
            json.decodeFromString(deserializer, rawJson)
        } catch (e: IOException) {
            Log.e("JsonAssetDecoder", "Error reading $fileName: ${e.message}")
            null
        } catch (e: SerializationException) {
            Log.e("JsonAssetDecoder", "Error parsing $fileName: ${e.message}")
            null
        }
    }
}