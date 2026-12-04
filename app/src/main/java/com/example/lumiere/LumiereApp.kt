package com.example.lumiere

import android.app.Application
import com.example.lumiere.data.AppDatabase
import com.example.lumiere.data.CloudMovieRepository
import com.example.lumiere.data.SyncManager
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class LumiereApp : Application() {

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var initialized = false
    private var lastUid: String? = null

    override fun onCreate() {
        super.onCreate()
        val sync = SyncManager(AppDatabase.get(this), CloudMovieRepository())

        FirebaseAuth.getInstance().addAuthStateListener { auth ->
            val uid = auth.currentUser?.uid
            val previous = lastUid
            val first = !initialized
            initialized = true
            lastUid = uid

            when {
                uid != null && previous != uid -> appScope.launch {
                    if (first) {
                        sync.pullFromCloud()
                    } else {
                        sync.replaceLocalWithCloud()
                    }
                }
                uid == null && previous != null -> appScope.launch {
                    sync.clearLocal()
                }
            }
        }
    }
}