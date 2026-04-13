package com.ikhwan.belajarapi.resourcemanagement

import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.*
import androidx.activity.addCallback
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding
import androidx.lifecycle.lifecycleScope
import com.ikhwan.belajarapi.R
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    // Variabel UI yang perlu diakses di luar onCreate
    private var tvResWeak: TextView? = null
    private var tvResThread: TextView? = null
    private var tvResResource: TextView? = null
    private var pbThread: ProgressBar? = null
    private var pbResource: ProgressBar? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Setup Toolbar & Insets
        val toolbar = findViewById<Toolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayShowTitleEnabled(false)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.toolbar)) { view, insets ->
            val statusBar = insets.getInsets(WindowInsetsCompat.Type.statusBars())
            view.updatePadding(top = statusBar.top)
            insets
        }

        // Handle Tombol BACK (Penting untuk tes Memory Leak)
        onBackPressedDispatcher.addCallback(this) {
            Log.d("MemoryTask", "Back ditekan - Activity dihancurkan.")
            finish()
        }

        // Inisialisasi TextView & ProgressBar
        tvResWeak = findViewById(R.id.tv_status)
        tvResThread = findViewById(R.id.tv_res_thread)
        tvResResource = findViewById(R.id.tv_res_resource)
        pbThread = findViewById(R.id.pb_thread)
        pbResource = findViewById(R.id.pb_resource)

        // Tombol-tombol (Cukup lokal di onCreate karena hanya untuk set listener)
        findViewById<ImageButton>(R.id.btn_info).setOnClickListener { showInfoDialog() }
        findViewById<Button>(R.id.btn_weak_ref).setOnClickListener { runWeakReferenceTask() }
        findViewById<Button>(R.id.btn_thread_dispatchers).setOnClickListener { runThreadTask() }
        
        val btnResource = findViewById<Button>(R.id.btn_resource)
        btnResource.setOnClickListener { runResourceTask(triggerError = false) }
        btnResource.setOnLongClickListener {
            runResourceTask(triggerError = true)
            true
        }
    }

    private fun runWeakReferenceTask() {
        tvResWeak?.text = "⏳ Tunggu 5 detik... (Tekan BACK sekarang!)"
        val task = MemorySafeTask(
            activity = this,
            onLeakPrevented = {
                runOnUiThread {
                    Toast.makeText(applicationContext, "🛡️ Memory Leak Dicegah!", Toast.LENGTH_LONG).show()
                }
            }
        )
        task.executeTask()
    }

    private fun runThreadTask() {
        val threadManager = ThreadResourceManager(context = this)
        lifecycleScope.launch {
            pbThread?.visibility = View.VISIBLE
            tvResThread?.text = "Bekerja di background IO..."
            try {
                val result = threadManager.performHeavyTask("Data Thread")
                tvResThread?.text = "Hasil: $result"
            } catch (e: Exception) {
                tvResThread?.text = "Error: ${e.message}"
            } finally {
                pbThread?.visibility = View.GONE
            }
        }
    }

    private fun runResourceTask(triggerError: Boolean) {
        val resManager = ResourceManager(context = this)
        val fileName = if (triggerError) "folder_salah/file.txt" else "file_ok.txt"

        lifecycleScope.launch {
            pbResource?.visibility = View.VISIBLE
            tvResResource?.text = "Membuka resource..."
            delay(800) // Delay visual
            try {
                val result = resManager.manageFileResource(fileName, "Isi Resource")
                tvResResource?.text = "Hasil: $result"
            } catch (e: Exception) {
                tvResResource?.text = "Resource Error: Akses Ditolak/Folder Tidak Ada"
            } finally {
                pbResource?.visibility = View.GONE
            }
        }
    }

    fun updateUI(message: String) {
        tvResWeak?.text = message
    }

    private fun showInfoDialog() {
        AlertDialog.Builder(this, R.style.DarkDialogTheme)
            .setTitle("ℹ️ Teori Pemrograman")
            .setMessage("1. WeakReference: Mencegah background task menahan Activity agar tidak bocor (leak).\n\n" +
                        "2. Coroutine Dispatchers: Memindah tugas berat ke thread IO agar UI tetap lancar.\n\n" +
                        "3. .use {}: Menjamin penutupan resource otomatis.")
            .setPositiveButton("Paham", null)
            .show()
    }
}
