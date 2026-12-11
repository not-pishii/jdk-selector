package me.supcheg.selector.win32

import kotlinx.io.files.Path

internal fun Path.toWindowsString(): String = toString().replace('/', '\\')
