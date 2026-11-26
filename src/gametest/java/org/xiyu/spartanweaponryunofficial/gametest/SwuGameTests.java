package org.xiyu.spartanweaponryunofficial.gametest;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.FunctionGameTestInstance;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.TestData;
import net.minecraft.gametest.framework.TestEnvironmentDefinition;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.GameType;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;
import net.neoforged.neoforge.registries.RegisterEvent;
import org.xiyu.spartanweaponryunofficial.ModSpartanWeaponry;
import org.xiyu.spartanweaponryunofficial.capability.CuriosHelper;
import org.xiyu.spartanweaponryunofficial.init.ModItems;
import org.xiyu.spartanweaponryunofficial.util.QuiverHelper;

import java.util.function.Consumer;

/**
 * Compat GameTests. The base test always runs and proves the mod works whether or not Curios is
 * installed. The Curios test only registers when Curios is loaded.
 */
@EventBusSubscriber(modid = ModSpartanWeaponry.ID)
public final class SwuGameTests {
    private SwuGameTests() {}

    static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(ModSpartanWeaponry.ID, path);
    }

    static ResourceKey<Consumer<GameTestHelper>> function(String path) {
        return ResourceKey.create(Registries.TEST_FUNCTION, id(path));
    }

    @SubscribeEvent
    public static void registerFunctions(RegisterEvent event) {
        event.register(Registries.TEST_FUNCTION, helper -> {
            helper.register(id("quiver_hotbar"), SwuGameTests::quiverHotbar);
            if (CuriosHelper.LOADED)
                helper.register(id("curios_back_slot"), CuriosGameTests::backSlot);
        });
    }

    @SubscribeEvent
    public static void registerTests(RegisterGameTestsEvent event) {
        Holder<TestEnvironmentDefinition<?>> env = event.registerEnvironment(id("default"));
        TestData<Holder<TestEnvironmentDefinition<?>>> data =
                new TestData<>(env, Identifier.withDefaultNamespace("empty"), 100, 0, true);
        event.registerTest(id("quiver_hotbar"), new FunctionGameTestInstance(function("quiver_hotbar"), data));
        if (CuriosHelper.LOADED)
            event.registerTest(id("curios_back_slot"), new FunctionGameTestInstance(function("curios_back_slot"), data));
    }

    /** A quiver in the hotbar is found, and the Curios state matches what the run expects. */
    static void quiverHotbar(GameTestHelper helper) {
        boolean expectCurios = Boolean.getBoolean("swu.expectCurios");
        helper.assertTrue(CuriosHelper.LOADED == expectCurios,
                "Curios loaded=" + CuriosHelper.LOADED + " but this run expects " + expectCurios);

        // A plain mock player has no network connection, so optional mods never try to sync to it.
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        ItemStack quiver = new ItemStack(ModItems.SMALL_ARROW_QUIVER.get());
        player.getInventory().setItem(0, quiver);
        helper.assertTrue(QuiverHelper.getQuiverCurio(player).isEmpty(), "No quiver should be worn as a curio");
        helper.assertTrue(QuiverHelper.findFirstQuiver(player) == quiver, "Hotbar quiver was not found");
        helper.succeed();
    }
}
