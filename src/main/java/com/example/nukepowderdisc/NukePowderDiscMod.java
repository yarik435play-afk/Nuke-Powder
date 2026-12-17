package com.example.nukepowderdisc;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.fabricmc.fabric.api.loot.v3.LootTableEvents;
import net.minecraft.block.jukebox.JukeboxSong;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
import net.minecraft.loot.LootPool;
import net.minecraft.loot.condition.RandomChanceLootCondition;
import net.minecraft.loot.entry.ItemEntry;
import net.minecraft.loot.provider.number.ConstantLootNumberProvider;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.Identifier;
import net.minecraft.util.Rarity;

public class NukePowderDiscMod implements ModInitializer {
	public static final String MOD_ID = "nukepowderdisc";

	/** Шанс платівки в кожному сундуці Енд-міста (0.075 = 7.5%). */
	public static final float CHEST_CHANCE = 0.075f;

	private static final Identifier END_CITY_CHEST = Identifier.of("minecraft", "chests/end_city_treasure");

	public static final Identifier SOUND_ID = Identifier.of(MOD_ID, "music_disc.nuke_powder");
	public static final SoundEvent NUKE_POWDER_SOUND = SoundEvent.of(SOUND_ID);

	// Має збігатися з data/nukepowderdisc/jukebox_song/nuke_powder.json
	public static final RegistryKey<JukeboxSong> SONG_KEY =
			RegistryKey.of(RegistryKeys.JUKEBOX_SONG, Identifier.of(MOD_ID, "nuke_powder"));

	public static final RegistryKey<Item> DISC_KEY =
			RegistryKey.of(RegistryKeys.ITEM, Identifier.of(MOD_ID, "music_disc_nuke_powder"));

	public static Item DISC;

	@Override
	public void onInitialize() {
		Registry.register(Registries.SOUND_EVENT, SOUND_ID, NUKE_POWDER_SOUND);

		DISC = Registry.register(Registries.ITEM, DISC_KEY, new Item(
				new Item.Settings()
						.registryKey(DISC_KEY)
						.maxCount(1)
						.rarity(Rarity.RARE)
						.jukeboxPlayable(SONG_KEY)
		));

		// Креативне меню: вкладка "Tools & Utilities" (де лежать усі ванільні платівки)
		ItemGroupEvents.modifyEntriesEvent(ItemGroups.TOOLS).register(entries -> entries.add(DISC));

		// Сундуки Енд-міста
		LootTableEvents.MODIFY.register((key, tableBuilder, source, registries) -> {
			if (source.isBuiltin() && END_CITY_CHEST.equals(key.getValue())) {
				tableBuilder.pool(LootPool.builder()
						.rolls(ConstantLootNumberProvider.create(1))
						.conditionally(RandomChanceLootCondition.builder(CHEST_CHANCE))
						.with(ItemEntry.builder(DISC))
						.build());
			}
		});
	}
}
