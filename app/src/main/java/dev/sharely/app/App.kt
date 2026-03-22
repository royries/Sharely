package dev.sharely.app

import android.app.Application
import dev.sharely.app.utilities.ImageLoader

class App : Application() {

    override fun onCreate() {
        super.onCreate()
        ImageLoader.init(this)
    }
}
