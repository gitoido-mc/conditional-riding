/*
 * Copyright (c) 2026. gitoido-mc
 * This Source Code Form is subject to the terms of the GNU General Public License v3.0.
 * If a copy of the GNU General Public License v3.0 was not distributed with this file,
 * you can obtain one at https://github.com/gitoido-mc/conditional-riding/blob/main/LICENSE.
 */

package lol.gito.conditionalRiding.common.requirement

import com.cobblemon.mod.common.api.moves.MoveTemplate
import com.cobblemon.mod.common.api.moves.Moves
import com.cobblemon.mod.common.api.pokemon.requirement.Requirement
import com.cobblemon.mod.common.pokemon.Pokemon

class BenchedMoveRequirement : Requirement {
    val move: MoveTemplate = Moves.getByNameOrDummy("tackle")

    companion object {
        const val ADAPTER_VARIANT = "has_benched_move"
    }

    override fun check(pokemon: Pokemon): Boolean = pokemon.benchedMoves.any { it.moveTemplate.name == move.name }
}
