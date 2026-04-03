package com.eisiadev.autocrafter;

import com.eisiadev.machine.multiblock.part.CraftingPatternHolder;

import com.gregtechceu.gtceu.api.GTCEuAPI;
import com.gregtechceu.gtceu.api.machine.MachineDefinition;
import com.gregtechceu.gtceu.api.machine.multiblock.PartAbility;
import com.gregtechceu.gtceu.api.recipe.GTRecipeType;
import com.gregtechceu.gtceu.api.registry.registrate.GTRegistrate;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.annotation.ParametersAreNonnullByDefault;

@Mod(AutoCrafterMod.MODID)
@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public class AutoCrafterMod {

    public static final String MODID = "autocrafter";
    public static final Logger LOGGER = LoggerFactory.getLogger(MODID);

    public AutoCrafterMod(FMLJavaModLoadingContext context) {
        LOGGER.info("[AutoCrafter] Loading...");

        // REGISTRATE: AutoCrafterAddon.getRegistrate()로 GT에 노출되어
        // RuntimeBlockstateProvider가 우리 머신 blockstate/model을 자동 생성
        AutoCrafterMachines.REGISTRATE = GTRegistrate.create(MODID);
        CraftingPatternHolder.PATTERN_HOLDER = new PartAbility("pattern_holder");

        IEventBus modBus = context.getModEventBus();
        AutoCrafterMachines.REGISTRATE.registerRegistrate();

        // RecipeType: recipe_category freeze 이전 타이밍
        modBus.addGenericListener(GTRecipeType.class,
                (GTCEuAPI.RegisterEvent<ResourceLocation, GTRecipeType> event) ->
                        AutoCrafterRecipeTypes.init());

        // MachineDefinition: gtceu:machine 레지스트리가 열려있는 유일한 타이밍
        // initializeAddon()은 machine 레지스트리 freeze 이후에 불리므로 사용 불가
        modBus.addGenericListener(MachineDefinition.class,
                (GTCEuAPI.RegisterEvent<ResourceLocation, MachineDefinition> event) ->
                        AutoCrafterMachines.init());

        modBus.addListener(this::onCommonSetup);

        LOGGER.info("[AutoCrafter] Loading complete.");
    }

    private void onCommonSetup(FMLCommonSetupEvent event) {
        LOGGER.info("[AutoCrafter] Common setup complete.");
    }
}
