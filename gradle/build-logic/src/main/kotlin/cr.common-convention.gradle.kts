import dev.architectury.plugin.TransformingTask

/*
 * Copyright (c) 2026. gitoido-mc
 * This Source Code Form is subject to the terms of the GNU General Public License v3.0.
 * If a copy of the GNU General Public License v3.0 was not distributed with this file,
 * you can obtain one at https://github.com/gitoido-mc/conditional-riding/blob/main/LICENSE.
 */

plugins {
    id("java")
    id("java-library")
    alias(libs.plugins.cr.base)
    alias(libs.plugins.cr.publication)
    alias(libs.plugins.architectury.dev)
    alias(libs.plugins.architectury.plugin)
    alias(libs.plugins.ix.manifests)
}

architectury {
    compileOnly()
}

val isCommon: Property<Boolean> = rootProject.objects.property(Boolean::class)
isCommon.set(project.path == ":x-common")

val isFabric: Property<Boolean> = rootProject.objects.property(Boolean::class)
isFabric.set(project.path == ":x-fabric")

val isNeoForge: Property<Boolean> = rootProject.objects.property(Boolean::class)
isNeoForge.set(project.path == ":x-neoforge")

loom {
    silentMojangMappingsLicense()

    if (!isCommon.get()) {
        mods {
            val main = maybeCreate("main")
            main.sourceSet(project.sourceSets.main.get())
            main.sourceSet(project(":x-common").sourceSets.main.get())
        }
    }
}

val shadowCommon: Configuration = configurations.create("shadowCommon") {
    isCanBeResolved = true
    isCanBeConsumed = false
}

dependencies {
    minecraft(libs.minecraft)
    mappings(loom.officialMojangMappings())
}

manifests {
    val common = manifest {
        modId = project.property("mod_id") as String
        version = rootProject.version as String
        displayName = rootProject.property("mod_name") as String
        description = rootProject.property("mod_description") as String
        authors = listOf(rootProject.property("mod_author") as String)
        sourcesUrl = rootProject.property("mod_source") as String
        issueTrackerUrl = rootProject.property("mod_issues") as String
        licenses = listOf(rootProject.property("license") as String)
        iconPath = "icon.png"

        dependency {
            modId = "minecraft"
            versionRange("[${libs.versions.minecraft.get()}]")
            required()
        }
        dependency {
            modId = "cobblemon"
            versionRange("[${libs.versions.cobblemon.get().split('+').first()},1.9.0)")
            required()
        }
    }

    if (isFabric.get()) {
        fabricModJson(project.sourceSets.main.get()) {
            from(common)
            entrypoint("main", "lol.gito.conditionalriding.fabric.ConditionalRidingFabric", "kotlin")
        }
    }

    if (isNeoForge.get()) {
        neoForgeModsToml(project.sourceSets.main.get()) {
            from(common)
            modLoader = "kotlinforforge"
            loaderVersion = "[${libs.versions.neoforge.kotlin.get()},)"
        }
    }
}

tasks {
    if (isCommon.get()) {
        withType(TransformingTask::class).configureEach {
            archiveBaseName.set("${rootProject.name}-${project.property("build.sourceset")}")
            archiveVersion.set("${project.version}")
        }
    }

    remapJar {
        archiveBaseName.set("${rootProject.name}-${project.property("build.sourceset")}")
        archiveVersion.set("${project.version}")
    }

    remapSourcesJar {
        archiveBaseName.set("${rootProject.name}-${project.property("build.sourceset")}")
        archiveVersion.set("${project.version}")
        archiveClassifier.set("sources")
    }
}
