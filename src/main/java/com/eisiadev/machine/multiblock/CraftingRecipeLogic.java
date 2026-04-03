package com.eisiadev.machine.multiblock;

import com.eisiadev.autocrafter.AutoCrafterRecipeTypes;
import com.eisiadev.machine.multiblock.part.CraftingPatternHolder;

import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.capability.recipe.IRecipeHandler;
import com.gregtechceu.gtceu.api.capability.recipe.ItemRecipeCapability;
import com.gregtechceu.gtceu.api.machine.trait.NotifiableItemStackHandler;
import com.gregtechceu.gtceu.api.machine.trait.RecipeLogic;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.api.recipe.GTRecipeType;
import com.gregtechceu.gtceu.api.recipe.ingredient.SizedIngredient;
import com.gregtechceu.gtceu.data.recipe.builder.GTRecipeBuilder;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.NonNullList;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;

import javax.annotation.ParametersAreNonnullByDefault;

/**
 * AutoCrafterMachine 전용 RecipeLogic.
 *
 * 동작 흐름:
 *  1. searchRecipe() — GT recipe DB 우회, 바닐라 RecipeManager 직접 조회.
 *  2. CraftingPatternHolder에서 3×3 패턴 읽기.
 *  3. input hatch 아이템으로 SimpleCraftingContainer 구성.
 *  4. RecipeManager.getRecipeFor(CRAFTING, container, level).
 *  5. GTRecipe로 변환 (damageable 아이템은 제외) 후 반환.
 *  6. onRecipeFinish() —
 *       - damageable semi-consumable: GT 레시피가 빼가지 않으므로
 *         input hatch 해당 슬롯에 직접 damage+1 적용.
 *       - 일반 remaining 아이템(버킷 등): output hatch로.
 */
