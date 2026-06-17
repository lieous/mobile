package com.example.firstapp.data.remote

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

class SyncWorker(
    context: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(context, workerParams), KoinComponent {

    
    private val syncManager: SyncManager by inject()

    override suspend fun doWork(): Result {
        return try {
            
            val isSuccess = syncManager.performSync()

            if (isSuccess) {
                
                Result.success()
            } else {
                
                Result.retry()
            }
        } catch (e: Exception) {
            e.printStackTrace()
            
            Result.retry()
        }
    }
}