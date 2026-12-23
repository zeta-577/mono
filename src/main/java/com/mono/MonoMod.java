package com.mono;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Heightmap;

public class MonoMod implements ModInitializer {
    public static final EntityType<Mono> MONO = EntityType.Builder
            .<Mono>of(Mono::new, MobCategory.CREATURE)
            .sized(0.5f, 0.75f).clientTrackingRange(10)
            .build("mono");
    public static final Item BANANA = new Item(new Item.Properties()
            .food(new FoodProperties.Builder().nutrition(4).saturationModifier(0.3f).build()));
    public static final Item HUEVO = new SpawnEggItem(MONO, 0x6b4428, 0xe0b48a, new Item.Properties());

    @Override
    public void onInitialize() {
        Registry.register(BuiltInRegistries.ENTITY_TYPE, id("mono"), MONO);
        Registry.register(BuiltInRegistries.ITEM, id("banana"), BANANA);
        Registry.register(BuiltInRegistries.ITEM, id("huevo_mono"), HUEVO);
        FabricDefaultAttributeRegistry.register(MONO, Mono.atributos());

        // Aparece en las selvas
        SpawnPlacements.register(MONO, SpawnPlacementTypes.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Animal::checkAnimalSpawnRules);
        BiomeModifications.addSpawn(BiomeSelectors.tag(BiomeTags.IS_JUNGLE),
                MobCategory.CREATURE, MONO, 40, 1, 3);

        // Las hojas de la selva sueltan bananas
        PlayerBlockBreakEvents.AFTER.register((level, player, pos, state, be) -> {
            if (!level.isClientSide() && !player.isCreative()
                    && state.is(Blocks.JUNGLE_LEAVES) && level.random.nextFloat() < 0.1f) {
                Block.popResource(level, pos, new ItemStack(BANANA));
            }
        });

        // Bajar al mono del hombro
        PayloadTypeRegistry.playC2S().register(BajarMono.TIPO, BajarMono.CODEC);
        ServerPlayNetworking.registerGlobalReceiver(BajarMono.TIPO, (payload, context) -> {
            var player = context.player();
            if (!player.isShiftKeyDown() || !player.getMainHandItem().isEmpty()) return;
            for (Entity e : java.util.List.copyOf(player.getPassengers())) {
                if (e instanceof Mono mono) mono.bajar(player);
            }
        });

        ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.SPAWN_EGGS).register(e -> e.accept(HUEVO));
        ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.FOOD_AND_DRINKS).register(e -> e.accept(BANANA));
    }

    public static ResourceLocation id(String nombre) {
        return ResourceLocation.fromNamespaceAndPath("mono", nombre);
    }
}
