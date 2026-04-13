package com.ikhwan.belajarapi.resourcemanagement

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.*
import androidx.activity.addCallback
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.lifecycle.lifecycleScope
import com.ikhwan.belajarapi.LoginActivity
import com.ikhwan.belajarapi.R
import com.ikhwan.belajarapi.servicebuilder.auth.SessionManager
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var sessionManager: SessionManager
    private var tvResWeak: TextView? = null
    private var tvResThread: TextView? = null
    private var tvResResource: TextView? = null
    private var pbThread: ProgressBar? = null
    private var pbResource: ProgressBar? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Menyamakan warna status bar dengan toolbar agar tidak ada garis pemisah
        window.statusBarColor = android.graphics.Color.parseColor("#1E1E1E")
        
        setContentView(R.layout.activity_main)

        sessionManager = SessionManager(this)

        // Setup Toolbar
        val toolbar = findViewById<Toolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayShowTitleEnabled(false)

        onBackPressedDispatcher.addCallback(this) {
            Log.d("MemoryTask", "Back ditekan - Activity dihancurkan.")
            finish()
        }

        // Inisialisasi UI
        tvResWeak = findViewById(R.id.tv_status)
        tvResThread = findViewById(R.id.tv_res_thread)
        tvResResource = findViewById(R.id.tv_res_resource)
        pbThread = findViewById(R.id.pb_thread)
        pbResource = findViewById(R.id.pb_resource)

        findViewById<ImageButton>(R.id.btn_info).setOnClickListener { showInfoDialog() }
        findViewById<ImageButton>(R.id.btn_logout).setOnClickListener { showLogoutDialog() }
        
        findViewById<Button>(R.id.btn_weak_ref).setOnClickListener { runWeakReferenceTask() }
        findViewById<Button>(R.id.btn_thread_dispatchers).setOnClickListener { runThreadTask() }
        
        val btnResource = findViewById<Button>(R.id.btn_resource)
        btnResource.setOnClickListener { runResourceTask(triggerError = false) }
        btnResource.setOnLongClickListener {
            runResourceTask(triggerError = true)
            true
        }
    }

    private fun showLogoutDialog() {
        AlertDialog.Builder(this, R.style.DarkDialogTheme)
            .setTitle("Logout")
            .setMessage("Apakah Anda yakin ingin keluar?")
            .setPositiveButton("Ya") { _, _ ->
                sessionManager.logout()
                val intent = Intent(this, LoginActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                startActivity(intent)
                finish()
            }
            .setNegativeButton("Tidak", null)
            .show()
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
