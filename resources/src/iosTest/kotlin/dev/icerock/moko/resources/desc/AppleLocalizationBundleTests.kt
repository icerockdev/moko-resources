/*
 * Copyright 2024 IceRock MAG Inc. Use of this source code is governed by the Apache 2.0 license.
 */

package dev.icerock.moko.resources.desc

import dev.icerock.moko.resources.StringResource
import dev.icerock.moko.resources.utils.findResourceBundle
import dev.icerock.moko.resources.utils.loadableBundle
import platform.Foundation.NSBundle
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class AppleLocalizationBundleTests {

    @Test
    fun findsResourcesInTestExecutableBundle() {
        val identifier = "dev.icerock.moko.resources.tests.MR"

        assertEquals(identifier, NSBundle.loadableBundle(identifier).bundleIdentifier)
    }

    @Test
    fun directResourcesDoNotTraverseNestedDirectories() {
        val identifier = "dev.icerock.moko.resources.tests.MR"

        val bundle = findResourceBundle(identifier, NSBundle.mainBundle) { _, _ ->
            error("Direct resources must not require a recursive search")
        }

        assertEquals(identifier, bundle.bundleIdentifier)
    }

    @Test
    fun findsNestedResourceBundle() {
        val identifier = "dev.icerock.moko.resources.tests.nested"

        assertEquals(identifier, NSBundle.loadableBundle(identifier).bundleIdentifier)
    }

    @Test
    fun findsResourceBundleInsideAnotherBundle() {
        val identifier = "dev.icerock.moko.resources.tests.embedded"

        assertEquals(identifier, NSBundle.loadableBundle(identifier).bundleIdentifier)
    }

    @Test
    fun resolvesMatchingIdentifierInsideSelectedRoot() {
        val identifier = "dev.icerock.moko.resources.tests.MR"
        val codeBundle = NSBundle.loadableBundle("dev.icerock.moko.resources.tests.nested")
        val appResourceBundle = findResourceBundle(identifier, NSBundle.mainBundle)
        val codeResourceBundle = findResourceBundle(identifier, codeBundle)

        assertEquals("tests.bundle", appResourceBundle.bundlePath.substringAfterLast('/'))
        assertEquals("duplicate.bundle", codeResourceBundle.bundlePath.substringAfterLast('/'))
    }

    @Test
    fun reportsMissingResourceBundle() {
        val identifier = "dev.icerock.moko.resources.tests.missing"

        val exception = assertFailsWith<IllegalArgumentException> {
            NSBundle.loadableBundle(identifier)
        }
        assertEquals("bundle with identifier $identifier not found", exception.message)
    }

    @Test
    fun localizedStringWithLocalizationCaseTest() {
        val resource = StringResource(
            resourceId = "noResultsFound",
            bundle = NSBundle.bundleWithPath(NSBundle.mainBundle.bundlePath + "/tests.bundle")!!
        )
        StringDesc.localeType = StringDesc.LocaleType.Custom("es-US")
        val stringDesc = ResourceStringDesc(
            resource
        )
        assertEquals(
            expected = "No se han encontrado resultados",
            actual = stringDesc.localized()
        )
        StringDesc.localeType = StringDesc.LocaleType.System
    }

    @Test
    fun localizedStringMissingLocalizationCaseTest() {
        val resource = StringResource(
            resourceId = "noInternetConnection",
            bundle = NSBundle.bundleWithPath(NSBundle.mainBundle.bundlePath + "/tests.bundle")!!
        )
        StringDesc.localeType = StringDesc.LocaleType.Custom("es-US")
        val stringDesc = ResourceStringDesc(
            resource
        )
        assertEquals(
            expected = "No internet connection",
            actual = stringDesc.localized()
        )
        StringDesc.localeType = StringDesc.LocaleType.System
    }

    @Test
    fun localizedStringSameAsKeyInLocalizedBundleTest() {
        val resource = StringResource(
            resourceId = "middag",
            bundle = NSBundle.bundleWithPath(NSBundle.mainBundle.bundlePath + "/tests.bundle")!!
        )
        StringDesc.localeType = StringDesc.LocaleType.Custom("nl")
        val stringDesc = ResourceStringDesc(resource)
        assertEquals(
            expected = "middag",
            actual = stringDesc.localized()
        )
        StringDesc.localeType = StringDesc.LocaleType.System
    }
}
