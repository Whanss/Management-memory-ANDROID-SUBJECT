package com.ikhwan.belajarapi.resourcemanagement

import android.content.Context
import java.io.File

class ResourceManager(private val context: Context) {

    fun manageFileResource(fileName: String, content: String): String {
        val file = File(context.filesDir, fileName)

        // 1. Menulis ke file menggunakan .use{}
        // FileOutputStream akan otomatis ditutup setelah blok selesai
        file.outputStream().use { output ->
            output.write(content.toByteArray())
        } // Resource 'output' tertutup otomatis di sini

        // 2. Membaca dari file menggunakan .use{}
        // Menjamin BufferedReader dan InputStreamReader tertutup meski ada error
        return file.inputStream().bufferedReader().use { reader ->
            reader.readText() // Mengembalikan teks yang dibaca
        } // Resource 'reader' tertutup otomatis di sini
    }
}
