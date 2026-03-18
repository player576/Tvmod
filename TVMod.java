package com.tvmod;

import com.tvmod.blocks.ModBlocks;
import com.tvmod.commands.TVCommands;
import com.tvmod.container.ModContainers;
import com.tvmod.items.ModItems;
import com.tvmod.network.PacketHandler;
import com.tvmod.tileentity.ModTileEntities;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemStack;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(TVMod.MOD_ID)
public class TVMod {

    public static final String MOD_ID = "tvmod";

    public static final ItemGroup TAB = new ItemGroup("tvmod") {
        @Override
        public ItemStack makeIcon() {
            return new ItemStack(ModItems.TV_ITEM.get());
        }
    };

    public TVMod() {
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();

        ModBlocks.register(bus);
        ModItems.register(bus);
        ModTileEntities.register(bus);
        ModContainers.register(bus);

        bus.addListener(this::setup);
        bus.addListener(this::clientSetup);

        MinecraftForge.EVENT_BUS.addListener(this::onRegisterCommands);
        MinecraftForge.EVENT_BUS.register(this);
    }

    private void setup(final FMLCommonSetupEvent event) {
        PacketHandler.register();
    }

    private void clientSetup(final FMLClientSetupEvent event) {
        com.tvmod.client.ClientSetup.init(event);
    }

    private void onRegisterCommands(RegisterCommandsEvent event) {
        TVCommands.register(event.getDispatcher());
    }
}
