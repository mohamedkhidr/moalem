package com.moalim.app.data.preferences

import platform.Foundation.NSUserDefaults

class IosLanguagePreferences : LanguagePreferences {
    private val defaults: NSUserDefaults = NSUserDefaults.standardUserDefaults

    override fun getLanguage(): AppLanguage =
        AppLanguage.fromStorageValue(defaults.stringForKey(AppLanguage.KEY_MOALLEM_LANGUAGE))

    override fun setLanguage(language: AppLanguage) {
        defaults.setObject(language.storageValue, forKey = AppLanguage.KEY_MOALLEM_LANGUAGE)
        defaults.setObject(listOf(language.isoCode), forKey = "AppleLanguages")
    }
}
