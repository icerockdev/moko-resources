/*
 * Copyright 2026 IceRock MAG Inc. Use of this source code is governed by the Apache 2.0 license.
 */

package testutils

import dev.icerock.moko.resources.getImageByFileName
import template.composemultiplatform.shared.SharedRes
import template.composemultiplatform.shared.SharedRescommonTest
import template.composemultiplatform.shared.common_test_image
import template.composemultiplatform.shared.cross_compile
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class ImageByFileNameTest {

    @Test
    fun findImageByFileName() {
        assertEquals(
            expected = SharedRes.images.cross_compile,
            actual = SharedRes.images.getImageByFileName("cross_compile")
        )
        assertEquals(
            expected = SharedRescommonTest.images.common_test_image,
            actual = SharedRescommonTest.images.getImageByFileName("common_test_image")
        )
    }

    @Test
    fun returnNullForUnknownFileName() {
        assertNull(SharedRes.images.getImageByFileName("unknown"))
        assertNull(SharedRes.images.getImageByFileName(""))
    }
}
