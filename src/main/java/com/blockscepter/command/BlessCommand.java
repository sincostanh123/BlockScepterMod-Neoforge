package com.blockscepter.command;

import com.blockscepter.scepter.ScepterFunc.functions.TotemOfUndyingFunc;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.LongArgumentType;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

public class BlessCommand {
    public static final SimpleCommandExceptionType GET_FAILED_EXCEPTION =
            new SimpleCommandExceptionType(Component.translatable("commands.bless.get.failed"));

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher){

        dispatcher.register(
                Commands.literal("bless")
                        .requires(source ->source.hasPermission(2))
                        .then(
                                Commands.argument("target", EntityArgument.player())
                                        .then(
                                                Commands.literal("set")
                                                        .then(
                                                                Commands.argument("duration", LongArgumentType.longArg(0))
                                                                        .executes(context -> executeSet(
                                                                                context.getSource(),
                                                                                EntityArgument.getPlayer(context,"target"),
                                                                                LongArgumentType.getLong(context,"duration")
                                                                        ))
                                                        )
                                        )
                                        .then(
                                                Commands.literal("remove")
                                                        .executes(context ->
                                                                executeRemove(
                                                                    context.getSource(),
                                                                    EntityArgument.getPlayer(context,"target")
                                                                )
                                                        )
                                        )
                                        .then(
                                                Commands.literal("get")
                                                        .executes(context -> executeGet(
                                                                context.getSource(),
                                                                EntityArgument.getPlayer(context,"target")
                                                        ))
                                        )
                        )
        );

    }

    public static int executeSet(CommandSourceStack source, ServerPlayer player, Long duration){
        TotemOfUndyingFunc.BlessedPlayerManager.setPlayer(player,duration*20);
        source.sendSuccess(()->Component.translatable("commands.bless.set.success",player.getName(),duration),true);
        return 1;
    }

    public static int executeRemove(CommandSourceStack source, ServerPlayer player){
        TotemOfUndyingFunc.BlessedPlayerManager.removePlayer(player);
        source.sendSuccess(()->Component.translatable("commands.bless.remove.success",player.getName()),true);
        return 1;
    }

    public static int executeGet(CommandSourceStack source, ServerPlayer player) throws CommandSyntaxException {
        int result;
        long duration = TotemOfUndyingFunc.BlessedPlayerManager.getPlayer(player);
        if(duration>=0){
            source.sendSuccess(()->Component.translatable("commands.bless.get.success",player.getName(),duration*0.05),true);
            result=1;
        } else {
            result=0;
            throw GET_FAILED_EXCEPTION.create();
        }
        return result;
    }
}
