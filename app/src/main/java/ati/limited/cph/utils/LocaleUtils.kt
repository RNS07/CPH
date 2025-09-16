package ati.limited.cph.utils

import android.content.Context
import android.content.res.Configuration
import android.content.res.Resources
import java.util.*
import android.os.Build
import android.annotation.TargetApi
import android.text.TextUtils

class LocaleUtils {

    companion object{

        @JvmStatic
        fun updateBaseContextLocale(context: Context): Context? {
            var language: String? = PrefUtils.init(context).getStringData(PrefUtils.PREF_LANGUAGE) // Helper method to get saved language from SharedPreferences
            if (TextUtils.isEmpty(language)) language = PrefUtils.EN
            val locale = Locale(language!!)
            Locale.setDefault(locale)
            return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                updateResourcesLocale(context, locale)
            } else updateResourcesLocaleLegacy(context, locale)
        }

        @TargetApi(Build.VERSION_CODES.N)
        private fun updateResourcesLocale(context: Context, locale: Locale): Context? {
            val configuration = context.resources.configuration
            configuration.setLocale(locale)
            return context.createConfigurationContext(configuration)
        }

        private fun updateResourcesLocaleLegacy(context: Context, locale: Locale): Context {
            val resources: Resources = context.resources
            val configuration: Configuration = resources.configuration
            configuration.locale = locale
            resources.updateConfiguration(configuration, resources.displayMetrics)
            return context
        }
    }

}