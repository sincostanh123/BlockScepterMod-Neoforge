package com.blockscepter.command;

import com.blockscepter.BlockScepter;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

public class ModCommands {
    public static void register(RegisterCommandsEvent event){
        CountCommand.register(event.getDispatcher());
        DistanceCommand.register(event.getDispatcher());
        ShieldCommand.register(event.getDispatcher());
        RenameCommand.register(event.getDispatcher());

        BlockScepter.LOGGER.info("Mod Commands Registered.");
    }
}
