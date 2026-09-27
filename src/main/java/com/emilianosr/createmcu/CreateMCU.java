package com.emilianosr.createmcu;

import org.slf4j.Logger;
import com.mojang.logging.LogUtils;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;

@Mod(CreateMCU.MODID)
public class CreateMCU {
    public static final String MODID = "create_mcu";
    private static final Logger LOGGER = LogUtils.getLogger();

    public CreateMCU(IEventBus modEventBus) {
        LOGGER.info("Create: Microcontrollers iniciado con exito!");
    }
}