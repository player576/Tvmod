package com.tvmod.blocks;

import com.tvmod.TVMod;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

public class ModBlocks {

    public static final DeferredRegister<Block> BLOCKS =
            DeferredRegister.create(ForgeRegistries.BLOCKS, TVMod.MOD_ID);

    public static final RegistryObject<Block> TV_BLOCK = BLOCKS.register("tv_block",
            () -> new TVBlock(AbstractBlock.Properties.of(Material.METAL)
                    .strength(2.0f)
                    .noOcclusion()));

    public static final RegistryObject<Block> PC_BLOCK = BLOCKS.register("pc_block",
            () -> new PCBlock(AbstractBlock.Properties.of(Material.METAL)
                    .strength(2.0f)
                    .noOcclusion()));

    public static void register(IEventBus bus) {
        BLOCKS.register(bus);
    }
}
