package com.eisiadev.machine.multiblock.part;

import com.gregtechceu.gtceu.api.machine.IMachineBlockEntity;
import com.gregtechceu.gtceu.api.gui.GuiTextures;
import com.gregtechceu.gtceu.api.gui.widget.PhantomSlotWidget;
import com.gregtechceu.gtceu.api.machine.multiblock.PartAbility;
import com.gregtechceu.gtceu.api.machine.multiblock.part.MultiblockPartMachine;
import com.gregtechceu.gtceu.api.transfer.item.CustomItemStackHandler;

import com.lowdragmc.lowdraglib.gui.widget.Widget;
import com.lowdragmc.lowdraglib.gui.widget.WidgetGroup;
import com.lowdragmc.lowdraglib.jei.IngredientIO;
import com.lowdragmc.lowdraglib.syncdata.annotation.DescSynced;
import com.lowdragmc.lowdraglib.syncdata.annotation.Persisted;
import com.lowdragmc.lowdraglib.syncdata.field.ManagedFieldHolder;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.world.item.ItemStack;

import javax.annotation.ParametersAreNonnullByDefault;

/**
 * 3×3 조합 패턴을 저장하는 파트 머신.
 *
 * PhantomSlotWidget 9개로 구성된 UI를 제공한다.
 * PhantomSlot이므로 아이템을 실제로 소모하지 않으며
 * JEI/EMI 드래그앤드롭이 지원된다.
 *
 * 패턴 데이터는 @Persisted (NBT 자동 직렬화) +
 * @DescSynced (클라이언트 동기화)로 관리.
 *
 * PATTERN_HOLDER : AutoCrafterMod 생성자에서 초기화됨.
 *                  GT의 RegisterEvent<GTRecipeType> 발행 이전 시점이므로 안전.
 */
@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public class CraftingPatternHolder extends MultiblockPartMachine {

    /** AutoCrafterMod 생성자에서 초기화됨. */
    public static PartAbility PATTERN_HOLDER;

    public static final ManagedFieldHolder MANAGED_FIELD_HOLDER =
            new ManagedFieldHolder(CraftingPatternHolder.class,
                    MultiblockPartMachine.MANAGED_FIELD_HOLDER);

    /**
     * 3×3 패턴 슬롯 (인덱스 0~8, row-major).
     * @Persisted : NBT 자동 저장/로드
     * @DescSynced: 서버→클라 자동 동기화
     */
    @Persisted
    @DescSynced
    private final CustomItemStackHandler patternInventory =
            new CustomItemStackHandler(9);

    public CraftingPatternHolder(IMachineBlockEntity holder) {
        super(holder);
    }

    @Override
    public ManagedFieldHolder getFieldHolder() {
        return MANAGED_FIELD_HOLDER;
    }

    // ── 패턴 접근 API (CraftingRecipeLogic에서 호출) ────────

    /**
     * 저장된 패턴을 ItemStack[9] (row-major 3×3) 형태로 반환.
     * 빈 슬롯은 ItemStack.EMPTY.
     */
    public ItemStack[] getPattern() {
        ItemStack[] pattern = new ItemStack[9];
        for (int i = 0; i < 9; i++) {
            ItemStack stack = patternInventory.getStackInSlot(i);
            pattern[i] = stack.isEmpty() ? ItemStack.EMPTY : stack.copy();
        }
        return pattern;
    }

    /** 슬롯 하나라도 아이템이 있으면 패턴이 설정된 것으로 간주. */
    public boolean hasPattern() {
        for (int i = 0; i < 9; i++) {
            if (!patternInventory.getStackInSlot(i).isEmpty()) return true;
        }
        return false;
    }

    // ── UI — PhantomSlotWidget 3×3 ──────────────────────────

    /**
     * 컨트롤러 GUI에 통합되는 위젯을 반환.
     *
     * 레이아웃:
     *   group (70×70)
     *     └─ container (62×62, 4px 안쪽 여백, 배경=BACKGROUND_INVERSE)
     *           └─ PhantomSlotWidget × 9 (18×18 grid)
     */
    @Override
    public Widget createUIWidget() {
        var group = new WidgetGroup(0, 0, 70, 70);

        var container = new WidgetGroup(4, 4, 62, 62);
        container.setBackground(GuiTextures.BACKGROUND_INVERSE);

        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 3; col++) {
                int slotIndex = row * 3 + col;
                container.addWidget(
                        new PhantomSlotWidget(patternInventory, slotIndex,
                                4 + col * 18, 4 + row * 18)
                                .setBackgroundTexture(GuiTextures.SLOT)
                                .setIngredientIO(IngredientIO.INPUT)
                );
            }
        }

        group.addWidget(container);
        return group;
    }
}
