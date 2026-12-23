package com.lovelycatv.aster.ui

internal actual fun syncNativeTabTitles(titles: List<String>) {
    IosTabTitles.update(titles)
}
