package ro.sensoriulian.expirari.util

import android.content.Context
import android.content.res.Configuration
import android.os.Build
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import ro.sensoriulian.expirari.data.Prefs
import java.util.Locale

object LocaleHelper {
    /** Schimbă limba aplicației (system / ro / en). Activitatea se recreează automat. */
    fun apply(context: Context, lang: String) {
        Prefs.setLanguage(context, lang)
        val locales = if (lang == "system") {
            LocaleListCompat.getEmptyLocaleList()
        } else {
            LocaleListCompat.forLanguageTags(lang)
        }
        AppCompatDelegate.setApplicationLocales(locales)
    }

    /**
     * Context cu limba aleasă, pentru notificări (receivere fără activitate).
     * Pe Android 13+ sistemul aplică singur limba per aplicație.
     */
    fun localized(context: Context): Context {
        if (Build.VERSION.SDK_INT >= 33) return context
        val lang = Prefs.language(context)
        if (lang == "system") return context
        val config = Configuration(context.resources.configuration)
        config.setLocale(Locale.forLanguageTag(lang))
        return context.createConfigurationContext(config)
    }
}
