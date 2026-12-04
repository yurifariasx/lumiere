package com.example.lumiere.data

import android.util.Log
import androidx.room.withTransaction

class SyncManager(
    private val db: AppDatabase,
    private val cloud: CloudMovieRepository
) {

    private val dao = db.movieEntryDao()

    /** App aberto com sessão ativa: a nuvem é a fonte da verdade. */
    suspend fun pullFromCloud() {
        val remote = fetchOrNull() ?: return
        if (remote.isEmpty()) {
            // Nuvem vazia: primeira sincronização, sobe o que existe no aparelho.
            cloud.upsertAll(dao.getAll())
            Log.d(TAG, "Nuvem vazia: lista do aparelho enviada")
            return
        }
        db.withTransaction {
            dao.clear()
            dao.upsertAll(remote)
        }
        Log.d(TAG, "Lista baixada da nuvem: ${remote.size} filmes")
    }

    /** Login feito agora: junta aparelho e nuvem, vence o mais recente. */
    suspend fun mergeOnLogin() {
        val remote = fetchOrNull() ?: return
        val local = dao.getAll()
        val remoteByKey = remote.associateBy { it.key() }
        val localByKey = local.associateBy { it.key() }

        val toRoom = mutableListOf<MovieEntry>()
        val toCloud = mutableListOf<MovieEntry>()

        for (key in remoteByKey.keys + localByKey.keys) {
            val r = remoteByKey[key]
            val l = localByKey[key]
            when {
                l == null && r != null -> toRoom += r
                r == null && l != null -> toCloud += l
                r != null && l != null && r.updatedAt > l.updatedAt -> toRoom += r
                r != null && l != null && l.updatedAt > r.updatedAt -> toCloud += l
            }
        }

        dao.upsertAll(toRoom)
        cloud.upsertAll(toCloud)
        Log.d(TAG, "Merge: ${toRoom.size} para o aparelho, ${toCloud.size} para a nuvem")
    }

    private fun MovieEntry.key() = "$mediaType:$movieId"

    /** Saída da conta: limpa a lista local (os dados continuam na nuvem). */
    suspend fun clearLocal() {
        dao.clear()
        Log.d(TAG, "Lista local limpa")
    }

    /** Descarta o que está no aparelho e usa só a lista da conta. */
    suspend fun replaceLocalWithCloud() {
        val remote = fetchOrNull()
        db.withTransaction {
            dao.clear()
            if (remote != null) dao.upsertAll(remote)
        }
        Log.d(TAG, "Lista local substituída pela da nuvem: ${remote?.size ?: 0} títulos")
    }

    private suspend fun fetchOrNull(): List<MovieEntry>? = try {
        cloud.fetchAll()
    } catch (e: Exception) {
        Log.w(TAG, "Falha ao ler a nuvem", e)
        null
    }

    private companion object {
        const val TAG = "Sync"
    }
}