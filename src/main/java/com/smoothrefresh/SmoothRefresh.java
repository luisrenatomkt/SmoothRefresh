package com.smoothrefresh;

import net.minecraftforge.common.config.Configuration;
import net.minecraftforge.fml.common.FMLCommonHandler;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;

@Mod(modid = "smoothrefresh", name = "SmoothRefresh", version = "1.0",
        clientSideOnly = true, acceptedMinecraftVersions = "[1.8.9]", acceptableRemoteVersions = "*")
public class SmoothRefresh {

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        Configuration cfg = new Configuration(event.getSuggestedConfigurationFile());
        cfg.load();
        String c = Configuration.CATEGORY_GENERAL;
        boolean enabled = cfg.getBoolean("enabled", c, true, "Liga/desliga o SmoothRefresh.");
        boolean pacing = cfg.getBoolean("advancedFramePacing", c, true,
                "Ritma os frames em um multiplo da taxa do monitor. Inativo com VSync ou limite de FPS do jogo.");
        boolean camera = cfg.getBoolean("cameraSmoothness", c, true,
                "Le o mouse de novo logo antes de desenhar. Nao altera sensibilidade.");
        boolean lowLatency = cfg.getBoolean("lowLatencyMode", c, false,
                "glFinish a cada frame: menos frames na fila da GPU, porem menos FPS.");
        int maxMultiplier = cfg.getInt("intensity", c, 4, 1, 6,
                "Multiplo maximo da taxa do monitor (4 em 60 Hz = ate 240 FPS).");
        int refresh = cfg.getInt("refreshRate", c, 0, 0, 1000, "Taxa do monitor em Hz. 0 = detectar.");
        if (cfg.hasChanged()) cfg.save();

        if (enabled) {
            FMLCommonHandler.instance().bus().register(
                    new RenderHandler(pacing, camera, lowLatency, maxMultiplier, refresh));
        }
    }
}
