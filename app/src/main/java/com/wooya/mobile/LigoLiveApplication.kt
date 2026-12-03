package com.wooya.mobile

import android.app.Application
import com.wooya.mobile.data.LigoRepository

class LigoLiveApplication : Application() {
    lateinit var repository: LigoRepository
        private set

    override fun onCreate() {
        super.onCreate()
        repository = LigoRepository.create(this)
    }
}
