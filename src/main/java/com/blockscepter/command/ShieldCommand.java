package com.blockscepter.command;

import com.blockscepter.Util;
import com.blockscepter.entity.ModEntityTypes;
import com.blockscepter.entity.type.ShieldEntity;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.FloatArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;

import java.util.Collection;
import java.util.List;

public class ShieldCommand {

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(
                Commands.literal("shield")
                        .then(
                                Commands.literal("add")
                                        .then(
                                                Commands.argument("targets", EntityArgument.entities())
                                                        .then(
                                                                Commands.argument("radius",FloatArgumentType.floatArg(0,20))
                                                                        .then(
                                                                                Commands.argument("lifeTime",IntegerArgumentType.integer(1))
                                                                                        .executes(context -> {
                                                                                            Collection<? extends Entity> targets = EntityArgument.getEntities(context,"targets");
                                                                                            float radius = FloatArgumentType.getFloat(context,"radius");
                                                                                            int tick = IntegerArgumentType.getInteger(context,"lifeTime");
                                                                                            int counter = 0;
                                                                                            for(Entity entity : targets){
                                                                                                if(entity.getType() == ModEntityTypes.SHIELD_ENTITY)continue;
                                                                                                ShieldEntity.spawn(context.getSource().getLevel(),entity,radius,tick);
                                                                                                counter++;
                                                                                            }
                                                                                            context.getSource().sendSystemMessage(Component.translatable("commands.shield.add.success",counter,tick));
                                                                                            return counter;
                                                                                        })
                                                                        )
                                                        )
                                        )
                        )
                        .then(
                                Commands.literal("remove")
                                        .then(
                                                Commands.argument("targets", EntityArgument.entities())
                                                        .executes(context -> {
                                                            Collection<? extends Entity> targets = EntityArgument.getEntities(context,"targets");
                                                            int counter = 0;
                                                            for(Entity entity : targets){
                                                                if(entity.getType() == ModEntityTypes.SHIELD_ENTITY)continue;
                                                                List<Entity> shields = Util.getNearEntitiesInCube(entity,2,entity1 -> entity1 instanceof ShieldEntity shield && shield.getOwnerID().equals(entity.getUUID()));
                                                                if(!shields.isEmpty()){
                                                                    for(Entity entity1 : shields){
                                                                        entity1.discard();
                                                                    }
                                                                    counter++;
                                                                }
                                                            }
                                                            context.getSource().sendSystemMessage(Component.translatable("commands.shield.remove.success",counter));
                                                            return counter;
                                                        })
                                        )
                        )

        );
    }

}
