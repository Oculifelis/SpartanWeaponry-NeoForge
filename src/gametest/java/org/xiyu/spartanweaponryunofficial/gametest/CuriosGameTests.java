package org.xiyu.spartanweaponryunofficial.gametest;

import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import org.xiyu.spartanweaponryunofficial.compat.curios.CuriosCompat;
import org.xiyu.spartanweaponryunofficial.init.ModItems;
import org.xiyu.spartanweaponryunofficial.util.QuiverHelper;
import top.theillusivec4.curios.api.CuriosApi;

/**
 * Only reached when Curios is loaded.
 */
final class CuriosGameTests {
    private CuriosGameTests() {}

    /** A quiver worn in the Curios back slot is found ahead of the hotbar. */
    static void backSlot(GameTestHelper helper) {
        // A plain mock player never joins the level, so build its Curios slots by hand.
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        CuriosApi.getCuriosInventory(player).ifPresent(handler -> {
            if (handler.getStacksHandler("back").isEmpty())
                handler.reset();
        });

        ItemStack quiver = new ItemStack(ModItems.MEDIUM_BOLT_QUIVER.get());
        helper.assertTrue(quiver.is(TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath("curios", "back"))),
                "Quiver is not in the curios:back tag");
        helper.assertTrue(CuriosCompat.equip(player, "back", 0, quiver), "Player has no Curios back slot");

        ItemStack worn = QuiverHelper.getQuiverCurio(player);
        helper.assertTrue(worn.is(ModItems.MEDIUM_BOLT_QUIVER.get()), "Worn quiver was not found, got " + worn);
        player.getInventory().setItem(0, new ItemStack(ModItems.SMALL_ARROW_QUIVER.get()));
        helper.assertTrue(QuiverHelper.findFirstQuiver(player).is(ModItems.MEDIUM_BOLT_QUIVER.get()),
                "Worn quiver should be used before the hotbar one");
        helper.succeed();
    }
}
