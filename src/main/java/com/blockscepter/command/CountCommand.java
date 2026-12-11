package com.blockscepter.command;

import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;

import java.util.Collection;

public class CountCommand {

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher)
    {
        dispatcher.register(
                Commands.literal("count")
                        .requires(source -> source.hasPermission(0))
                        .then(
                                Commands.argument("targets", EntityArgument.entities())
                                        .executes(context -> {
                                            Collection<? extends Entity> targets = EntityArgument.getEntities(context,"targets");
                                            int count = targets.size();
                                            context.getSource().sendSystemMessage(Component.translatable("commands.count.success",count));
                                            return count;
                                        })
                        )
        );
    }

}
