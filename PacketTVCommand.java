package com.tvmod.network.packets;

import com.tvmod.TVMod;
import com.tvmod.tileentity.TVTileEntity;
import net.minecraft.network.PacketBuffer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.server.ServerWorld;
import net.minecraftforge.fml.network.NetworkEvent;

import java.util.function.Supplier;

public class PacketTVCommand {

    public final String tvName;
    public final String command; // "on", "dale", "off"

    public PacketTVCommand(String tvName, String command) {
        this.tvName = tvName;
        this.command = command;
    }

    public static void encode(PacketTVCommand pkt, PacketBuffer buf) {
        buf.writeUtf(pkt.tvName);
        buf.writeUtf(pkt.command);
    }

    public static PacketTVCommand decode(PacketBuffer buf) {
        return new PacketTVCommand(buf.readUtf(32), buf.readUtf(10));
    }

    public static void handle(PacketTVCommand pkt, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            net.minecraft.entity.player.ServerPlayerEntity player = ctx.get().getSender();
            if (player == null) return;
            ServerWorld world = player.getLevel();
            processCommand(world, pkt.tvName, pkt.command);
        });
        ctx.get().setPacketHandled(true);
    }

    public static void processCommand(ServerWorld world, String tvName, String command) {
        // Find all TV TileEntities in loaded chunks with matching name
        for (TileEntity te : world.loadedTileEntityList) {
            if (te instanceof TVTileEntity) {
                TVTileEntity tv = (TVTileEntity) te;
                if (tv.getName().equalsIgnoreCase(tvName)) {
                    switch (command.toLowerCase()) {
                        case "on":
                            tv.setOn(true);
                            break;
                        case "off":
                            tv.setOn(false);
                            break;
                        case "dale":
                            if (tv.isSlideshowMode()) tv.nextImage();
                            break;
                    }
                    // Sync to clients
                    world.sendBlockUpdated(te.getBlockPos(),
                            world.getBlockState(te.getBlockPos()),
                            world.getBlockState(te.getBlockPos()), 3);
                }
            }
        }
    }
}
