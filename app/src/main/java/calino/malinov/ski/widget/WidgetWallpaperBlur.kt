package calino.malinov.ski.widget

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager

internal fun isOneUiHome(context: Context): Boolean {
    val home = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME)
    return context.packageManager.resolveActivity(home, PackageManager.MATCH_DEFAULT_ONLY)
        ?.activityInfo?.packageName == "com.sec.android.app.launcher"
}

internal fun shouldUseWidgetWallpaperBlur(
    content: WidgetContent,
    enabled: Boolean,
    opacity: Int,
    isOneUiHome: () -> Boolean,
): Boolean = content == WidgetContent.Agenda && enabled && opacity in 1..99 && isOneUiHome()
