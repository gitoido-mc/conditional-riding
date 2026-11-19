/*
 * Copyright (c) 2026. gitoido-mc
 * This Source Code Form is subject to the terms of the GNU General Public License v3.0.
 * If a copy of the GNU General Public License v3.0 was not distributed with this file,
 * you can obtain one at https://github.com/gitoido-mc/conditional-riding/blob/main/LICENSE.
 */

package lol.gito.conditionalriding.common.config

import lol.gito.conditionalriding.common.ConditionalRiding
import lol.gito.conditionalriding.common.ConditionalRiding.LOGGER
import lol.gito.conditionalriding.common.ConditionalRiding.info
import lol.gito.conditionalriding.common.serialization.RidingRequirementAdapter
import java.io.FileReader
import java.io.PrintWriter
import java.nio.file.Path
import kotlin.io.path.createFile
import kotlin.io.path.exists

/**
 * Config builder class yoinked and adapted from Tim Core
 * Thank you, Tim!
 * @see (https://github.com/timinc-cobble/cobblemon-tim-core)
 *
 */
class ConfigBuilder private constructor(
    private val path: Path,
) {
    companion object {
        fun load(path: Path): ConditionalRidingConfig = ConfigBuilder(path).load()
    }

    private fun load(): ConditionalRidingConfig {
        var config = ConditionalRidingConfig()

        if (path.exists()) {
            val fileReader = FileReader(path.toFile())
            try {
                config = RidingRequirementAdapter.gson.fromJson(fileReader, ConditionalRidingConfig::class.java)
                if (config.global != null) {
                    info("global ruleset loaded")
                } else {
                    info("global ruleset absent")
                }
                info("found ${config.custom.count()} custom cobblemon riding rulesets")
            } catch (e: Exception) {
                LOGGER.error("error reading config file: %s, loading default".format(e.cause?.message))
                return try {
                    ConditionalRiding.config
                } catch (_: UninitializedPropertyAccessException) {
                    config
                }
            } finally {
                fileReader.close()
            }
        }

        try {
            if (!path.exists()) {
                path.createFile()
                val pw = PrintWriter(path.toFile())
                RidingRequirementAdapter.gson.toJson(ConditionalRidingConfig(), pw)
                pw.close()
            }
        } catch (e: Exception) {
            LOGGER.error("Error writing config file: caught %s".format(e.message))
        }

        return config
    }
}
