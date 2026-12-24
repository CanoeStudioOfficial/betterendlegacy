package mod.beethoven92.betterendforge.common.init;

import java.util.HashSet;
import java.util.Random;
import java.util.Set;

import com.google.gson.JsonArray;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonSerializationContext;

import mod.beethoven92.betterendforge.BetterEnd;
import net.minecraft.entity.Entity;
import net.minecraft.util.JsonUtils;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.storage.loot.LootContext;
import net.minecraft.world.storage.loot.LootEntry;
import net.minecraft.world.storage.loot.LootEntryTable;
import net.minecraft.world.storage.loot.LootPool;
import net.minecraft.world.storage.loot.LootTable;
import net.minecraft.world.storage.loot.LootTableList;
import net.minecraft.world.storage.loot.RandomValueRange;
import net.minecraft.world.storage.loot.conditions.LootCondition;
import net.minecraft.world.storage.loot.conditions.LootConditionManager;
import net.minecraftforge.event.LootTableLoadEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.registry.ForgeRegistries;

@Mod.EventBusSubscriber(modid = BetterEnd.MOD_ID)
public class ModLootTables
{
	public static final ResourceLocation CHESTS_BIOME = rl("chests/biome");
	public static final ResourceLocation CHESTS_COMMON = rl("chests/common");
	public static final ResourceLocation CHESTS_CHORUS_FOREST = rl("chests/chorus_forest");
	public static final ResourceLocation CHESTS_FOGGY_MUSHROOMLAND = rl("chests/foggy_mushroomland");
	public static final ResourceLocation CHESTS_LANTERN_WOODS = rl("chests/lantern_woods");
	public static final ResourceLocation CHESTS_SHADOW_FOREST = rl("chests/shadow_forest");
	public static final ResourceLocation CHESTS_UMBRELLA_JUNGLE = rl("chests/umbrella_jungle");
	public static final ResourceLocation CHESTS_END_CITY_EXTRA = rl("chests/end_city_extra");
	public static final ResourceLocation CHESTS_END_VILLAGE_LOOT = rl("chests/end_village_loot");
	public static final ResourceLocation CHESTS_END_VILLAGE_TEMPLATE_LOOT = rl("chests/end_village_template_loot");
	public static final ResourceLocation CHESTS_END_VILLAGE_BONUS_LOOT = rl("chests/end_village_bonus_loot");

	public static final ResourceLocation GAMEPLAY_FISHING_FISH = rl("gameplay/fishing/fish");
	public static final ResourceLocation GAMEPLAY_FISHING_JUNK = rl("gameplay/fishing/junk");
	public static final ResourceLocation GAMEPLAY_FISHING_TREASURE = rl("gameplay/fishing/treasure");

	private static final ResourceLocation[] MOD_LOOT_TABLES = new ResourceLocation[] {
			CHESTS_BIOME,
			CHESTS_COMMON,
			CHESTS_CHORUS_FOREST,
			CHESTS_FOGGY_MUSHROOMLAND,
			CHESTS_LANTERN_WOODS,
			CHESTS_SHADOW_FOREST,
			CHESTS_UMBRELLA_JUNGLE,
			CHESTS_END_CITY_EXTRA,
			CHESTS_END_VILLAGE_LOOT,
			CHESTS_END_VILLAGE_TEMPLATE_LOOT,
			CHESTS_END_VILLAGE_BONUS_LOOT,
			GAMEPLAY_FISHING_FISH,
			GAMEPLAY_FISHING_JUNK,
			GAMEPLAY_FISHING_TREASURE
	};

	public static void init()
	{
		LootConditionManager.registerCondition(new BiomeCondition.Serializer());
		LootConditionManager.registerCondition(new DimensionCondition.Serializer());
		for (ResourceLocation table : MOD_LOOT_TABLES)
		{
			LootTableList.register(table);
		}
	}

