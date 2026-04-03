package com.eisiadev.autocrafter;

import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.recipe.GTRecipeType;
import com.gregtechceu.gtceu.api.registry.GTRegistries;

import com.gregtechceu.gtceu.common.data.GTSoundEntries;
import net.minecraft.resources.ResourceLocation;

/**
 * Auto Crafter 전용 GTRecipeType 등록.
 *
 * GTRegistries.RECIPE_TYPES는 GTCEu 자체 레지스트리로,
 * Forge DeferredRegister로는 등록할 수 없다.
 *
 * GTRecipeTypes.init() 내부 실행 순서:
 *   1. GTRegistries.RECIPE_TYPES.unfreeze()
 *   2. GT 자신의 RecipeType 등록
 *   3. ModLoader.postEvent(RegisterEvent<GTRecipeType>)  ← 이 시점에 init() 호출됨
 *   4. GTRegistries.RECIPE_TYPES.freeze()
 *
 * AutoCrafterMod 생성자에서 mod bus에 addGenericListener(GTRecipeType.class)로
 * 3번 시점에 init()을 호출한다.
 * GTRecipeCategories.freeze() 이전이므로 GTRecipeType 생성자 내부의
 * GTRecipeCategory.registerDefault() 호출이 안전하게 실행된다.
 */
public final class AutoCrafterRecipeTypes {

    private AutoCrafterRecipeTypes() {}

    public static GTRecipeType AUTO_CRAFTER;

    public static void init() {
        AUTO_CRAFTER = new GTRecipeType(
                ResourceLocation.fromNamespaceAndPath(AutoCrafterMod.MODID, "auto_crafter"),
                "auto_crafter")
                .setMaxIOSize(9, 1, 0, 0)
                .setEUIO(IO.IN)
                .setSound(GTSoundEntries.ARC);

        GTRegistries.RECIPE_TYPES.register(
                ResourceLocation.fromNamespaceAndPath(AutoCrafterMod.MODID, "auto_crafter"),
                AUTO_CRAFTER);
    }
}
