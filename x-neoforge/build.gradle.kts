import org.gradle.kotlin.dsl.assign
import org.gradle.kotlin.dsl.invoke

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
    neoForge()
}

loom {
    runs {
        getByName("server") {
            runDirectory.set(file("runServer"))
        }
        getByName("client") {
            runDirectory.set(file("runClient"))
            programArguments.addAll(
                "--username=Gitoido",
                "--uuid=23131d78-9edb-48a4-902a-e22e572e9f2b",
            )
        }
    }
}

repositories {
    maven("https://hub.spigotmc.org/nexus/content/groups/public/")
    maven("https://thedarkcolour.github.io/KotlinForForge/")
    maven("https://maven.neoforged.net/releases")
}

dependencies {
    neoForge(libs.neoforge.loader)
    implementation(libs.neoforge.kotlin) {
        exclude("net.neoforged.fancymodloader", "loader")
    }

    modImplementation(libs.cobblemon.neoforge) {
        isTransitive = false
    }

    shadowCommon(project(":x-common", configuration = "transformProductionNeoForge"))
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
