package com.Sjshi763.old.phone.see

import android.content.Context
import android.content.Intent
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.ExistingPeriodicWorkPolicy
import java.util.concurrent.TimeUnit

class DailyNoteWorker(
    appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        val prefs = applicationContext.getSharedPreferences("mihoyo_prefs", Context.MODE_PRIVATE)
        val uid = prefs.getString("uid", "") ?: ""
        val server = prefs.getString("server", "") ?: ""
        val cookie = prefs.getString("cookie", "") ?: ""

        if (uid.isEmpty() || cookie.isEmpty()) {
            return Result.failure()
        }

        // 默认获取原神体力，可以根据配置扩展
        val response = MihoyoApi.getGenshinDailyNote(uid, server, cookie)
        
        return if (response != null && response.retcode == 0 && response.data != null) {
            val data = response.data
            // 保存到本地供小组件读取
            prefs.edit().apply {
                putInt("current_resin", data.currentResin)
                putInt("max_resin", data.maxResin)
                putString("recovery_time", data.resinRecoveryTime)
                putLong("last_update", System.currentTimeMillis())
                apply()
            }
            
            // 通知小组件更新
            val intent = Intent(applicationContext, DailyNoteWidget::class.java).apply {
                action = "com.Sjshi763.old.phone.see.UPDATE_WIDGET"
            }
            applicationContext.sendBroadcast(intent)
            
            Result.success()
        } else {
            Result.retry()
        }
    }

    companion object {
        fun enqueue(context: Context) {
            val request = PeriodicWorkRequestBuilder<DailyNoteWorker>(15, TimeUnit.MINUTES)
                .build()
            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                "DailyNoteWorker",
                ExistingPeriodicWorkPolicy.KEEP,
                request
            )
        }
    }
}
