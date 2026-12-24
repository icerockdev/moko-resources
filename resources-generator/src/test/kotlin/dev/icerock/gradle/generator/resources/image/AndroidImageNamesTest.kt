/*
 * Copyright 2026 IceRock MAG Inc. Use of this source code is governed by the Apache 2.0 license.
 */

package dev.icerock.gradle.generator.resources.image

import com.squareup.kotlinpoet.KModifier
import dev.icerock.gradle.generator.Constants
import dev.icerock.gradle.generator.FlatPropertiesGenerationStrategy
import dev.icerock.gradle.generator.ResourceTypeGenerator
import dev.icerock.gradle.metadata.container.ResourceType
import dev.icerock.gradle.metadata.resource.ImageMetadata
import org.junit.Test
import org.slf4j.LoggerFactory
import java.io.File
import kotlin.test.assertEquals
import kotlin.test.assertNotNull

class AndroidImageNamesTest {

    @Test
    fun imageNamesHaveTheSameOrderAsValues() {
        val generator = ResourceTypeGenerator(
            propertiesGenerationStrategy = FlatPropertiesGenerationStrategy<ImageMetadata>(),
            resourceClass = Constants.imageResourceName,
            resourceType = ResourceType.IMAGES,
            metadataClass = ImageMetadata::class,
            visibilityModifier = KModifier.PUBLIC,
            generator = ImageResourceGenerator(),
            platformResourceGenerator = AndroidImageResourceGenerator(
                androidRClassPackage = "com.example",
                resourcesGenerationDir = File("unused"),
                logger = LoggerFactory.getLogger(AndroidImageNamesTest::class.java)
            ),
            filter = {},
            resourcesPackageName = "com.example.resources",
            batchSize = 2
        )

        val result = assertNotNull(
            generator.generateObject(
                parentObjectName = "MR",
                resources = listOf("star", "Circle", "arrow", "box", "dot").map { key ->
                    ImageMetadata(
                        key = key,
                        values = listOf(
                            ImageMetadata.ImageItem(
                                quality = null,
                                appearance = ImageMetadata.Appearance.getFromFile(File("$key.svg")),
                                filePath = File("$key.svg")
                            )
                        )
                    )
                },
                sourceSetName = "commonMain"
            )
        )

        val imageNames: List<String> = Regex("\"(\\w+)\"")
            .findAll(result.typeSpec.toString())
            .map { it.groupValues[1] }
            .toList()
        val values: List<String> = result.fileSpecs.flatMap { fileSpec ->
            Regex("listOf\\(([^)]*)\\)")
                .findAll(fileSpec.toString())
                .flatMap { it.groupValues[1].split(",") }
                .map { it.trim() }
                .filter { it.isNotEmpty() }
        }

        assertEquals(listOf("Circle", "arrow", "box", "dot", "star"), imageNames)
        assertEquals(values, imageNames)
    }
}
