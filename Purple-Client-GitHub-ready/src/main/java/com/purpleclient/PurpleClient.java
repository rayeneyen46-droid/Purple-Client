package com.purpleclient;

import java.util.ArrayDeque;
import java.util.Deque;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;

public final class PurpleClient implements ClientModInitializer {
    private static final int PURPLE = 0xFFB36BFF;
    private static final int PANEL = 0xD9161022;
    private static final long CPS_WINDOW_NS = 1_000_000_000L;
    private static final Deque<Long> LEFT_CLICKS = new ArrayDeque<>();
    private static final Deque<Long> RIGHT_CLICKS = new ArrayDeque<>();

    @Override
    public void onInitializeClient() {
        HudElementRegistry.addLast(
            Identifier.fromNamespaceAndPath("purpleclient", "main_hud"),
            PurpleClient::render
        );
    }

    public static synchronized void recordMouseClick(int button, int action) {
        if (action != GLFW.GLFW_PRESS) return;
        long now = System.nanoTime();
        if (button == GLFW.GLFW_MOUSE_BUTTON_LEFT) {
            LEFT_CLICKS.addLast(now);
        } else if (button == GLFW.GLFW_MOUSE_BUTTON_RIGHT) {
            RIGHT_CLICKS.addLast(now);
        }
    }

    private static synchronized int countRecent(Deque<Long> clicks, long now) {
        while (!clicks.isEmpty() && now - clicks.peekFirst() > CPS_WINDOW_NS) {
            clicks.removeFirst();
        }
        return clicks.size();
    }

    private static void render(GuiGraphics g, DeltaTracker tickDelta) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.options.hideGui || mc.getWindow() == null) return;

        long now = System.nanoTime();
        int leftCps = countRecent(LEFT_CLICKS, now);
        int rightCps = countRecent(RIGHT_CLICKS, now);

        final int x = 9;
        final int y = 9;
        final int width = 139;
        final int height = 79;
        long window = mc.getWindow().handle();

        g.fill(x, y, x + width, y + height, PANEL);
        g.fill(x, y, x + width, y + 2, PURPLE);
        g.fill(x, y + 2, x + 1, y + height, 0xFF7540B8);

        g.drawString(mc.font, "PURPLE CLIENT", x + 8, y + 7, PURPLE, false);
        g.drawString(mc.font, "CPS", x + 8, y + 23, 0xFFDCCFEA, false);
        g.drawString(mc.font, "LMB " + leftCps + "   RMB " + rightCps,
            x + 43, y + 23, 0xFFFFFFFF, false);
        g.drawString(mc.font, "FPS", x + 8, y + 37, 0xFFDCCFEA, false);
        g.drawString(mc.font, mc.getFps() + " FPS", x + 43, y + 37, 0xFFFFFFFF, false);
        g.drawString(mc.font, "KEYS", x + 8, y + 53, 0xFFDCCFEA, false);

        int kx = x + 49;
        int ky = y + 50;
        drawKey(g, mc, window, "W", GLFW.GLFW_KEY_W, kx + 13, ky);
        drawKey(g, mc, window, "A", GLFW.GLFW_KEY_A, kx, ky + 13);
        drawKey(g, mc, window, "S", GLFW.GLFW_KEY_S, kx + 13, ky + 13);
        drawKey(g, mc, window, "D", GLFW.GLFW_KEY_D, kx + 26, ky + 13);
        drawKey(g, mc, window, "SPC", GLFW.GLFW_KEY_SPACE, kx + 43, ky + 13);
    }

    private static void drawKey(GuiGraphics g, Minecraft mc, long window,
                                String label, int key, int x, int y) {
        boolean pressed = mc.isWindowActive()
            && GLFW.glfwGetKey(window, key) == GLFW.GLFW_PRESS;
        int keyWidth = label.equals("SPC") ? 24 : 11;
        g.fill(x, y, x + keyWidth, y + 11, pressed ? 0xFF8E4BD0 : 0xFF352642);
        g.drawString(mc.font, label, x + 2, y + 2, 0xFFFFFFFF, false);
    }
}