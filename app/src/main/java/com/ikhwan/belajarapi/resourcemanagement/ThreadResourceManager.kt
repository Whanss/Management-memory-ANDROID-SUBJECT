package com.ikhwan.belajarapi.resourcemanagement

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import java.io.File

class ThreadResourceManager(private val context: Context) {

    suspend fun performHeavyTask(data: String): String {
        return withContext(Dispatchers.IO) {
            val fileName = "debug_log.txt"
            val file = File(context.filesDir, fileName)
            file.outputStream().use { it.write(data.toByteArray()) }
            delay(2000)
            file.inputStream().bufferedReader().use { it.readText() }
        }
    }
}
