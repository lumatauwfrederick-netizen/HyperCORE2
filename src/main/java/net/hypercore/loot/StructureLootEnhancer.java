package net.hypercore.loot;

import net.hypercore.config.HyperCoreConfig;
import net.minecraft.init.Items;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.storage.loot.LootEntryItem;
import net.minecraft.world.storage.loot.LootPool;
import net.minecraft.world.storage.loot.RandomValueRange;
import net.minecraft.world.storage.loot.conditions.LootCondition;
import net.minecraft.world.storage.loot.functions.EnchantWithLevels;
import net.minecraft.world.storage.loot.functions.LootFunction;
import net.minecraft.world.storage.loot.functions.SetCount;
import net.minecraftforge.event.LootTableLoadEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

public class StructureLootEnhancer {

    private static final Set<String> TARGET_STRUCTURES = new HashSet<>(Arrays.asList(
        "minecraft:chests/simple_dungeon",
        "minecraft:chests/abandoned_mineshaft",
        "minecraft:chests/desert_pyramid",
        "minecraft:chests/jungle_temple",
        "minecraft:chests/stronghold_library",
        "minecraft:chests/stronghold_corridor",
        "minecraft:chests/nether_bridge",
        "minecraft:chests/end_city_treasure",
        "minecraft:chests/village_blacksmith",
        "minecraft:chests/woodland_mansion"
    ));

    @SubscribeEvent
    public void onLootTableLoad(LootTableLoadEvent event) {
        if (!HyperCoreConfig.worldLoot.enableEnhancedStructureLoot) {
            return;
        }
        ResourceLocation name = event.getName();
        if (name == null || !TARGET_STRUCTURES.contains(name.toString())) {
            return;
        }

        LootEntryItem emeralds = new LootEntryItem(
            Items.EMERALD, 15, 0,
            new LootFunction[]{new SetCount(new LootCondition[0], new RandomValueRange(2, 6))},
            new LootCondition[0], "hypercore:bonus_emeralds"
        );
        LootEntryItem diamonds = new LootEntryItem(
            Items.DIAMOND, 8, 0,
            new LootFunction[]{new SetCount(new LootCondition[0], new RandomValueRange(1, 3))},
            new LootCondition[0], "hypercore:bonus_diamonds"
        );
        LootEntryItem goldenApple = new LootEntryItem(
            Items.GOLDEN_APPLE, 10, 0,
            new LootFunction[]{new SetCount(new LootCondition[0], new RandomValueRange(1, 2))},
            new LootCondition[0], "hypercore:bonus_gapple"
        );
        LootEntryItem enchantedBook = new LootEntryItem(
            Items.BOOK, 12, 0,
            new LootFunction[]{new EnchantWithLevels(new LootCondition[0], new RandomValueRange(18, 30), true)},
            new LootCondition[0], "hypercore:bonus_book"
        );

        LootPool bonusPool = new LootPool(
            new LootEntryItem[]{emeralds, diamonds, goldenApple, enchantedBook},
            new LootCondition[0],
            new RandomValueRange(1, 2),
            new RandomValueRange(0, 1),
            "hypercore_structure_bonus"
        );
        event.getTable().addPool(bonusPool);
    }
}