@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public class CraftingRecipeLogic extends RecipeLogic {

    private static final ResourceLocation SYNTH_ID =
            ResourceLocation.fromNamespaceAndPath("autocrafter", "auto_crafter/synthetic");

    @Nullable private CraftingRecipe          activeCraftingRecipe;
    @Nullable private SimpleCraftingContainer activeContainer;

    /**
     * 패턴에서 수집한 damageable 아이템 목록.
     * onRecipeFinish()에서 input hatch 슬롯에 damage를 직접 적용하는 데 사용.
     */
    private final List<ItemStack> damageableInputs = new ArrayList<>();

    public CraftingRecipeLogic(AutoCrafterMachine machine) {
        super(machine);
    }

    // ── searchRecipe ────────────────────────────────────────

    @Override
    public @NotNull Iterator<GTRecipe> searchRecipe() {
        AutoCrafterMachine crafter = (AutoCrafterMachine) machine;
        CraftingPatternHolder holder = crafter.getPatternHolder();
        if (holder == null || !holder.hasPattern()) return Collections.emptyIterator();

        Level level = crafter.getLevel();
        if (level == null) return Collections.emptyIterator();

        ItemStack[] pattern  = holder.getPattern();
        List<ItemStack> available = collectInputItems(crafter);
        if (available.isEmpty()) return Collections.emptyIterator();

        SimpleCraftingContainer container = buildContainer(pattern, available);
        if (container == null) return Collections.emptyIterator();

        CraftingRecipe matched = level.getRecipeManager()
                .getRecipeFor(RecipeType.CRAFTING, container, level)
                .orElse(null);
        if (matched == null) return Collections.emptyIterator();

        GTRecipeType recipeType = AutoCrafterRecipeTypes.AUTO_CRAFTER;
        GTRecipe gtRecipe = toGTRecipe(recipeType, matched, container, pattern, level);
        if (gtRecipe == null) return Collections.emptyIterator();

        activeCraftingRecipe = matched;
        activeContainer      = container;

        return Collections.singleton(gtRecipe).iterator();
    }

    // ── Input 수집 ──────────────────────────────────────────

    private List<ItemStack> collectInputItems(AutoCrafterMachine crafter) {
        List<ItemStack> result = new ArrayList<>();
        for (IRecipeHandler<?> handler :
                crafter.getCapabilitiesFlat(IO.IN, ItemRecipeCapability.CAP)) {
            if (handler instanceof NotifiableItemStackHandler h) {
                for (int i = 0; i < h.getSlots(); i++) {
                    ItemStack s = h.getStackInSlot(i);
                    if (!s.isEmpty()) result.add(s.copy());
                }
            }
        }
        return result;
    }

    // ── CraftingContainer 구성 ──────────────────────────────

    @Nullable
    private SimpleCraftingContainer buildContainer(ItemStack[] pattern,
                                                   List<ItemStack> available) {
        List<ItemStack> pool = new ArrayList<>();
        for (ItemStack s : available) pool.add(s.copy());

        NonNullList<ItemStack> slots = NonNullList.withSize(9, ItemStack.EMPTY);

        for (int i = 0; i < 9; i++) {
            ItemStack required = pattern[i];
            if (required.isEmpty()) continue;

            boolean found = false;

            if (required.isDamageableItem()) {
                // semi-consumable: 아이템 종류만 비교 (내구도 무시).
                // input hatch의 도구는 이미 손상됐을 수 있으므로 NBT/damage 비교 금지.
                for (ItemStack poolStack : pool) {
                    if (!poolStack.isEmpty() && poolStack.is(required.getItem())) {
                        slots.set(i, poolStack.copyWithCount(1));
                        poolStack.shrink(1);
                        found = true;
                        break;
                    }
                }
            } else {
                // 1차: 아이템 + NBT 완전 일치
                for (ItemStack poolStack : pool) {
                    if (!poolStack.isEmpty() &&
                            ItemStack.isSameItemSameTags(poolStack, required)) {
                        slots.set(i, poolStack.copyWithCount(1));
                        poolStack.shrink(1);
                        found = true;
                        break;
                    }
                }
                // 2차: NBT 없는 경우 아이템 종류만 비교
                if (!found && !required.hasTag()) {
                    for (ItemStack poolStack : pool) {
                        if (!poolStack.isEmpty() && poolStack.is(required.getItem())) {
                            slots.set(i, poolStack.copyWithCount(1));
                            poolStack.shrink(1);
                            found = true;
                            break;
                        }
                    }
                }
            }

            if (!found) return null;
        }

        return new SimpleCraftingContainer(slots);
    }

    // ── GTRecipe 변환 ───────────────────────────────────────

    @Nullable
    private GTRecipe toGTRecipe(GTRecipeType recipeType,
                                CraftingRecipe recipe,
                                SimpleCraftingContainer container,
                                ItemStack[] pattern,
                                Level level) {
        if (recipeType == null) return null;

        ItemStack result = recipe.assemble(container, level.registryAccess());
        if (result.isEmpty()) return null;

        GTRecipeBuilder builder = GTRecipeBuilder.of(SYNTH_ID, recipeType);

        damageableInputs.clear();
        for (ItemStack stack : pattern) {
            if (stack.isEmpty()) continue;
            if (stack.isDamageableItem()) {
                // GT 레시피 input에서 제외 — GT가 소모하지 않도록.
                // 대신 onRecipeFinish()에서 직접 damage 적용.
                damageableInputs.add(stack.copy());
            } else {
                builder.inputItems(SizedIngredient.create(stack));
            }
        }
        builder.outputItems(result);
        builder.duration(20);  // 1초
        builder.EUt(8);        // ULV 수준

        return builder.buildRawRecipe();
    }

    // ── 레시피 완료 ─────────────────────────────────────────

    @Override
    public void onRecipeFinish() {
        super.onRecipeFinish();

        AutoCrafterMachine crafter = (AutoCrafterMachine) machine;

        // ① damageable semi-consumable: input hatch 슬롯에 직접 damage+1 적용
        applyToolDamage(crafter);

        // ② 일반 remaining 아이템 (버킷 환수 등): output hatch로
        if (activeCraftingRecipe != null && activeContainer != null) {
            List<ItemStack> remaining = activeCraftingRecipe.getRemainingItems(activeContainer);
            List<IRecipeHandler<?>> outHandlers =
                    crafter.getCapabilitiesFlat(IO.OUT, ItemRecipeCapability.CAP);

            for (ItemStack rem : remaining) {
                if (rem.isEmpty() || rem.isDamageableItem()) continue;

                ItemStack toInsert = rem.copy();

                outer:
                for (IRecipeHandler<?> handler : outHandlers) {
                    if (handler instanceof NotifiableItemStackHandler h) {
                        for (int slot = 0; slot < h.getSlots(); slot++) {
                            toInsert = h.insertItemInternal(slot, toInsert, false);
                            if (toInsert.isEmpty()) break outer;
                        }
                    }
                }

                if (!toInsert.isEmpty()) {
                    Level level = crafter.getLevel();
                    if (level != null && !level.isClientSide) {
                        level.addFreshEntity(new ItemEntity(
                                level,
                                crafter.getPos().getX() + 0.5,
                                crafter.getPos().getY() + 1.5,
                                crafter.getPos().getZ() + 0.5,
                                toInsert));
                    }
                }
            }
        }

        activeCraftingRecipe = null;
        activeContainer      = null;
        damageableInputs.clear();
    }

    /**
     * 패턴에 있는 damageable 아이템마다 input hatch 슬롯을 찾아 damage+1 적용.
     * 내구도 소진(damage >= maxDamage)되면 count 1 감소 (스택이 1개면 EMPTY).
     * 같은 아이템이 패턴에 여러 번 등장할 경우 각 entry마다 한 번씩 처리.
     */
    private void applyToolDamage(AutoCrafterMachine crafter) {
        if (damageableInputs.isEmpty()) return;

        // 남은 처리 대상 복사본 (순차 소비)
        List<ItemStack> toProcess = new ArrayList<>(damageableInputs);

        outer:
        for (IRecipeHandler<?> handler :
                crafter.getCapabilitiesFlat(IO.IN, ItemRecipeCapability.CAP)) {
            if (!(handler instanceof NotifiableItemStackHandler h)) continue;

            for (int slot = 0; slot < h.getSlots(); slot++) {
                if (toProcess.isEmpty()) break outer;

                ItemStack inSlot = h.getStackInSlot(slot);
                if (inSlot.isEmpty()) continue;

                // 처리 목록에서 이 슬롯 아이템과 같은 종류 찾기
                int matchIdx = -1;
                for (int j = 0; j < toProcess.size(); j++) {
                    if (toProcess.get(j).is(inSlot.getItem())) {
                        matchIdx = j;
                        break;
                    }
                }
                if (matchIdx < 0) continue;

                toProcess.remove(matchIdx);

                int newDamage = inSlot.getDamageValue() + 1;
                if (newDamage >= inSlot.getMaxDamage()) {
                    // 내구도 소진
                    if (inSlot.getCount() > 1) {
                        // 스택에서 1개만 소진, 나머지는 damage 초기화된 새것
                        ItemStack updated = inSlot.copy();
                        updated.shrink(1);
                        updated.setDamageValue(0);
                        h.setStackInSlot(slot, updated);
                    } else {
                        h.setStackInSlot(slot, ItemStack.EMPTY);
                    }
                } else {
                    ItemStack updated = inSlot.copy();
                    updated.setDamageValue(newDamage);
                    h.setStackInSlot(slot, updated);
                }
            }
        }
    }
}
