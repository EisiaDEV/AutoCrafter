package com.eisiadev.autocrafter;

import com.gregtechceu.gtceu.api.addon.GTAddon;
import com.gregtechceu.gtceu.api.addon.IGTAddon;
import com.gregtechceu.gtceu.api.registry.registrate.GTRegistrate;

import net.minecraft.MethodsReturnNonnullByDefault;

import javax.annotation.ParametersAreNonnullByDefault;

/**
 * GTCEu Addon 진입점.
 *
 * getRegistrate()는 렌더링과 무관합니다 (RuntimeBlockstateProvider는 KubeJS 전용).
 * blockstate/model JSON은 AutoCrafterRenderer가 RegisterDynamicResourcesEvent 시점에
 * GTDynamicResourcePack에 직접 주입합니다.
 *
 * 머신 등록은 AutoCrafterMod의 addGenericListener(MachineDefinition.class)에서
 * gtceu:machine 레지스트리가 열려있는 타이밍에 처리합니다.
 */
@GTAddon
@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public class AutoCrafterAddon implements IGTAddon {

    @Override
    public GTRegistrate getRegistrate() {
        // 자체 REGISTRATE 반환 → GT RuntimeBlockstateProvider가 이 REGISTRATE도 처리
        return AutoCrafterMachines.REGISTRATE;
    }

    @Override
    public void initializeAddon() {
        // gtceu:machine·recipe_category 모두 이 시점엔 freeze됨.
        // 실제 등록은 AutoCrafterMod 생성자의 addGenericListener들에서 처리.
        AutoCrafterMod.LOGGER.info("[AutoCrafter] Addon initialized.");
    }

    @Override
    public String addonModId() {
        return AutoCrafterMod.MODID;
    }
}
