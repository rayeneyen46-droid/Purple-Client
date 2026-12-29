package com.violet.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;
import org.lwjgl.glfw.GLFWMouseButtonCallback;

public final class VioletClient implements ClientModInitializer {
    private static volatile int leftCps;
    private static volatile int rightCps;
    private static long windowStart = System.currentTimeMillis();
    private static int leftClicks;
    private static int rightClicks;

    // Count actual GLFW press events instead of sampling button state once per game tick.
    // Sampling at 20 ticks/second misses rapid clicks and can make CPS appear stuck near 1.
    private static GLFWMouseButtonCallback installedCallback;
    private static GLFWMouseButtonCallback previousCallback;
    private static long callbackWindow;

    private static boolean boostEnabled;
    private static boolean wasF8Down;
    private static int previousRenderDistance = -1;

    @Override
    public void onInitializeClient() {
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.getWindow() == null) return;

            long handle = client.getWindow().handle();
            installMouseCounter(handle);

            long now = System.currentTimeMillis();
            if (now - windowStart >= 1000) {
                synchronized (VioletClient.class) {
                    leftCps = leftClicks;
                    rightCps = rightClicks;
                    leftClicks = 0;
                    rightClicks = 0;
                }
                windowStart = now;
            }

            boolean f8Down = GLFW.glfwGetKey(handle, GLFW.GLFW_KEY_F8) == GLFW.GLFW_PRESS;
            if (f8Down && !wasF8Down) {
                if (!boostEnabled) {
                    previousRenderDistance = client.options.renderDistance().get();
                    client.options.renderDistance().set(Math.min(previousRenderDistance, 8));
                    boostEnabled = true;
                } else {
                    if (previousRenderDistance > 0) {
                        client.options.renderDistance().set(previousRenderDistance);
                    }
                    boostEnabled = false;
                }
            }
            wasF8Down = f8Down;
        });

        HudElementRegistry.addLast(
            Identifier.fromNamespaceAndPath("violetclient", "pvp_hud"),
            (graphics, deltaTracker) -> {
                Minecraft mc = Minecraft.getInstance();
                if (mc.player == null || mc.options.hideGui) return;

                int x = 8;
                int y = 8;
                int panelWidth = 142;
                int panelHeight = 91;
                int purple = 0xFFD7A6FF;
                int brightPurple = 0xFFB45CFF;
                int white = 0xFFFFFFFF;
                int black = 0xEE080610;
                int tile = 0xFF21152E;

                graphics.fill(x - 4, y - 4, x + panelWidth, y + panelHeight, black);
                graphics.fill(x - 4, y - 4, x + panelWidth, y - 2, brightPurple);
                graphics.fill(x - 4, y + panelHeight - 2, x + panelWidth, y + panelHeight, 0xFF5A287D);

                graphics.drawString(mc.font, "VIOLETCLIENTCHEATBREAKER", x, y, purple, false);
                graphics.drawString(mc.font, "FPS: " + mc.getFps(), x, y + 13, white, false);
                graphics.drawString(mc.font, "L-CPS: " + leftCps + "  R-CPS: " + rightCps, x, y + 26, white, false);
                graphics.drawString(mc.font, "CPS TARGET: 12 - 37", x, y + 39, purple, false);

                drawKey(graphics, mc, x, y + 53, "W", mc.options.keyUp.isDown(), tile, brightPurple, white);
                drawKey(graphics, mc, x + 19, y + 53, "A", mc.options.keyLeft.isDown(), tile, brightPurple, white);
                drawKey(graphics, mc, x + 38, y + 53, "S", mc.options.keyDown.isDown(), tile, brightPurple, white);
                drawKey(graphics, mc, x + 57, y + 53, "D", mc.options.keyRight.isDown(), tile, brightPurple, white);
                drawKey(graphics, mc, x + 82, y + 53, "SPC", mc.options.keyJump.isDown(), tile, brightPurple, white);
                drawKey(graphics, mc, x + 113, y + 53, "SH", mc.options.keyShift.isDown(), tile, brightPurple, white);

                graphics.drawString(mc.font, "F8 FPS BOOST: " + (boostEnabled ? "ON" : "OFF"),
                    x, y + 75, boostEnabled ? 0xFFB7FFB7 : purple, false);
            }
        );
    }

    private static void installMouseCounter(long handle) {
        if (callbackWindow == handle) return;

        if (installedCallback != null) {
            GLFW.glfwSetMouseButtonCallback(callbackWindow, previousCallback);
            installedCallback.free();
            installedCallback = null;
            previousCallback = null;
        }

        previousCallback = GLFW.glfwSetMouseButtonCallback(handle, null);
        installedCallback = GLFWMouseButtonCallback.create((window, button, action, mods) -> {
            if (action == GLFW.GLFW_PRESS) {
                synchronized (VioletClient.class) {
                    if (button == GLFW.GLFW_MOUSE_BUTTON_1) leftClicks++;
                    if (button == GLFW.GLFW_MOUSE_BUTTON_2) rightClicks++;
                }
            }
            if (previousCallback != null) {
                previousCallback.invoke(window, button, action, mods);
            }
        });
        GLFW.glfwSetMouseButtonCallback(handle, installedCallback);
        callbackWindow = handle;
    }

    private static void drawKey(net.minecraft.client.gui.GuiGraphics graphics, Minecraft mc,
                                int x, int y, String label, boolean down,
                                int tile, int active, int text) {
        int background = down ? active : tile;
        graphics.fill(x, y, x + 17, y + 16, background);
        graphics.fill(x, y + 14, x + 17, y + 16, down ? 0xFFFFFFFF : 0xFF5A287D);
        int textWidth = mc.font.width(label);
        graphics.drawString(mc.font, label, x + (17 - textWidth) / 2, y + 4,
            down ? 0xFF100818 : text, false);
    }
}
