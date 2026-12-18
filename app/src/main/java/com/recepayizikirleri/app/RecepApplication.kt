package com.recepayizikirleri.app

import android.app.Application

/**
 * Uygulamanın görsel ve işlevsel kaynakları yerel paket içindedir.
 * Uygulama başlangıcında ağ tabanlı görsel yükleyici kullanılmaz.
 */
class RecepApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        ozelEdition = resources.getBoolean(R.bool.ozel_edition)
    }

    companion object {
        /** Özel sürümde yalnız Gül Kurusu teması yaşar; tema seçimi yoktur. */
        @JvmField var ozelEdition = false
    }
}
