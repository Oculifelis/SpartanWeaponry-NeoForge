package org.xiyu.spartanweaponryunofficial.compat.curios;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.SlotResult;

import java.util.function.Predicate;

/**
 * All direct Curios API use lives here. Only call this class when Curios is loaded.
 */
public final class CuriosCompat {
    private CuriosCompat() {}

    public static ItemStack findFirstCurio(LivingEntity entity, Predicate<ItemStack> filter) {
        return CuriosApi.getCuriosInventory(entity)
                .flatMap(handler -> handler.findFirstCurio(filter))
                .map(SlotResult::stack)
                .orElse(ItemStack.EMPTY);
    }

    /**
     * Puts a stack into a Curios slot. Returns false when the entity has no such slot.
     */
    public static boolean equip(LivingEntity entity, String slot, int index, ItemStack stack) {
        return CuriosApi.getCuriosInventory(entity).map(handler -> {
            if (handler.getStacksHandler(slot).isEmpty())
                return false;
            handler.setEquippedCurio(slot, index, stack);
            return true;
        }).orElse(false);
    }
}
