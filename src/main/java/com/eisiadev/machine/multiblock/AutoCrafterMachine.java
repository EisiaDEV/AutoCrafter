package com.eisiadev.machine.multiblock;

import com.eisiadev.machine.multiblock.part.CraftingPatternHolder;

import com.gregtechceu.gtceu.api.machine.IMachineBlockEntity;
import com.gregtechceu.gtceu.api.machine.feature.multiblock.IMultiPart;
import com.gregtechceu.gtceu.api.machine.multiblock.WorkableElectricMultiblockMachine;
import com.gregtechceu.gtceu.api.machine.trait.RecipeLogic;

import net.minecraft.MethodsReturnNonnullByDefault;

import org.jetbrains.annotations.Nullable;

import javax.annotation.ParametersAreNonnullByDefault;

/**
 * 자동 조합기 멀티블록 컨트롤러.
 *
 * 레시피 로직은 CraftingRecipeLogic에 위임.
 * 패턴 홀더(CraftingPatternHolder) 참조를 구조 형성 시 캐싱해
 * 매 tick getParts() 순회를 방지.
 *
 * getRecipeTypes()는 override하지 않음 —
 * definition.recipeType(AUTO_CRAFTER)으로 이미 등록되어 있으므로
 * super 구현이 올바른 값을 반환함.
 */
@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public class AutoCrafterMachine extends WorkableElectricMultiblockMachine {

    @Nullable
    private CraftingPatternHolder cachedPatternHolder;

    public AutoCrafterMachine(IMachineBlockEntity holder) {
        super(holder);
    }

    @Override
    protected RecipeLogic createRecipeLogic(Object... args) {
        return new CraftingRecipeLogic(this);
    }

    // ── 구조 형성 / 해제 ────────────────────────────────────

    @Override
    public void onStructureFormed() {
        super.onStructureFormed();
        cachePatternHolder();
    }

    @Override
    public void onStructureInvalid() {
        super.onStructureInvalid();
        cachedPatternHolder = null;
    }

    private void cachePatternHolder() {
        cachedPatternHolder = null;
        for (IMultiPart part : getParts()) {
            if (part instanceof CraftingPatternHolder holder) {
                cachedPatternHolder = holder;
                break;
            }
        }
    }

    // ── 패턴 홀더 접근 ──────────────────────────────────────

    /**
     * 연결된 CraftingPatternHolder 반환.
     * 구조가 형성되지 않았거나 홀더가 없으면 null.
     */
    @Nullable
    public CraftingPatternHolder getPatternHolder() {
        return cachedPatternHolder;
    }
}
