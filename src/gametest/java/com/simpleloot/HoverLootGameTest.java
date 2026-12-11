package com.simpleloot;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.screens.inventory.ContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public final class HoverLootGameTest implements FabricClientGameTest {
    @Override
    public void runTest(ClientGameTestContext context) {
        try (var world = context.worldBuilder().create()) {
            var connection = world.getConnection();
            var server = world.getServer();
            var chest = server.computeOnServer(instance -> {
                var contents = new SimpleContainer(27);
                contents.setItem(0, new ItemStack(Items.DIAMOND, 3));
                contents.setItem(1, new ItemStack(Items.EMERALD, 2));
                connection.getServerPlayer().openMenu(new SimpleMenuProvider(
                        (id, inventory, player) -> ChestMenu.threeRows(id, inventory, contents),
                        Component.literal("Test chest")));
                return contents;
            });
            context.waitForScreen(ContainerScreen.class);
            context.waitFor(client -> ((ContainerScreen) client.gui.screen()).getMenu().getSlot(0).hasItem());
            var key = SimpleLootClient.hoverLootKeyBinding;
            context.runOnClient(client -> {
                key.setKey(InputConstants.Type.KEYBOARD.getOrCreate(InputConstants.KEY_F8));
                KeyMapping.resetMapping();
            });
            hoverSlot(context, 0);
            server.runOnServer(instance -> {
                if (chest.countItem(Items.DIAMOND) != 3) throw new AssertionError("Transferred before key press");
            });
            context.getInput().holdKey(key);
            server.waitFor(instance -> chest.getItem(0).isEmpty());
            hoverSlot(context, 1);
            server.waitFor(instance -> chest.getItem(1).isEmpty());
            context.getInput().releaseKey(key);
            server.runOnServer(instance -> {
                var inventory = connection.getServerPlayer().getInventory();
                if (inventory.countItem(Items.DIAMOND) != 3 || inventory.countItem(Items.EMERALD) != 2) {
                    throw new AssertionError("Hovered stacks did not reach the player intact");
                }
            });
        }
    }

    private static void hoverSlot(ClientGameTestContext context, int index) {
        double[] cursor = context.computeOnClient(client -> {
            var screen = (ContainerScreen) client.gui.screen();
            var window = client.getWindow();
            // The three-row chest is 176 by 168 GUI pixels. Aim at the slot center.
            double x = (screen.width - 176) / 2 + 16 + index * 18;
            double y = (screen.height - 168) / 2 + 26;
            return new double[] {x * window.getWidth() / window.getGuiScaledWidth(),
                    y * window.getHeight() / window.getGuiScaledHeight()};
        });
        context.getInput().setCursorPos(cursor[0], cursor[1]);
        context.waitTicks(3);
    }
}
