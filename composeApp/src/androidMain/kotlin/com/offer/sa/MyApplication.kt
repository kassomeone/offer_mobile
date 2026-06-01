package com.offer.sa

import android.app.Activity
import android.app.Application
import android.os.Bundle
import notification.AppInitializer

class MyApplication : Application() {
    var myCurrentActivity: Activity? = null

    override fun onCreate() {
        super.onCreate()

        AppInitializer.onApplicationStart()

        registerActivityLifecycleCallbacks(object : ActivityLifecycleCallbacks {
            override fun onActivityCreated(activity: Activity, savedInstanceState: Bundle?) {}

            override fun onActivityStarted(activity: Activity) {}

            override fun onActivityResumed(activity: Activity) {
                myCurrentActivity = activity
            }

            override fun onActivityPaused(activity: Activity) {
                if (myCurrentActivity == activity) {
                    myCurrentActivity = null
                }
            }

            override fun onActivityStopped(activity: Activity) {}

            override fun onActivitySaveInstanceState(activity: Activity, outState: Bundle) {}

            override fun onActivityDestroyed(activity: Activity) {
                if (myCurrentActivity == activity) {
                    myCurrentActivity = null
                }
            }
        })
    }



    fun getCurrentActivity(): Activity? = myCurrentActivity

    fun finishHyperPayActivity() {
        myCurrentActivity?.let {
            if (it::class.simpleName != MainActivity::class.simpleName)
                myCurrentActivity?.finish()
        }
    }
}