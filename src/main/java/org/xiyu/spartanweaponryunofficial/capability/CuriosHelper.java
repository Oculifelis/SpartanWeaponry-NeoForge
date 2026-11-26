package org.xiyu.spartanweaponryunofficial.capability;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.fml.ModList;
import org.xiyu.spartanweaponryunofficial.compat.curios.CuriosCompat;
import org.xiyu.spartanweaponryunofficial.item.QuiverBaseItem;

/**
 * Curios is optional. Nothing in this class touches the Curios API directly, so it is safe to load
 * without Curios installed. Every Curios call goes through {@link CuriosCompat}, which is only
 * reached when {@link #LOADED} is true.
 */
public final class CuriosHelper {
    public static final String MOD_ID = "curios";
    public static final boolean LOADED = ModList.get() != null && ModList.get().isLoaded(MOD_ID);

    private CuriosHelper() {}

    /**
     * @return the first quiver worn in a Curios slot, or {@link ItemStack#EMPTY} when there is none or Curios is absent
     */
    public static ItemStack findQuiverCurio(LivingEntity entity) {
        if (!LOADED || entity == null)
            return ItemStack.EMPTY;
        return CuriosCompat.findFirstCurio(entity, stack -> stack.getItem() instanceof QuiverBaseItem);
    }
}
