package com.tvmod.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.tvmod.network.packets.PacketTVCommand;
import net.minecraft.command.CommandSource;
import net.minecraft.command.Commands;
import net.minecraft.world.server.ServerWorld;

public class TVCommands {

    public static void register(CommandDispatcher<CommandSource> dispatcher) {

        dispatcher.register(
            Commands.literal("tv")
                .then(Commands.argument("name", StringArgumentType.word())
                    .then(Commands.literal("on")
                        .executes(ctx -> {
                            String name = StringArgumentType.getString(ctx, "name");
                            execute(ctx.getSource(), name, "on");
                            return 1;
                        }))
                    .then(Commands.literal("off")
                        .executes(ctx -> {
                            String name = StringArgumentType.getString(ctx, "name");
                            execute(ctx.getSource(), name, "off");
                            return 1;
                        }))
                    .then(Commands.literal("dale")
                        .executes(ctx -> {
                            String name = StringArgumentType.getString(ctx, "name");
                            execute(ctx.getSource(), name, "dale");
                            return 1;
                        }))
                )
        );

        // Also register // prefix style via a slash workaround using "tv" alias
        // Note: Minecraft commands start with "/", so "//name on" would be "/tv name on"
        // The mod uses "/tv <name> on|off|dale" as the canonical form.
    }

    private static void execute(CommandSource source, String tvName, String command) {
        ServerWorld world = (ServerWorld) source.getLevel();
        PacketTVCommand.processCommand(world, tvName, command);

        String msg = switch (command) {
            case "on" -> "§aТелевизор §e" + tvName + " §aвключён.";
            case "off" -> "§cТелевизор §e" + tvName + " §cвыключен.";
            case "dale" -> "§bСлайд-шоу §e" + tvName + " §b→ следующий кадр.";
            default -> "§7Готово.";
        };
        source.sendSuccess(new net.minecraft.util.text.StringTextComponent(msg), false);
    }
}
