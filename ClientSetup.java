package com.tvmod.client;

import com.tvmod.TVMod;
import com.tvmod.client.renderer.TVTileEntityRenderer;
import com.tvmod.container.ModContainers;
import com.tvmod.gui.PCScreen;
import com.tvmod.tileentity.ModTileEntities;
import net.minecraft.client.gui.ScreenManager;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

public class ClientSetup {

    public static void init(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            ScreenManager.register(ModContainers.PC_CONTAINER.get(), PCScreen::new);
            ClientRegistry.bindTileEntityRenderer(
                    ModTileEntities.TV_TILE_ENTITY.get(),
                    TVTileEntityRenderer::new);
        });
    }
}
