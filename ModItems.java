package com.tvmod.items;

import com.tvmod.TVMod;
import com.tvmod.blocks.ModBlocks;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

public class ModItems {

    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, TVMod.MOD_ID);

    public static final RegistryObject<Item> TV_ITEM = ITEMS.register("tv_block",
            () -> new BlockItem(ModBlocks.TV_BLOCK.get(),
                    new Item.Properties().tab(TVMod.TAB)));

    public static final RegistryObject<Item> PC_ITEM = ITEMS.register("pc_block",
            () -> new BlockItem(ModBlocks.PC_BLOCK.get(),
                    new Item.Properties().tab(TVMod.TAB)));

    public static void register(IEventBus bus) {
        ITEMS.register(bus);
    }
}
