package com.eisiadev.machine.multiblock;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.NonNullList;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.StackedContents;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.ItemStack;

import javax.annotation.ParametersAreNonnullByDefault;

/**
 * 플레이어/인벤토리 없이 3×3 조합 격자를 시뮬레이션하는 컨테이너.
 *
 * MC 1.20.1의 {@link net.minecraft.world.inventory.CraftingContainer}는
 * AbstractContainerMenu를 요구하므로, 바닐라 RecipeManager에 직접 전달할 수 있는
 * 독립형 구현체를 별도로 정의한다.
 *
 * {@link net.minecraft.world.item.crafting.RecipeManager#getRecipeFor}의
 * 두 번째 인자 타입이 {@link CraftingContainer}이므로 이를 구현한다.
 */
@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public class SimpleCraftingContainer implements CraftingContainer {

    private final NonNullList<ItemStack> items;
    private final int width;
    private final int height;

    /**
     * @param items row-major NonNullList (size = width × height)
     */
    public SimpleCraftingContainer(NonNullList<ItemStack> items) {
        this(3, 3, items);
    }

    public SimpleCraftingContainer(int width, int height, NonNullList<ItemStack> items) {
        this.width  = width;
        this.height = height;
        this.items  = items;
    }

    // ──────────────────────────────────────────────
    // CraftingContainer
    // ──────────────────────────────────────────────

    @Override
    public int getWidth() { return width; }

    @Override
    public int getHeight() { return height; }

    @Override
    public NonNullList<ItemStack> getItems() { return items; }

    // ──────────────────────────────────────────────
    // Container
    // ──────────────────────────────────────────────

    @Override
    public int getContainerSize() { return items.size(); }

    @Override
    public boolean isEmpty() {
        return items.stream().allMatch(ItemStack::isEmpty);
    }

    @Override
    public ItemStack getItem(int slot) {
        return slot >= 0 && slot < items.size() ? items.get(slot) : ItemStack.EMPTY;
    }

    @Override
    public ItemStack removeItem(int slot, int amount) {
        if (slot < 0 || slot >= items.size() || items.get(slot).isEmpty()) {
            return ItemStack.EMPTY;
        }
        return items.get(slot).split(amount);
    }

    @Override
    public ItemStack removeItemNoUpdate(int slot) {
        if (slot < 0 || slot >= items.size()) return ItemStack.EMPTY;
        ItemStack stack = items.get(slot);
        if (stack.isEmpty()) return ItemStack.EMPTY;
        items.set(slot, ItemStack.EMPTY);
        return stack;
    }

    @Override
    public void setItem(int slot, ItemStack stack) {
        if (slot >= 0 && slot < items.size()) items.set(slot, stack);
    }

    @Override
    public void setChanged() { /* no-op */ }

    @Override
    public boolean stillValid(Player player) { return true; }

    @Override
    public void clearContent() {
        for (int i = 0; i < items.size(); i++) items.set(i, ItemStack.EMPTY);
    }

    @Override
    public void fillStackedContents(StackedContents contents) {
        for (ItemStack stack : items) contents.accountStack(stack);
    }
}
