package com.blockscepter.command;

import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.coordinates.Vec3Argument;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

public class DistanceCommand {
    public static void register(CommandDispatcher<CommandSourceStack> dispatcher)
    {
        dispatcher.register(
                Commands.literal("distance")
                        .requires(source->source.hasPermission(0))
                        .then(
                                Commands.argument("fromEntity", EntityArgument.entity())
                                        .then(
                                                Commands.argument("toEntity",EntityArgument.entity())
                                                        .executes(context -> {
                                                            Entity from = EntityArgument.getEntity(context,"fromEntity");
                                                            Entity to = EntityArgument.getEntity(context,"toEntity");
                                                            double distance = from.distanceTo(to);
                                                            context.getSource().sendSystemMessage(Component.translatable("commands.distance.success",distance));
                                                            return 1;
                                                        })
                                        )
                                        .then(
                                                Commands.argument("toPos", Vec3Argument.vec3())
                                                        .executes(context -> {
                                                            Entity from = EntityArgument.getEntity(context,"fromEntity");
                                                            Vec3 to = Vec3Argument.getVec3(context,"toPos");
                                                            double distance = from.position().distanceTo(to);
                                                            context.getSource().sendSystemMessage(Component.translatable("commands.distance.success",distance));
                                                            return 1;
                                                        })
                                        )
                        )
                        .then(
                                Commands.argument("fromPos", Vec3Argument.vec3())
                                        .then(
                                                Commands.argument("toEntity",EntityArgument.entity())
                                                        .executes(context -> {
                                                            Vec3 from = Vec3Argument.getVec3(context,"fromPos");
                                                            Entity to = EntityArgument.getEntity(context,"toEntity");
                                                            double distance = from.distanceTo(to.position());
                                                            context.getSource().sendSystemMessage(Component.translatable("commands.distance.success",distance));
                                                            return 1;
                                                        })
                                        )
                                        .then(
                                                Commands.argument("toPos", Vec3Argument.vec3())
                                                        .executes(context -> {
                                                            Vec3 from = Vec3Argument.getVec3(context,"fromPos");
                                                            Vec3 to = Vec3Argument.getVec3(context,"toPos");
                                                            double distance = from.distanceTo(to);
                                                            context.getSource().sendSystemMessage(Component.translatable("commands.distance.success",distance));
                                                            return 1;
                                                        })
                                        )
                        )
        );
    }
}
