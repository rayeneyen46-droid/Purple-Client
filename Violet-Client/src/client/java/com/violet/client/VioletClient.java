package com.violet.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;

public final class VioletClient implements ClientModInitializer {
    private static int leftCps;
    private static int rightCps;
    private static long windowStart = System.currentTimeMillis();
    private static int leftClicks;
    private static int rightClicks;
    private static boolean wasLeftDown;
    private static boolean wasRightDown;

    @Override
    public void onInitializeClient() {
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.getWindow() == null) return;
            long handle = client.getWindow().handle();
            boolean leftDown = GLFW.glfwGetMouseButton(handle, GLFW.GLFW_MOUSE_BUTTON_1) == GLFW.GLFW_PRESS;
            boolean rightDown = GLFW.glfwGetMouseButton(handle, GLFW.GLFW_MOUSE_BUTTON_2) == GLFW.GLFW_PRESS;
            if (leftDown && !wasLeftDown) leftClicks++;
            if (rightDown && !wasRightDown) rightClicks++;
            wasLeftDown = leftDown;
            wasRightDown = rightDown;
            long now = System.currentTimeMillis();
            if (now - windowStart >= 1000) {
                leftCps = leftClicks;
                rightCps = rightClicks;
                leftClicks = 0;
                rightClicks = 0;
                windowStart = now;
            }
        });

        HudElementRegistry.addLast(
            Identifier.fromNamespaceAndPath("violetclient", "pvp_hud"),
            (graphics, deltaTracker) -> {
                Minecraft mc = Minecraft.getInstance();
                if (mc.player == null || mc.options.hideGui) return;
                int x = 8;
                int y = 8;
                int purple = 0xFFD7A6FF;
                int white = 0xFFFFFFFF;
                graphics.fill(x - 4, y - 4, x + 112, y + 66, 0x990E0718);
                graphics.fill(x - 4, y - 4, x + 112, y - 2, 0xFF9B4DFF);
                graphics.drawString(mc.font, "VIOLET CLIENT", x, y, purple, false);
                graphics.drawString(mc.font, "FPS: " + mc.getFps(), x, y + 13, white, false);
                graphics.drawString(mc.font, "L-CPS: " + leftCps + "  R-CPS: " + rightCps, x, y + 26, white, false);
                graphics.drawString(mc.font, key("W", mc.options.keyUp.isDown()) + " " + key("A", mc.options.keyLeft.isDown()) + " " + key("S", mc.options.keyDown.isDown()) + " " + key("D", mc.options.keyRight.isDown()), x, y + 39, purple, false);
                graphics.drawString(mc.font, key("SPACE", mc.options.keyJump.isDown()) + "  " + key("SHIFT", mc.options.keyShift.isDown()), x, y + 52, purple, false);
            }
        );
    }

    private static String key(String label, boolean down) {
        return down ? "[" + label + "]" : label;
    }
}