	@SubscribeEvent
	public static void onLootTableLoad(LootTableLoadEvent event)
	{
		if (event.getName().equals(LootTableList.CHESTS_END_CITY_TREASURE))
		{
			LootTable table = event.getTable();
			if (table != null && table.getPool("betterendforge_end_city_extra") == null)
			{
				LootEntry entry = new LootEntryTable(CHESTS_END_CITY_EXTRA, 1, 0, new LootCondition[0],
						"betterendforge:end_city_extra");
				LootPool pool = new LootPool(new LootEntry[] { entry }, new LootCondition[0],
						new RandomValueRange(1.0F, 1.0F), new RandomValueRange(0.0F, 0.0F),
						"betterendforge_end_city_extra");
				table.addPool(pool);
			}
		}
		else if (event.getName().equals(LootTableList.GAMEPLAY_FISHING))
		{
			LootTable table = event.getTable();
			if (table != null && table.getPool("betterendforge_end_fishing") == null)
			{
				LootCondition[] notInEnd = new LootCondition[] { new DimensionCondition(false) };
				LootCondition[] inEnd = new LootCondition[] { new DimensionCondition(true) };

				LootPool vanillaPool = new LootPool(new LootEntry[] {
						new LootEntryTable(LootTableList.GAMEPLAY_FISHING_JUNK, 10, -2, new LootCondition[0],
								"minecraft:gameplay/fishing/junk"),
						new LootEntryTable(LootTableList.GAMEPLAY_FISHING_TREASURE, 5, 2, new LootCondition[0],
								"minecraft:gameplay/fishing/treasure"),
						new LootEntryTable(LootTableList.GAMEPLAY_FISHING_FISH, 85, -1, new LootCondition[0],
								"minecraft:gameplay/fishing/fish")
				}, notInEnd, new RandomValueRange(1.0F, 1.0F), new RandomValueRange(0.0F, 0.0F), "main");

				LootPool endPool = new LootPool(new LootEntry[] {
						new LootEntryTable(GAMEPLAY_FISHING_JUNK, 10, -2, new LootCondition[0],
								"betterendforge:gameplay/fishing/junk"),
						new LootEntryTable(GAMEPLAY_FISHING_TREASURE, 5, 2, new LootCondition[0],
								"betterendforge:gameplay/fishing/treasure"),
						new LootEntryTable(GAMEPLAY_FISHING_FISH, 85, -1, new LootCondition[0],
								"betterendforge:gameplay/fishing/fish")
				}, inEnd, new RandomValueRange(1.0F, 1.0F), new RandomValueRange(0.0F, 0.0F),
						"betterendforge_end_fishing");

				event.setTable(new LootTable(new LootPool[] { vanillaPool, endPool }));
			}
		}
	}

	private static ResourceLocation rl(String path)
	{
		return new ResourceLocation(BetterEnd.MOD_ID, path);
	}

	/**
	 * 1.12 的 LootContext 没有方块坐标，这里使用打开容器/钓鱼的玩家位置判断生物群系。
	 */
	public static class BiomeCondition implements LootCondition
	{
		private final Set<ResourceLocation> biomes;

		public BiomeCondition(Set<ResourceLocation> biomes)
		{
			this.biomes = biomes;
		}

		@Override
		public boolean testCondition(Random rand, LootContext context)
		{
			Entity entity = context.getKillerPlayer();
			if (entity == null)
			{
				entity = context.getLootedEntity();
			}
			if (entity == null)
			{
				entity = context.getKiller();
			}
			if (entity == null)
			{
				return false;
			}
			Biome biome = context.getWorld().getBiome(entity.getPosition());
			ResourceLocation id = ForgeRegistries.BIOMES.getKey(biome);
			return id != null && this.biomes.contains(id);
		}

		public static class Serializer extends LootCondition.Serializer<BiomeCondition>
		{
			public Serializer()
			{
				super(new ResourceLocation(BetterEnd.MOD_ID, "biome"), BiomeCondition.class);
			}

			@Override
			public void serialize(JsonObject json, BiomeCondition value, JsonSerializationContext context)
			{
				JsonArray array = new JsonArray();
				for (ResourceLocation biome : value.biomes)
				{
					array.add(biome.toString());
				}
				json.add("biomes", array);
			}

			@Override
			public BiomeCondition deserialize(JsonObject json, JsonDeserializationContext context)
			{
				JsonArray array = JsonUtils.getJsonArray(json, "biomes");
				Set<ResourceLocation> biomes = new HashSet<>();
				for (JsonElement element : array)
				{
					biomes.add(new ResourceLocation(element.getAsString()));
				}
				return new BiomeCondition(biomes);
			}
		}
	}

	public static class DimensionCondition implements LootCondition
	{
		private final boolean inEnd;

		public DimensionCondition(boolean inEnd)
		{
			this.inEnd = inEnd;
		}

		@Override
		public boolean testCondition(Random rand, LootContext context)
		{
			boolean end = context.getWorld().provider.getDimension() == 1;
			return this.inEnd == end;
		}

		public static class Serializer extends LootCondition.Serializer<DimensionCondition>
		{
			public Serializer()
			{
				super(new ResourceLocation(BetterEnd.MOD_ID, "in_end"), DimensionCondition.class);
			}

			@Override
			public void serialize(JsonObject json, DimensionCondition value, JsonSerializationContext context)
			{
				json.addProperty("in_end", value.inEnd);
			}

			@Override
			public DimensionCondition deserialize(JsonObject json, JsonDeserializationContext context)
			{
				return new DimensionCondition(JsonUtils.getBoolean(json, "in_end", true));
			}
		}
	}
}
