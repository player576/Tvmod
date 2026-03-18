package com.tvmod.container;

import com.tvmod.TVMod;
import net.minecraft.inventory.container.ContainerType;
import net.minecraftforge.common.extensions.IForgeContainerType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

public class ModContainers {

    public static final DeferredRegister<ContainerType<?>> CONTAINERS =
            DeferredRegister.create(ForgeRegistries.CONTAINERS, TVMod.MOD_ID);

    public static final RegistryObject<ContainerType<PCContainer>> PC_CONTAINER =
            CONTAINERS.register("pc_container",
                    () -> IForgeContainerType.create((windowId, inv, data) -> {
                        net.minecraft.util.math.BlockPos pos = data.readBlockPos();
                        return new PCContainer(windowId, inv, pos);
                    }));

    public static void register(IEventBus bus) {
        CONTAINERS.register(bus);
    }
}
