/*
 * Copyright 2020 IceRock MAG Inc. Use of this source code is governed by the Apache 2.0 license.
 */

package dev.icerock.moko.resources.utils

import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.alloc
import kotlinx.cinterop.memScoped
import kotlinx.cinterop.ptr
import kotlinx.cinterop.staticCFunction
import kotlinx.cinterop.toKString
import platform.Foundation.NSBundle
import platform.Foundation.NSDirectoryEnumerator
import platform.Foundation.NSFileManager
import platform.Foundation.NSLog
import platform.posix.Dl_info
import platform.posix.dladdr

fun NSBundle.Companion.loadableBundle(identifier: String): NSBundle {
    return findResourceBundle(identifier, resourceSearchRoot)
}

internal fun findResourceBundle(
    identifier: String,
    rootBundle: NSBundle,
    findNestedBundle: (NSBundle, String) -> NSBundle? = ::findNestedResourceBundle,
): NSBundle {
    return findDirectResourceBundle(rootBundle, identifier)
        ?: findNestedBundle(rootBundle, identifier)
        ?: throw IllegalArgumentException("bundle with identifier $identifier not found")
}

@OptIn(ExperimentalForeignApi::class)
private fun findDirectResourceBundle(rootBundle: NSBundle, identifier: String): NSBundle? {
    val directory = rootBundle.resourcePath ?: rootBundle.bundlePath
    val entries = NSFileManager.defaultManager.contentsOfDirectoryAtPath(directory, null).orEmpty()
    for (entry in entries) {
        val name = entry as? String ?: continue
        if (!name.endsWith(".bundle")) continue
        resourceBundleAtPath("$directory/$name", identifier)?.let { return it }
    }
    return null
}

// Compatibility fallback for bundles nested below the normal resource directory.
private fun findNestedResourceBundle(rootBundle: NSBundle, identifier: String): NSBundle? {
    val bundlePath = rootBundle.bundlePath
    val enumerator: NSDirectoryEnumerator = requireNotNull(
        NSFileManager.defaultManager.enumeratorAtPath(bundlePath)
    ) { "can't get enumerator" }

    while (true) {
        val relativePath: String = enumerator.nextObject() as? String ?: break
        if (relativePath.endsWith(".bundle")) {
            resourceBundleAtPath("$bundlePath/$relativePath", identifier)?.let { return it }
        }
    }
    return null
}

private fun resourceBundleAtPath(path: String, identifier: String): NSBundle? {
    val bundle = NSBundle.bundleWithPath(path) ?: return null
    val loadedIdentifier = bundle.bundleIdentifier
    if (isBundleSearchLogEnabled) {
        // NSLog makes these diagnostics visible in Console when debugging SwiftUI previews.
        NSLog("moko-resources auto-load bundle with identifier $loadedIdentifier at path $path")
    }
    return bundle.takeIf { loadedIdentifier == identifier }
}

private val resourceSearchRoot: NSBundle by lazy {
    resourceImagePath()?.let(::findCodeBundle) ?: NSBundle.mainBundle
}

// Find the image containing our code, not the app that loaded it. SwiftUI previews can
// load the framework from DerivedData, outside NSBundle.mainBundle (issue #747).
@OptIn(ExperimentalForeignApi::class)
private fun resourceImagePath(): String? = memScoped {
    val info = alloc<Dl_info>()
    val anchor = staticCFunction<Unit> { }
    if (dladdr(anchor, info.ptr) == 0) null else info.dli_fname?.toKString()
}

private fun findCodeBundle(imagePath: String): NSBundle? {
    var directory = imagePath.substringBeforeLast('/', missingDelimiterValue = "")
    while (directory.isNotEmpty()) {
        when (directory.substringAfterLast('.', missingDelimiterValue = "")) {
            "framework", "xctest", "bundle", "appex", "app" -> {
                NSBundle.bundleWithPath(directory)?.let { return it }
            }
        }
        directory = directory.substringBeforeLast('/', missingDelimiterValue = "")
    }
    return null
}

var isBundleSearchLogEnabled = false
