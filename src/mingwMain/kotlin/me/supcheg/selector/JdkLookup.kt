package me.supcheg.selector

typealias JdkLookup = (key: String) -> Jdk?

fun viaLocator(locator: JdkLocator): JdkLookup = { key ->
    locator().firstOrNull { it.key.equals(key, ignoreCase = true) }
}
