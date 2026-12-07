/*
 * Copyright (c) 2026. gitoido-mc
 * This Source Code Form is subject to the terms of the GNU General Public License v3.0.
 * If a copy of the GNU General Public License v3.0 was not distributed with this file,
 * you can obtain one at https://github.com/gitoido-mc/conditional-riding/blob/main/LICENSE.
 */

package lol.gito.conditionalRiding.common.serialization

import com.cobblemon.mod.common.api.interaction.InteractionEffect
import com.cobblemon.mod.common.api.molang.ExpressionLike
import com.cobblemon.mod.common.api.pokemon.PokemonProperties
import com.cobblemon.mod.common.api.pokemon.adapters.RequirementAdapter
import com.cobblemon.mod.common.api.pokemon.requirement.Requirement
import com.cobblemon.mod.common.pokemon.requirements.AdvancementRequirement
import com.cobblemon.mod.common.pokemon.requirements.AreaRequirement
import com.cobblemon.mod.common.pokemon.requirements.BiomeRequirement
import com.cobblemon.mod.common.pokemon.requirements.BlocksTraveledRequirement
import com.cobblemon.mod.common.pokemon.requirements.FriendshipRequirement
import com.cobblemon.mod.common.pokemon.requirements.HeldItemRequirement
import com.cobblemon.mod.common.pokemon.requirements.LevelRequirement
import com.cobblemon.mod.common.pokemon.requirements.MoonPhaseRequirement
import com.cobblemon.mod.common.pokemon.requirements.MoveSetRequirement
import com.cobblemon.mod.common.pokemon.requirements.MoveTypeRequirement
import com.cobblemon.mod.common.pokemon.requirements.OwnerHoldsItemRequirement
import com.cobblemon.mod.common.pokemon.requirements.PartyMemberRequirement
import com.cobblemon.mod.common.pokemon.requirements.PropertyRangeRequirement
import com.cobblemon.mod.common.pokemon.requirements.StructureRequirement
import com.cobblemon.mod.common.pokemon.requirements.TimeRangeRequirement
import com.cobblemon.mod.common.pokemon.requirements.UseMoveRequirement
import com.cobblemon.mod.common.pokemon.requirements.WeatherRequirement
import com.cobblemon.mod.common.pokemon.requirements.WorldRequirement
import com.cobblemon.mod.common.util.adapters.ExpressionLikeAdapter
import com.cobblemon.mod.common.util.adapters.IdentifierAdapter
import com.cobblemon.mod.common.util.adapters.IntRangeAdapter
import com.cobblemon.mod.common.util.adapters.InteractionEffectAdapter
import com.cobblemon.mod.common.util.adapters.pokemonPropertiesShortAdapter
import com.google.common.collect.HashBiMap
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.google.gson.JsonDeserializationContext
import com.google.gson.JsonElement
import com.google.gson.JsonSerializationContext
import lol.gito.conditionalRiding.common.ConditionalRiding
import lol.gito.conditionalRiding.common.requirement.AllRequirement
import lol.gito.conditionalRiding.common.requirement.AnyRequirement
import lol.gito.conditionalRiding.common.requirement.BenchedMoveRequirement
import lol.gito.conditionalRiding.common.requirement.BenchedMoveTypeRequirement
import lol.gito.conditionalRiding.common.requirement.CosmeticItemRequirement
import lol.gito.conditionalRiding.common.requirement.MarkObtainedRequirement
import lol.gito.conditionalRiding.common.requirement.MinimalHpPercentRequirement
import lol.gito.conditionalRiding.common.requirement.NegateRequirement
import lol.gito.conditionalRiding.common.requirement.PermissionNodeRequirement
import lol.gito.conditionalRiding.common.requirement.PlayerGameModeRequirement
import lol.gito.conditionalRiding.common.requirement.PlayerHoldsItemRequirement
import lol.gito.conditionalRiding.common.requirement.RidingStyleRequirement
import net.minecraft.advancements.critereon.ItemPredicate
import net.minecraft.resources.ResourceLocation
import net.minecraft.util.LowerCaseEnumTypeAdapterFactory
import java.lang.reflect.Type
import kotlin.reflect.KClass

object RidingRequirementAdapter : RequirementAdapter {
    const val VERSION_1_1 = 1.1
    const val VERSION_1_2 = 1.2
    const val VERSION_1_5 = 1.5
    const val VERSION_2_0 = 2.0

    private const val VARIANT = "variant"

    private val types = HashBiMap.create<String, KClass<Requirement>>()

