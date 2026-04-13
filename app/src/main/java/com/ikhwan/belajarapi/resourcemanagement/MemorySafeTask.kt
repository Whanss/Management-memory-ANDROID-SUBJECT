package com.ikhwan.belajarapi.resourcemanagement

import android.util.Log
import java.lang.ref.WeakReference
import kotlin.concurrent.thread

class MemorySafeTask(
    activity: MainActivity,
    private val onLeakPrevented: () -> Unit // Callback saat Activity sudah mati
) {
    // WeakReference membolehkan GC menghapus Activity dari memori
    private val activityReference: WeakReference<MainActivity> = WeakReference(activity)

    fun executeTask() {
        thread {
            Log.d("MemoryTask", "Tugas background dimulai (5 detik)...")
            
            // Simulasi proses berat
            Thread.sleep(5000)

            val activity = activityReference.get()
            val isNull = activity == null
            val isFinishing = activity?.isFinishing ?: false
            val isDestroyed = activity?.isDestroyed ?: false

            Log.d("MemoryTask", "Status -> Null: $isNull, Finishing: $isFinishing, Destroyed: $isDestroyed")

            // Jika activity masih hidup
            if (activity != null && !isFinishing && !isDestroyed) {
                activity.runOnUiThread {
                    activity.updateUI("✅ Tugas Selesai dan Memori Aman!")
                }
                Log.d("MemoryTask", "Hasil: UI Berhasil di-update.")
            } else {
                // ACTIVITY SUDAH MATI (Dihancurkan)
                // Kita panggil callback untuk memberi feedback visual (Toast)
                onLeakPrevented()
                Log.e("MemoryTask", "🛡️ Peringatan: Memory Leak Dicegah! Activity sudah hancur.")
            }
        }
    }
}
