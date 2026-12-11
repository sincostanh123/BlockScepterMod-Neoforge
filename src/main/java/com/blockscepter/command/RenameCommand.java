package com.blockscepter.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;

import java.util.Collection;

public class RenameCommand {
    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(
                Commands.literal("rename")
                        .then(
                                Commands.argument("targets", EntityArgument.entities())
                                        .then(
                                                Commands.argument("name", StringArgumentType.string())
                                                        .executes(context -> {
                                                            Collection<? extends Entity> targets = EntityArgument.getEntities(context,"targets");
                                                            String name = StringArgumentType.getString(context,"name");
                                                            int counter = 0;
                                                            for(Entity entity : targets){
                                                                entity.setCustomName(Component.literal(name));
                                                                counter++;
                                                            }
                                                            context.getSource().sendSystemMessage(Component.translatable("commands.rename.success",counter,name));
                                                            return counter;
                                                        })
                                                        .then(
                                                                Commands.argument("visible", BoolArgumentType.bool())
                                                                        .executes(context -> {
                                                                            Collection<? extends Entity> targets = EntityArgument.getEntities(context,"targets");
                                                                            String name = StringArgumentType.getString(context,"name");
                                                                            int counter = 0;
                                                                            for(Entity entity : targets){
                                                                                entity.setCustomName(Component.literal(name));
                                                                                entity.setCustomNameVisible(BoolArgumentType.getBool(context,"visible"));
                                                                                counter++;
                                                                            }
                                                                            context.getSource().sendSystemMessage(Component.translatable("commands.rename.success",counter,name));
                                                                            return counter;
                                                                        })
                                                        )
                                        )
                        )
        );
    }
}
