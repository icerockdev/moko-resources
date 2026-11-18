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
import platform.Foundation.NSURL
import platform.Foundation.pathExtension
import platform.posix.Dl_info
import platform.posix.dladdr

fun NSBundle.Companion.loadableBundle(identifier: String): NSBundle {
    val bundlePath: String = resourceSearchRoot.bundlePath

    val enumerator: NSDirectoryEnumerator = requireNotNull(
        NSFileManager.defaultManager.enumeratorAtPath(bundlePath)
    ) { "can't get enumerator" }

    while (true) {
        val relativePath: String = enumerator.nextObject() as? String ?: break
        val url = NSURL(fileURLWithPath = relativePath)
        if (url.pathExtension == "bundle") {
            val fullPath = "$bundlePath/$relativePath"
            val foundedBundle: NSBundle? = NSBundle.bundleWithPath(fullPath)
            val loadedIdentifier: String? = foundedBundle?.bundleIdentifier

            if (isBundleSearchLogEnabled) {
                // NSLog to see this logs in Console app when debug SwiftUI previews or release apps
                NSLog("moko-resources auto-load bundle with identifier $loadedIdentifier at path $fullPath")
            }

            if (foundedBundle?.bundleIdentifier == identifier) return foundedBundle
        }
    }

    throw IllegalArgumentException("bundle with identifier $identifier not found")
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
