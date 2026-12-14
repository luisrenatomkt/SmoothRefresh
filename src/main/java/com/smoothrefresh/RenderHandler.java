package com.smoothrefresh;

import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.GameSettings;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import org.lwjgl.opengl.Display;
import org.lwjgl.opengl.DisplayMode;
import org.lwjgl.opengl.GL11;

public final class RenderHandler {
    private static final long SPIN_NANOS = 2000000L;
    private static final long STALL_NANOS = 100000000L;

    private final boolean pacing, camera, lowLatency;
    private final int configuredHz;
    private final PacingGovernor governor;
    private long target, lastRelease;
    private int hz = 60, hzAge;

    RenderHandler(boolean pacing, boolean camera, boolean lowLatency, int maxMultiplier, int configuredHz) {
        this.pacing = pacing;
        this.camera = camera;
        this.lowLatency = lowLatency;
        this.configuredHz = configuredHz;
        this.governor = new PacingGovernor(maxMultiplier);
    }

    // LOWEST: espera depois dos outros mods, o mais perto possivel do desenho do mundo
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void onRenderTick(TickEvent.RenderTickEvent event) {
        if (event.phase != TickEvent.Phase.START) return;
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.theWorld == null || mc.currentScreen != null || !Display.isActive()) {
            lastRelease = 0L; // menus e janela sem foco ficam como no vanilla
            return;
        }
        if (lowLatency) GL11.glFinish();

        boolean vanillaLimited = mc.gameSettings.limitFramerate
                < GameSettings.Options.FRAMERATE_LIMIT.getValueMax();
        if (pacing && !mc.gameSettings.enableVsync && !vanillaLimited) {
            pace(mc);
        } else {
            governor.reset();
            lastRelease = 0L;
        }

        // Entrada mais recente: o vanilla le o delta do mouse logo depois deste evento
        if (camera) Display.processMessages();
    }

    private void pace(Minecraft mc) {
        if (hzAge-- <= 0) {
            hz = detectHz(mc);
            hzAge = 600;
        }
        long now = System.nanoTime();
        if (lastRelease == 0L || now - lastRelease > STALL_NANOS) {
            lastRelease = target = now;
            return;
        }
        governor.sample(now - lastRelease, hz);
        int n = governor.multiplier();
        if (n == 0) {
            lastRelease = target = now;
            return;
        }
        long next = target + PacingGovernor.period(hz, n);
        if (now >= next) {
            target = now; // atrasou: segue daqui, sem rajada para compensar
        } else {
            waitUntil(next);
            target = next;
        }
        lastRelease = System.nanoTime();
    }

    private static void waitUntil(long deadline) {
        while (deadline - System.nanoTime() > SPIN_NANOS) {
            try {
                Thread.sleep(1L);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            }
        }
        while (System.nanoTime() < deadline) {
            // espera ativa curta para precisao
        }
    }

    private int detectHz(Minecraft mc) {
        if (configuredHz > 0) return configuredHz;
        DisplayMode mode = mc.isFullScreen() ? Display.getDisplayMode() : Display.getDesktopDisplayMode();
        int f = mode.getFrequency();
        if (f <= 1) f = Display.getDesktopDisplayMode().getFrequency();
        return f > 1 ? f : 60;
    }
}
