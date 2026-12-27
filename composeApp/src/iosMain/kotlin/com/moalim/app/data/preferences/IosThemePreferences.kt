package com.moalim.app.data.preferences

import platform.Foundation.NSUserDefaults

class IosThemePreferences : ThemePreferences {
    private val defaults: NSUserDefaults = NSUserDefaults.standardUserDefaults

    override fun getThemeMode(): AppThemeMode =
        AppThemeMode.fromStorageValue(defaults.stringForKey(AppThemeMode.KEY_MOALLEM_THEME))

    override fun setThemeMode(mode: AppThemeMode) {
        defaults.setObject(mode.storageValue, forKey = AppThemeMode.KEY_MOALLEM_THEME)
    }
}
