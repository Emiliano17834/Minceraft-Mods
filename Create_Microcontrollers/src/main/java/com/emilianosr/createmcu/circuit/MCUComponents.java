package com.emilianosr.createmcu.circuit;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.patryk3211.powergrid.circuits.components.Component;

import java.util.function.Supplier;

public class MCUComponents {
    public static final String MODID = "create_mcu";

    // 1. Registro del componente lógico para Power Grid
    public static final ResourceKey<Registry<Component>> REGISTRY_KEY =
            ResourceKey.createRegistryKey(ResourceLocation.fromNamespaceAndPath("powergrid", "circuit_components"));

    public static final DeferredRegister<Component> COMPONENTS =
            DeferredRegister.create(REGISTRY_KEY, MODID);

    public static final Supplier<Timer555Component> TIMER_555 = COMPONENTS.register(
            "timer_555",
            () -> new Timer555Component(Timer555Component.createFootprint())
    );

    // 2. Registro del ítem físico para el inventario de Minecraft
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(MODID);

    public static final DeferredItem<Item> TIMER_555_ITEM = ITEMS.registerSimpleItem(
            "timer_555",
            new Item.Properties()
    );

    public static void register(IEventBus eventBus) {
        COMPONENTS.register(eventBus);
        ITEMS.register(eventBus);
    }
}