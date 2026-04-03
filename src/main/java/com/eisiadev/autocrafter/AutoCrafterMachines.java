package com.eisiadev.autocrafter;

import com.eisiadev.machine.multiblock.AutoCrafterMachine;
import com.eisiadev.machine.multiblock.part.CraftingPatternHolder;

import com.gregtechceu.gtceu.api.machine.MachineDefinition;
import com.gregtechceu.gtceu.api.machine.MultiblockMachineDefinition;
import com.gregtechceu.gtceu.api.pattern.FactoryBlockPattern;
import com.gregtechceu.gtceu.api.pattern.MultiblockShapeInfo;
import com.gregtechceu.gtceu.api.pattern.Predicates;
import com.gregtechceu.gtceu.api.data.RotationState;
import com.gregtechceu.gtceu.api.recipe.OverclockingLogic;
import com.gregtechceu.gtceu.common.data.GTBlocks;
import com.gregtechceu.gtceu.common.data.GTMachines;
import com.gregtechceu.gtceu.common.data.GTRecipeModifiers;
import com.gregtechceu.gtceu.api.registry.registrate.GTRegistrate;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Blocks;

import javax.annotation.ParametersAreNonnullByDefault;
import java.util.List;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public final class AutoCrafterMachines {

    private AutoCrafterMachines() {}

    public static GTRegistrate REGISTRATE;

    public static MachineDefinition CRAFTING_PATTERN_HOLDER;
    public static MultiblockMachineDefinition AUTO_CRAFTER;

    public static void init() {
        CRAFTING_PATTERN_HOLDER = registerPatternHolder();
        AUTO_CRAFTER            = registerAutoCrafter();
    }

    private static MachineDefinition registerPatternHolder() {
        return REGISTRATE
                .machine("crafting_pattern_holder", CraftingPatternHolder::new)
                .abilities(CraftingPatternHolder.PATTERN_HOLDER)
                .rotationState(RotationState.ALL)
                .tooltips(
                        Component.translatable(
                                "block.autocrafter.crafting_pattern_holder.tooltip"))
                .register();
    }

    private static MultiblockMachineDefinition registerAutoCrafter() {
        return REGISTRATE
                .multiblock("auto_crafter", AutoCrafterMachine::new)
                .rotationState(RotationState.NON_Y_AXIS)
                .recipeType(AutoCrafterRecipeTypes.AUTO_CRAFTER)
                .recipeModifiers(
                        GTRecipeModifiers.PARALLEL_HATCH,
                        GTRecipeModifiers.ELECTRIC_OVERCLOCK.apply(
                                OverclockingLogic.NON_PERFECT_OVERCLOCK))
                .appearanceBlock(GTBlocks.CASING_TITANIUM_STABLE)
                .tooltips(
                        Component.translatable("block.autocrafter.auto_crafter.tooltip.0"),
                        Component.translatable("block.autocrafter.auto_crafter.tooltip.1"))
                .pattern(definition -> FactoryBlockPattern.start()
                        .aisle("CCCCC", "CGGGC", "CGGGC", "CGGGC", "CCCCC")
                        .aisle("CCCCC", "GTTTG", "GTTTG", "GTTTG", "CCCCC")
                        .aisle("CCCCC", "GTTTG", "GTTTG", "GTTTG", "CCCCC")
                        .aisle("CCCCC", "GTTTG", "GTTTG", "GTTTG", "CCCCC")
                        .aisle("CCKCC", "CGGGC", "CGGGC", "CGGGC", "CCCCC")
                        .where('K', Predicates.controller(
                                Predicates.blocks(definition.getBlock())))
                        .where('T', Predicates.blocks(Blocks.CRAFTING_TABLE))
                        .where('G', Predicates.blocks(GTBlocks.FUSION_GLASS.get()))
                        .where('C', Predicates.blocks(GTBlocks.CASING_TITANIUM_STABLE.get())
                                .setMinGlobalLimited(50)
                                .or(Predicates.autoAbilities(definition.getRecipeTypes()))
                                .or(Predicates.autoAbilities(true, false, true))
                                .or(Predicates.abilities(CraftingPatternHolder.PATTERN_HOLDER)
                                        .setMaxGlobalLimited(1))
                        )
                        .build()
                )
                .shapeInfos(definition -> {
                    MultiblockShapeInfo.ShapeInfoBuilder shapeBuilder =
                            MultiblockShapeInfo.builder()
                                    .aisle("CCCCC", "CGGGC", "CGGGC", "CGGGC", "CCCCC")
                                    .aisle("CCCCC", "GTTTG", "GTTTG", "GTTTG", "CCCCC")
                                    .aisle("CCCCC", "GTTTG", "GTTTG", "GTTTG", "CCCCC")
                                    .aisle("CCCCC", "GTTTG", "GTTTG", "GTTTG", "CCCCC")
                                    .aisle("CCKCC", "CGGGC", "CGGGC", "CGGGC", "CCCCC")
                                    .where('K', definition, Direction.SOUTH)
                                    .where('T', Blocks.CRAFTING_TABLE.defaultBlockState())
                                    .where('G', GTBlocks.FUSION_GLASS.getDefaultState())
                                    .where('C', GTBlocks.CASING_TITANIUM_STABLE.getDefaultState())
                                    .where('I', GTMachines.ITEM_IMPORT_BUS[0], Direction.SOUTH)
                                    .where('O', GTMachines.ITEM_EXPORT_BUS[0], Direction.SOUTH)
                                    .where('E', GTMachines.ENERGY_INPUT_HATCH[1], Direction.SOUTH);
                    return List.of(shapeBuilder.build());
                })
                .register();
    }
}