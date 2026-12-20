package com.taczbridge;

import com.tacz.guns.api.TimelessAPI;
import com.tacz.guns.api.item.IGun;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import org.lwjgl.glfw.GLFW;

public class TaczTouchBridgeClient implements ClientModInitializer {

    private static boolean wasHoldingFireInput = false;
    private static int releaseShotDelayTicks = 0;

    @Override
    public void onInitializeClient() {
        ClientTickEvents.END_CLIENT_TICK.register(this::onClientTick);
    }

    private void onClientTick(Minecraft client) {
        if (client.player == null || client.screen != null) return;

        if (releaseShotDelayTicks > 0) {
            releaseShotDelayTicks--;
            if (releaseShotDelayTicks == 0) {
                client.options.keyAttack.setDown(false);
                client.options.keyUse.setDown(false);
            }
            return;
        }

        ItemStack mainHand = client.player.getMainHandItem();
        if (!(mainHand.getItem() instanceof IGun iGun)) {
            if (wasHoldingFireInput) {
                client.options.keyUse.setDown(false);
                client.options.keyAttack.setDown(false);
                wasHoldingFireInput = false;
            }
            return;
        }

        long window = client.getWindow().handle();
        boolean isFireInputDown = GLFW.glfwGetMouseButton(window, GLFW.GLFW_MOUSE_BUTTON_RIGHT) == GLFW.GLFW_PRESS;

        ResourceLocation gunId = iGun.getGunId(mainHand);
        boolean isSniper = TimelessAPI.getCommonGunIndex(gunId)
                .map(index -> "sniper".equalsIgnoreCase(index.getType()))
                .orElse(false);

        if (isSniper) {
            if (isFireInputDown) {
                client.options.keyUse.setDown(true);
                client.options.keyAttack.setDown(false);
            } else if (wasHoldingFireInput) {
                client.options.keyAttack.setDown(true);
                releaseShotDelayTicks = 1;
            }
        } else {
            client.options.keyUse.setDown(isFireInputDown);
            client.options.keyAttack.setDown(isFireInputDown);
        }

        wasHoldingFireInput = isFireInputDown;
    }
}
