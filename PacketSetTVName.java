package com.tvmod.network.packets;

import com.tvmod.tileentity.PCTileEntity;
import net.minecraft.network.PacketBuffer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraftforge.fml.network.NetworkEvent;

import java.util.function.Supplier;

public class PacketSetTVName {

    public final BlockPos pos;
    public final String tvName;

    public PacketSetTVName(BlockPos pos, String tvName) {
        this.pos = pos;
        this.tvName = tvName;
    }

    public static void encode(PacketSetTVName pkt, PacketBuffer buf) {
        buf.writeBlockPos(pkt.pos);
        buf.writeUtf(pkt.tvName);
    }

    public static PacketSetTVName decode(PacketBuffer buf) {
        return new PacketSetTVName(buf.readBlockPos(), buf.readUtf(32));
    }

    public static void handle(PacketSetTVName pkt, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            net.minecraft.entity.player.ServerPlayerEntity player = ctx.get().getSender();
            if (player == null) return;
            TileEntity te = player.getLevel().getBlockEntity(pkt.pos);
            if (te instanceof PCTileEntity) {
                ((PCTileEntity) te).setLinkedTVName(pkt.tvName);
            }
        });
        ctx.get().setPacketHandled(true);
    }
}
