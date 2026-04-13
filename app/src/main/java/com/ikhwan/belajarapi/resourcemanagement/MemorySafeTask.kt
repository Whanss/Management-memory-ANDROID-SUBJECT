package com.ikhwan.belajarapi.resourcemanagement

import android.util.Log
import java.lang.ref.WeakReference
import kotlin.concurrent.thread

class MemorySafeTask(
    activity: MainActivity,
    private val onLeakPrevented: () -> Unit
) {
    private val activityReference: WeakReference<MainActivity> = WeakReference(activity)

    fun executeTask() {
        thread {
            try {
                Log.d("MemoryTask", "Tugas background dimulai (5 detik)...")
                Thread.sleep(5000)

                val activity = activityReference.get()
                
                if (activity != null && !activity.isFinishing && !activity.isDestroyed) {
                    activity.runOnUiThread {
                        activity.updateUI("✅ Tugas Selesai dan Memori Aman!")
                    }
                    Log.d("MemoryTask", "Hasil: UI Berhasil di-update.")
                } else {
                    onLeakPrevented()
                    Log.e("MemoryTask", "🛡️ Peringatan: Memory Leak Dicegah! Activity sudah hancur.")
                }
            } catch (e: Exception) {
                Log.e("MemoryTask", "Error: ${e.message}")
            }
        }
    }
}
