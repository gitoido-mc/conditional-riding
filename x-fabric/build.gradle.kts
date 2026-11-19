import org.gradle.kotlin.dsl.assign
import org.gradle.kotlin.dsl.invoke
import kotlin.text.set

/*
 * Copyright (c) 2026. gitoido-mc
 * This Source Code Form is subject to the terms of the GNU General Public License v3.0.
 * If a copy of the GNU General Public License v3.0 was not distributed with this file,
 * you can obtain one at https://github.com/gitoido-mc/conditional-riding/blob/main/LICENSE.
 */

plugins {
    alias(libs.plugins.cr.common)
    alias(libs.plugins.shadow)
}

architectury {
    platformSetupLoomIde()
    fabric()
}

loom {
    runs {
        getByName("client") {
            runDirectory.set(file("runClient"))
            programArguments.addAll(
                "--username=Gitoido",
                "--uuid=23131d78-9edb-48a4-902a-e22e572e9f2b",
            )
        }
        getByName("server") {
            runDirectory.set(file("runServer"))
        }
    }
}

repositories {
    maven("https://maven.fabricmc.net/")
}

dependencies {
    modRuntimeOnly(libs.bundles.fabric.dev)
    minecraftServerLibraries(libs.icu4j)

    modImplementation(libs.fabric.loader)
    modImplementation(libs.fabric.api)
    modImplementation(libs.fabric.kotlin)
    modImplementation(libs.cobblemon.fabric) {
        isTransitive = false
    }

    shadowCommon(project(":x-common", configuration = "transformProductionFabric"))
    implementation(project(":x-common", configuration = "namedElements"))
}

tasks {
    shadowJar {
        configurations = listOf(project.configurations.getByName("shadowCommon"))

        duplicatesStrategy = DuplicatesStrategy.INCLUDE

        archiveBaseName.set("${rootProject.name}-${project.property("build.sourceset")}")
        archiveVersion.set("${project.version}")
        archiveClassifier.set("shadow")
    }

    remapJar {
        dependsOn(shadowJar)
        inputFile.set(shadowJar.flatMap { it.archiveFile })
    }

    sourcesJar {
        val commonSourcesJar = project(":x-common").tasks.named<Jar>("sourcesJar")
        dependsOn(commonSourcesJar)
        from(commonSourcesJar.get().archiveFile.map { zipTree(it) })
    }
}