    init {
        this.registerType(AreaRequirement.ADAPTER_VARIANT, AreaRequirement::class)
        this.registerType(BiomeRequirement.ADAPTER_VARIANT, BiomeRequirement::class)
        this.registerType(FriendshipRequirement.ADAPTER_VARIANT, FriendshipRequirement::class)
        this.registerType(HeldItemRequirement.ADAPTER_VARIANT, HeldItemRequirement::class)
        this.registerType(WorldRequirement.ADAPTER_VARIANT, WorldRequirement::class)
        this.registerType(MoveSetRequirement.ADAPTER_VARIANT, MoveSetRequirement::class)
        this.registerType(BenchedMoveRequirement.ADAPTER_VARIANT, BenchedMoveRequirement::class)
        this.registerType(MoveTypeRequirement.ADAPTER_VARIANT, MoveTypeRequirement::class)
        this.registerType(BenchedMoveTypeRequirement.ADAPTER_VARIANT, BenchedMoveTypeRequirement::class)
        this.registerType(PartyMemberRequirement.ADAPTER_VARIANT, PartyMemberRequirement::class)
        this.registerType(TimeRangeRequirement.ADAPTER_VARIANT, TimeRangeRequirement::class)
        this.registerType(LevelRequirement.ADAPTER_VARIANT, LevelRequirement::class)
        this.registerType(WeatherRequirement.ADAPTER_VARIANT, WeatherRequirement::class)
        this.registerType(UseMoveRequirement.ADAPTER_VARIANT, UseMoveRequirement::class)
        this.registerType(MoonPhaseRequirement.ADAPTER_VARIANT, MoonPhaseRequirement::class)
        this.registerType(BlocksTraveledRequirement.ADAPTER_VARIANT, BlocksTraveledRequirement::class)
        this.registerType(StructureRequirement.ADAPTER_VARIANT, StructureRequirement::class)
        this.registerType(PropertyRangeRequirement.ADAPTER_VARIANT, PropertyRangeRequirement::class)
        this.registerType(AdvancementRequirement.ADAPTER_VARIANT, AdvancementRequirement::class)
        this.registerType(OwnerHoldsItemRequirement.ADAPTER_VARIANT, OwnerHoldsItemRequirement::class)
        this.registerType(PermissionNodeRequirement.ADAPTER_VARIANT, PermissionNodeRequirement::class)
        this.registerType(CosmeticItemRequirement.ADAPTER_VARIANT, CosmeticItemRequirement::class)
        this.registerType(MinimalHpPercentRequirement.ADAPTER_VARIANT, MinimalHpPercentRequirement::class)
        this.registerType(RidingStyleRequirement.ADAPTER_VARIANT, RidingStyleRequirement::class)
        this.registerType(MarkObtainedRequirement.ADAPTER_VARIANT, MarkObtainedRequirement::class)
        this.registerType(AnyRequirement.ADAPTER_VARIANT, AnyRequirement::class)
        this.registerType(AllRequirement.ADAPTER_VARIANT, AllRequirement::class)
        this.registerType(NegateRequirement.ADAPTER_VARIANT, NegateRequirement::class)
        this.registerType(PlayerHoldsItemRequirement.ADAPTER_VARIANT, PlayerHoldsItemRequirement::class)
        this.registerType(PlayerGameModeRequirement.ADAPTER_VARIANT, PlayerGameModeRequirement::class)
    }

    val gson: Gson by lazy {
        GsonBuilder()
            .setPrettyPrinting()
            .setVersion(VERSION_2_0)
            .registerTypeAdapter(ResourceLocation::class.java, IdentifierAdapter)
            .registerTypeAdapter(PokemonProperties::class.java, pokemonPropertiesShortAdapter)
            .registerTypeAdapter(Requirement::class.java, RidingRequirementAdapter)
            .registerTypeAdapter(InteractionEffect::class.java, InteractionEffectAdapter)
            .registerTypeAdapter(ExpressionLike::class.java, ExpressionLikeAdapter)
            .registerTypeAdapter(IntRange::class.java, IntRangeAdapter)
            .registerTypeAdapterFactory(OptionalTypeAdapterFactory())
            .registerTypeAdapterFactory(LowerCaseEnumTypeAdapterFactory())
            .registerTypeAdapter(
                ItemPredicate::class.java,
                ItemConditionWrapperAdapter(ConditionalRiding.server.registryAccess()),
            ).create()
    }

    override fun <T : Requirement> registerType(
        id: String,
        type: KClass<T>,
    ) {
        this.types[id.lowercase()] = type as KClass<Requirement>
    }

    override fun deserialize(
        json: JsonElement,
        typeOfT: Type,
        context: JsonDeserializationContext,
    ): Requirement {
        val variant =
            json.asJsonObject
                .get(VARIANT)
                .asString
                .lowercase()
        val type = getRequirementType(variant)
        return context.deserialize(json, type.java)
    }

    override fun serialize(
        requirement: Requirement,
        typeOfSrc: Type,
        context: JsonSerializationContext,
    ): JsonElement {
        val json = context.serialize(requirement, requirement::class.java).asJsonObject
        val variant = getVariant(requirement)
        json.addProperty(VARIANT, variant)
        return json
    }

    private fun getVariant(requirement: Requirement): String {
        val variant =
            this.types.inverse()[requirement::class] ?: throw IllegalArgumentException(
                "Cannot resolve requirement for type ${requirement::class.qualifiedName}",
            )

        return variant
    }

    private fun getRequirementType(variant: String): KClass<out Requirement> {
        val requirementType =
            this.types[variant] ?: throw IllegalArgumentException(
                "Cannot resolve requirement type for variant $variant",
            )

        return requirementType
    }
}
