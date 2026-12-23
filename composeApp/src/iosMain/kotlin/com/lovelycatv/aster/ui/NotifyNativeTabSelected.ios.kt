package com.lovelycatv.aster.ui

internal actual fun notifyNativeTabSelected(index: Int) {
    IosTabSelection.update(index)
}
