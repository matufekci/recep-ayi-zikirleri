package com.recepayizikirleri.app

import android.app.Application
import coil.ImageLoader
import coil.ImageLoaderFactory
import coil.disk.DiskCache

/**
 * The mosque photograph is decorative only. Coil's disk cache keeps it available
 * after the first successful download; all zikr, calendar and history features
 * remain local and usable without a network connection.
 */
class RecepApplication : Application(), ImageLoaderFactory {
    override fun newImageLoader(): ImageLoader =
        ImageLoader.Builder(this)
            .diskCache {
                DiskCache.Builder()
                    .directory(cacheDir.resolve("mosque-image-cache"))
                    .maxSizeBytes(24L * 1024L * 1024L)
                    .build()
            }
            .build()
}
