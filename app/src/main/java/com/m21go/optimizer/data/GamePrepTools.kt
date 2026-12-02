package com.m21go.optimizer.data

import android.content.Context

/**
 * Removes only M21 GO's own temporary cache files. Android does not let a normal
 * third-party app safely force-stop arbitrary other apps or reclaim their RAM.
 */
object GamePrepTools {
    fun clearOwnCache(context: Context): Long {
        var deletedBytes = 0L
        val cacheDirs = listOfNotNull(context.cacheDir, context.externalCacheDir)
        cacheDirs.forEach { directory ->
            val children = directory.listFiles() ?: emptyArray()
            children.forEach { child ->
                val bytes = runCatching {
                    if (child.isFile) child.length()
                    else child.walkTopDown().filter { it.isFile }.sumOf { it.length() }
                }.getOrDefault(0L)
                val deleted = runCatching { child.deleteRecursively() }.getOrDefault(false)
                if (deleted) deletedBytes += bytes
            }
        }
        return deletedBytes
    }
}
