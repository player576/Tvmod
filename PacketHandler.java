package com.tvmod.network;

import com.tvmod.TVMod;
import com.tvmod.network.packets.*;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.network.NetworkRegistry;
import net.minecraftforge.fml.network.simple.SimpleChannel;

public class PacketHandler {

    private static final String PROTOCOL = "1";
    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(TVMod.MOD_ID, "main"),
            () -> PROTOCOL,
            PROTOCOL::equals,
            PROTOCOL::equals
    );

    private static int id = 0;

    public static void register() {
        CHANNEL.registerMessage(id++, PacketTVCommand.class,
                PacketTVCommand::encode, PacketTVCommand::decode, PacketTVCommand::handle);
        CHANNEL.registerMessage(id++, PacketSetImages.class,
                PacketSetImages::encode, PacketSetImages::decode, PacketSetImages::handle);
        CHANNEL.registerMessage(id++, PacketSetTVName.class,
                PacketSetTVName::encode, PacketSetTVName::decode, PacketSetTVName::handle);
        CHANNEL.registerMessage(id++, PacketSyncTV.class,
                PacketSyncTV::encode, PacketSyncTV::decode, PacketSyncTV::handle);
    }

    public static void sendToServer(Object packet) {
        CHANNEL.sendToServer(packet);
    }
}
