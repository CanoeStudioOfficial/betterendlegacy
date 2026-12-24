package mod.beethoven92.betterendforge.data;

import java.util.ArrayList;
import java.util.function.Consumer;
import mod.beethoven92.betterendforge.BetterEnd;
import mod.beethoven92.betterendforge.common.block.material.ColoredMaterial;
import mod.beethoven92.betterendforge.common.block.material.MetalMaterial;
import mod.beethoven92.betterendforge.common.block.material.StoneMaterial;
import mod.beethoven92.betterendforge.common.block.material.WoodenMaterial;
import mod.beethoven92.betterendforge.common.init.ModBlocks;
import mod.beethoven92.betterendforge.common.init.ModItems;
import mod.beethoven92.betterendforge.common.init.ModTags;
import mod.beethoven92.betterendforge.common.integration.BackportCompat;
import mod.beethoven92.betterendforge.common.recipes.AnvilSmithingRecipe;
import mod.beethoven92.betterendforge.common.util.Pair;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.init.PotionTypes;
import net.minecraft.item.*;
import net.minecraft.item.crafting.Ingredient;
import net.minecraft.potion.PotionUtils;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.registry.ForgeRegistries;
import net.minecraftforge.fml.common.registry.GameRegistry;

public class ModRecipes
{

	private static ResourceLocation rl(String s) {
		return new ResourceLocation(BetterEnd.MOD_ID, s);
	}

	public static class ShapedRecipeBuilder{
		ItemStack res;

		ArrayList<Pair<Character, Object>> keys = new ArrayList<>();
		ArrayList<String> lines = new ArrayList<>();

		String group = null;
		public static ShapedRecipeBuilder shapedRecipe(Block res, int count){
			ShapedRecipeBuilder recipeBuilder = new ShapedRecipeBuilder();
			recipeBuilder.res = new ItemStack(res, count, 0);
			return recipeBuilder;
		}

		public static ShapedRecipeBuilder shapedRecipe(Block res){
			return shapedRecipe(res, 1);
		}

		public static ShapedRecipeBuilder shapedRecipe(Item res, int count){
			ShapedRecipeBuilder recipeBuilder = new ShapedRecipeBuilder();
			recipeBuilder.res = new ItemStack(res, count, 0);
			return recipeBuilder;
		}

		public static ShapedRecipeBuilder shapedRecipe(Item res){
			return shapedRecipe(res, 1);
		}

		public ShapedRecipeBuilder key(Character cha, Object val){
			keys.add(new Pair<>(cha, val));
			return this;
		}

		public ShapedRecipeBuilder patternLine(String line){
			lines.add(line);
			return this;
		}

		public ShapedRecipeBuilder setGroup(String group){
			this.group = group;
			return this;
		}

		public ShapedRecipeBuilder addCriterion(String str, Object dummy){
			return this;
		}

		public void build(Object dummy){
			ResourceLocation resourcelocation = ForgeRegistries.ITEMS.getKey(res.getItem());
			build(dummy, resourcelocation);
		}

		public void build(Object dummy, ResourceLocation name){
			Object[] components = new Object[lines.size()+keys.size()*2];
			for(int i=0;i<lines.size();i++){
				components[i]=lines.get(i);
			}
			for(int i = 0;i<keys.size();i++){
				components[lines.size()+2*i]=keys.get(i).first;
				components[lines.size()+2*i+1]=keys.get(i).second;
			}
			if(group==null){
				GameRegistry.addShapedRecipe(name, null, res, components);
			}else{
				GameRegistry.addShapedRecipe(name, new ResourceLocation(group), res, components);
			}
		}
	}

	public static class ShapelessRecipeBuilder{
		ItemStack res;

		ArrayList<Ingredient> ingrs = new ArrayList<>();

		String group;
		public static ShapelessRecipeBuilder shapelessRecipe(Block res, int count){
			ShapelessRecipeBuilder recipeBuilder = new ShapelessRecipeBuilder();
			recipeBuilder.res = new ItemStack(res, count, 0);
			return recipeBuilder;
		}

		public static ShapelessRecipeBuilder shapelessRecipe(Block res){
			return shapelessRecipe(res, 1);
		}

		public static ShapelessRecipeBuilder shapelessRecipe(Item res, int count){
			ShapelessRecipeBuilder recipeBuilder = new ShapelessRecipeBuilder();
			recipeBuilder.res = new ItemStack(res, count, 0);
			return recipeBuilder;
		}

		public static ShapelessRecipeBuilder shapelessRecipe(ItemStack res){
			ShapelessRecipeBuilder recipeBuilder = new ShapelessRecipeBuilder();
			recipeBuilder.res = res;
			return recipeBuilder;
		}

		public static ShapelessRecipeBuilder shapelessRecipe(Item res){
			return shapelessRecipe(res, 1);
		}

		public ShapelessRecipeBuilder addIngredient(Item val){
			ingrs.add(Ingredient.fromItem(val));
			return this;
		}

		public ShapelessRecipeBuilder addIngredient(Block val){
			ingrs.add(Ingredient.fromItem(ItemBlock.getItemFromBlock(val)));
			return this;
		}

		public ShapelessRecipeBuilder addIngredient(ItemStack val){
			ingrs.add(Ingredient.fromStacks(val));
			return this;
		}

		public ShapelessRecipeBuilder setGroup(String group){
			this.group = group;
			return this;
		}

		public ShapelessRecipeBuilder addCriterion(String str, Object dummy){
			return this;
		}

		public void build(Object dummy){
			ResourceLocation resourcelocation = ForgeRegistries.ITEMS.getKey(res.getItem());
			build(dummy, resourcelocation);
		}

		public void build(Object dummy, ResourceLocation name){
			if(group==null){
				GameRegistry.addShapelessRecipe(name, null, res, ingrs.toArray(new Ingredient[0]));
			}else{
				GameRegistry.addShapelessRecipe(name, new ResourceLocation(group), res, ingrs.toArray(new Ingredient[0]));
			}

		}
	}

	public static Object hasItem(Object dummy){
		return null;
	}

	private static Object retroChain(){
		Item chain = BackportCompat.item("iron_chain", "chain");
		return chain != null ? chain : Blocks.IRON_BARS;
	}

	public static void registerRecipes()
	{
		Object consumer = null;
		// BLOCKS
	    ShapedRecipeBuilder.shapedRecipe(ModBlocks.ENDER_BLOCK).key('#', Items.ENDER_PEARL).patternLine("##").patternLine("##").addCriterion("has_ender_pearl", hasItem(Items.ENDER_PEARL)).build(consumer);
	    ShapelessRecipeBuilder.shapelessRecipe(Items.ENDER_PEARL, 4).addIngredient(ModBlocks.ENDER_BLOCK).addCriterion("has_ender_block", hasItem(ModBlocks.ENDER_BLOCK)).build(consumer, rl("ender_pearl_from_ender_block"));

	    ShapedRecipeBuilder.shapedRecipe(ModBlocks.HYDRALUX_PETAL_BLOCK).key('#', ModItems.HYDRALUX_PETAL).patternLine("##").patternLine("##").addCriterion("has_hydralux_petal", hasItem(ModItems.HYDRALUX_PETAL)).build(consumer);

	    ShapedRecipeBuilder.shapedRecipe(ModBlocks.AMBER_BLOCK).key('#', ModItems.AMBER_GEM).patternLine("##").patternLine("##").addCriterion("has_amber_gem", hasItem(ModItems.AMBER_GEM)).build(consumer);
	    ShapelessRecipeBuilder.shapelessRecipe(ModItems.AMBER_GEM, 4).addIngredient(ModBlocks.AMBER_BLOCK).addCriterion("has_amber_block", hasItem(ModBlocks.AMBER_BLOCK)).build(consumer, rl("amber_gem_from_amber_block"));

	    ShapedRecipeBuilder.shapedRecipe(ModBlocks.AURORA_CRYSTAL).key('#', ModItems.CRYSTAL_SHARDS).patternLine("##").patternLine("##").addCriterion("has_crystal_shard", hasItem(ModItems.CRYSTAL_SHARDS)).build(consumer);

	    ShapedRecipeBuilder.shapedRecipe(ModBlocks.END_LOTUS.log).key('#', ModBlocks.END_LOTUS_STEM).patternLine("##").patternLine("##").addCriterion("has_end_lotus_stem", hasItem(ModBlocks.END_LOTUS_STEM)).build(consumer, rl("end_lotus_log_from_stem"));

	    ShapedRecipeBuilder.shapedRecipe(ModBlocks.END_STONE_FURNACE).key('#', Blocks.END_STONE).patternLine("###").patternLine("# #").patternLine("###").setGroup("end_stone_furnaces").addCriterion("has_end_stone", hasItem(Blocks.END_STONE)).build(consumer);

	    ShapedRecipeBuilder.shapedRecipe(ModBlocks.CHARCOAL_BLOCK_ITEM).key('#', new ItemStack(Items.COAL, 1, 1)).patternLine("###").patternLine("###").patternLine("###").addCriterion("has_charcoal", hasItem(Items.COAL)).build(consumer, rl("charcoal_block"));
	    ShapelessRecipeBuilder.shapelessRecipe(new ItemStack(Items.COAL, 9, 1)).addIngredient(ModBlocks.CHARCOAL_BLOCK_ITEM).addCriterion("has_charcoal_block", hasItem(ModBlocks.CHARCOAL_BLOCK_ITEM)).build(consumer, rl("charcoal_from_block"));

	    ShapedRecipeBuilder.shapedRecipe(ModBlocks.END_STONE_SMELTER).key('#', Blocks.END_BRICKS).key('V', Blocks.FURNACE).key('T', ModBlocks.THALLASIUM.ingot).patternLine("T#T").patternLine("V V").patternLine("T#T").addCriterion("has_end_stone_bricks", hasItem(Blocks.END_BRICKS)).build(consumer);

	    ShapedRecipeBuilder.shapedRecipe(ModBlocks.RESPAWN_OBELISK).key('C', ModBlocks.AURORA_CRYSTAL).key('S', ModItems.ETERNAL_CRYSTAL).key('A', ModBlocks.AMBER_BLOCK).patternLine("CSC").patternLine("CSC").patternLine("AAA").addCriterion("has_amber_block", hasItem(ModBlocks.AMBER_BLOCK)).build(consumer);

	    ShapedRecipeBuilder.shapedRecipe(ModBlocks.DENSE_EMERALD_ICE).key('#', ModBlocks.EMERALD_ICE).patternLine("##").patternLine("##").addCriterion("has_emerald_ice", hasItem(ModBlocks.EMERALD_ICE)).build(consumer);
	    ShapedRecipeBuilder.shapedRecipe(ModBlocks.ANCIENT_EMERALD_ICE).key('#', ModBlocks.DENSE_EMERALD_ICE).patternLine("###").patternLine("###").patternLine("###").addCriterion("has_dense_emerald_ice", hasItem(ModBlocks.DENSE_EMERALD_ICE)).build(consumer);

	    ShapedRecipeBuilder.shapedRecipe(ModBlocks.IRON_BULB_LANTERN).key('C', Blocks.IRON_BARS).key('I', Items.IRON_INGOT).key('#', ModItems.GLOWING_BULB).patternLine("C").patternLine("I").patternLine("#").addCriterion("has_glowing_bulb", hasItem(ModItems.GLOWING_BULB)).build(consumer);

	    ShapedRecipeBuilder.shapedRecipe(ModBlocks.IRON_CHANDELIER).key('I', ModItems.LUMECORN_ROD).key('#', Items.IRON_INGOT).patternLine("I#I").patternLine(" # ").setGroup("end_metal_chandelier").addCriterion("has_iron_ingot", hasItem(Items.IRON_INGOT)).build(consumer);
	    ShapedRecipeBuilder.shapedRecipe(ModBlocks.GOLD_CHANDELIER).key('I', ModItems.LUMECORN_ROD).key('#', Items.GOLD_INGOT).patternLine("I#I").patternLine(" # ").setGroup("end_metal_chandelier").addCriterion("has_gold_ingot", hasItem(Items.GOLD_INGOT)).build(consumer);

	    ShapedRecipeBuilder.shapedRecipe(ModBlocks.MISSING_TILE, 4).key('#', ModBlocks.VIOLECITE.stone).key('P', Blocks.PURPUR_BLOCK).patternLine("#P").patternLine("P#").addCriterion("has_violecite", hasItem(ModBlocks.VIOLECITE.stone)).build(consumer);

	    // END STONE VARIANTS
	    ShapedRecipeBuilder.shapedRecipe(ModBlocks.END_STONE_STAIRS, 4).key('#', Blocks.END_STONE).patternLine("#  ").patternLine("## ").patternLine("###").setGroup("stairs").addCriterion("has_end_stone", hasItem(Blocks.END_STONE)).build(consumer);
	    ShapedRecipeBuilder.shapedRecipe(ModBlocks.END_STONE_SLAB, 6).key('#', Blocks.END_STONE).patternLine("###").setGroup("slab").addCriterion("has_end_stone", hasItem(Blocks.END_STONE)).build(consumer);
	    ShapedRecipeBuilder.shapedRecipe(ModBlocks.END_STONE_WALL, 6).key('#', Blocks.END_STONE).patternLine("###").patternLine("###").setGroup("wall").addCriterion("has_end_stone", hasItem(Blocks.END_STONE)).build(consumer);
	    ShapedRecipeBuilder.shapedRecipe(ModBlocks.END_STONE_FLOWER_POT, 3).key('#', Blocks.END_BRICKS).patternLine("# #").patternLine(" # ").setGroup("end_pots").addCriterion("has_end_stone", hasItem(Blocks.END_STONE)).build(consumer);
	    GameRegistry.addSmelting(Blocks.END_BRICKS, new ItemStack(ModBlocks.END_STONE_BRICK_CRACKED, 1, 0), 0.1F);
	    ShapedRecipeBuilder.shapedRecipe(ModBlocks.END_STONE_BRICK_CRACKED_STAIRS, 4).key('#', ModBlocks.END_STONE_BRICK_CRACKED).patternLine("#  ").patternLine("## ").patternLine("###").setGroup("stairs").addCriterion("has_end_stone_brick_cracked", hasItem(ModBlocks.END_STONE_BRICK_CRACKED)).build(consumer);
	    ShapedRecipeBuilder.shapedRecipe(ModBlocks.END_STONE_BRICK_CRACKED_SLAB, 6).key('#', ModBlocks.END_STONE_BRICK_CRACKED).patternLine("###").setGroup("slab").addCriterion("has_end_stone_brick_cracked", hasItem(ModBlocks.END_STONE_BRICK_CRACKED)).build(consumer);
	    ShapedRecipeBuilder.shapedRecipe(ModBlocks.END_STONE_BRICK_CRACKED_WALL, 6).key('#', ModBlocks.END_STONE_BRICK_CRACKED).patternLine("###").patternLine("###").setGroup("wall").addCriterion("has_end_stone_brick_cracked", hasItem(ModBlocks.END_STONE_BRICK_CRACKED)).build(consumer);
	    Block retroMossBlock = BackportCompat.block("moss_block");
	    if (retroMossBlock != null) {
	        ShapelessRecipeBuilder.shapelessRecipe(ModBlocks.END_STONE_BRICK_WEATHERED).addIngredient(Blocks.END_BRICKS).addIngredient(retroMossBlock).setGroup("mossy").addCriterion("has_end_stone_bricks", hasItem(Blocks.END_BRICKS)).build(consumer, rl("end_stone_brick_weathered_from_moss_block"));
	    } else {
	        ShapelessRecipeBuilder.shapelessRecipe(ModBlocks.END_STONE_BRICK_WEATHERED).addIngredient(Blocks.END_BRICKS).addIngredient(ModBlocks.END_MOSS).setGroup("mossy").addCriterion("has_end_stone_bricks", hasItem(Blocks.END_BRICKS)).build(consumer, rl("end_stone_brick_weathered_from_moss"));
	    }
	    ShapedRecipeBuilder.shapedRecipe(ModBlocks.END_STONE_BRICK_WEATHERED_STAIRS, 4).key('#', ModBlocks.END_STONE_BRICK_WEATHERED).patternLine("#  ").patternLine("## ").patternLine("###").setGroup("stairs").addCriterion("has_end_stone_brick_weathered", hasItem(ModBlocks.END_STONE_BRICK_WEATHERED)).build(consumer);
	    ShapedRecipeBuilder.shapedRecipe(ModBlocks.END_STONE_BRICK_WEATHERED_SLAB, 6).key('#', ModBlocks.END_STONE_BRICK_WEATHERED).patternLine("###").setGroup("slab").addCriterion("has_end_stone_brick_weathered", hasItem(ModBlocks.END_STONE_BRICK_WEATHERED)).build(consumer);
	    ShapedRecipeBuilder.shapedRecipe(ModBlocks.END_STONE_BRICK_WEATHERED_WALL, 6).key('#', ModBlocks.END_STONE_BRICK_WEATHERED).patternLine("###").patternLine("###").setGroup("wall").addCriterion("has_end_stone_brick_weathered", hasItem(ModBlocks.END_STONE_BRICK_WEATHERED)).build(consumer);

	    ShapedRecipeBuilder.shapedRecipe(ModBlocks.FILALUX_LANTERN).key('#', ModBlocks.FILALUX).patternLine("###").patternLine("###").patternLine("###").addCriterion("has_filalux", hasItem(ModBlocks.FILALUX)).build(consumer);

	    // DYES
		ShapelessRecipeBuilder.shapelessRecipe(new ItemStack(Items.DYE, 1, EnumDyeColor.BLUE.getDyeDamage())).addIngredient(ModBlocks.BLUE_VINE_SEED).setGroup("blue_dye").addCriterion("has_blue_vine_seed", hasItem(ModBlocks.BLUE_VINE_SEED)).build(consumer, rl("blue_dye_from_blue_vine_seed"));
		ShapelessRecipeBuilder.shapelessRecipe(new ItemStack(Items.DYE, 1, EnumDyeColor.CYAN.getDyeDamage())).addIngredient(ModBlocks.CREEPING_MOSS).setGroup("cyan_dye").addCriterion("has_creeping_moss", hasItem(ModBlocks.CREEPING_MOSS)).build(consumer, rl("cyan_dye_from_creeping_moss"));
		ShapelessRecipeBuilder.shapelessRecipe(new ItemStack(Items.DYE, 1, EnumDyeColor.CYAN.getDyeDamage())).addIngredient(ModBlocks.CYAN_MOSS).setGroup("cyan_dye").addCriterion("has_cyan_moss", hasItem(ModBlocks.CYAN_MOSS)).build(consumer, rl("cyan_dye_from_cyan_moss"));
		ShapelessRecipeBuilder.shapelessRecipe(new ItemStack(Items.DYE, 1, EnumDyeColor.YELLOW.getDyeDamage())).addIngredient(ModBlocks.UMBRELLA_MOSS).setGroup("yellow_dye").addCriterion("has_umbrella_moss", hasItem(ModBlocks.UMBRELLA_MOSS)).build(consumer, rl("yellow_dye_from_umbrella_moss"));
		ShapelessRecipeBuilder.shapelessRecipe(new ItemStack(Items.DYE, 2, EnumDyeColor.YELLOW.getDyeDamage())).addIngredient(ModBlocks.UMBRELLA_MOSS_TALL).setGroup("yellow_dye").addCriterion("has_umbrella_moss_tall", hasItem(ModBlocks.UMBRELLA_MOSS_TALL)).build(consumer, rl("yellow_dye_from_umbrella_moss_tall"));
		ShapelessRecipeBuilder.shapelessRecipe(new ItemStack(Items.DYE, 1, EnumDyeColor.BLACK.getDyeDamage())).addIngredient(ModBlocks.SHADOW_PLANT).setGroup("black_dye").addCriterion("has_shadow_plant", hasItem(ModBlocks.SHADOW_PLANT)).build(consumer, rl("black_dye_from_shadow_plant"));
		ShapelessRecipeBuilder.shapelessRecipe(new ItemStack(Items.DYE, 1, EnumDyeColor.PURPLE.getDyeDamage())).addIngredient(ModBlocks.PURPLE_POLYPORE).setGroup("purple_dye").addCriterion("has_purple_polypore", hasItem(ModBlocks.PURPLE_POLYPORE)).build(consumer, rl("purple_dye_from_purple_polypore"));
		ShapelessRecipeBuilder.shapelessRecipe(new ItemStack(Items.DYE, 1, EnumDyeColor.GRAY.getDyeDamage())).addIngredient(ModBlocks.TAIL_MOSS).setGroup("gray_dye").addCriterion("has_tail_moss", hasItem(ModBlocks.TAIL_MOSS)).build(consumer, rl("gray_dye_from_tail_moss"));
		ShapelessRecipeBuilder.shapelessRecipe(new ItemStack(Items.DYE, 1, EnumDyeColor.MAGENTA.getDyeDamage())).addIngredient(ModBlocks.BUSHY_GRASS).setGroup("magenta_dye").addCriterion("has_bushy_grass", hasItem(ModBlocks.BUSHY_GRASS)).build(consumer, rl("magenta_dye_from_bushy_grass"));
		ShapelessRecipeBuilder.shapelessRecipe(new ItemStack(Items.DYE, 1, EnumDyeColor.PINK.getDyeDamage())).addIngredient(ModBlocks.TWISTED_MOSS).setGroup("pink_dye").addCriterion("has_twisted_moss", hasItem(ModBlocks.TWISTED_MOSS)).build(consumer, rl("pink_dye_from_twisted_moss"));
		ShapelessRecipeBuilder.shapelessRecipe(new ItemStack(Items.DYE, 1, EnumDyeColor.WHITE.getDyeDamage())).addIngredient(ModItems.HYDRALUX_PETAL).setGroup("white_dye").addCriterion("has_hydralux_petal", hasItem(ModItems.HYDRALUX_PETAL)).build(consumer, rl("white_dye_from_hydralux_petal"));
		ShapelessRecipeBuilder.shapelessRecipe(new ItemStack(Items.DYE, 1, EnumDyeColor.PURPLE.getDyeDamage())).addIngredient(ModBlocks.TWISTED_UMBRELLA_MOSS).setGroup("purple_dye").addCriterion("has_twisted_umbrella_moss", hasItem(ModBlocks.TWISTED_UMBRELLA_MOSS)).build(consumer, rl("purple_dye_from_twisted_umbrella_moss"));
		ShapelessRecipeBuilder.shapelessRecipe(new ItemStack(Items.DYE, 1, EnumDyeColor.PURPLE.getDyeDamage())).addIngredient(ModBlocks.TWISTED_UMBRELLA_MOSS_TALL).setGroup("purple_dye").addCriterion("has_twisted_umbrella_moss_tall", hasItem(ModBlocks.TWISTED_UMBRELLA_MOSS_TALL)).build(consumer, rl("purple_dye_from_twisted_umbrella_moss_tall"));

		ShapelessRecipeBuilder.shapelessRecipe(new ItemStack(Items.DYE, 1, EnumDyeColor.RED.getDyeDamage())).addIngredient(ModBlocks.CHARNIA_RED).setGroup("red_dye").addCriterion("has_red_charnia", hasItem(ModBlocks.CHARNIA_RED)).build(consumer, rl("red_dye_from_red_charnia"));
		ShapelessRecipeBuilder.shapelessRecipe(new ItemStack(Items.DYE, 1, EnumDyeColor.PURPLE.getDyeDamage())).addIngredient(ModBlocks.CHARNIA_PURPLE).setGroup("purple_dye").addCriterion("has_purple_charnia", hasItem(ModBlocks.CHARNIA_PURPLE)).build(consumer, rl("purple_dye_from_purple_charnia"));
		ShapelessRecipeBuilder.shapelessRecipe(new ItemStack(Items.DYE, 1, EnumDyeColor.ORANGE.getDyeDamage())).addIngredient(ModBlocks.CHARNIA_ORANGE).setGroup("orange_dye").addCriterion("has_orange_charnia", hasItem(ModBlocks.CHARNIA_ORANGE)).build(consumer, rl("orange_dye_from_orange_charnia"));
		ShapelessRecipeBuilder.shapelessRecipe(new ItemStack(Items.DYE, 1, EnumDyeColor.LIGHT_BLUE.getDyeDamage())).addIngredient(ModBlocks.CHARNIA_LIGHT_BLUE).setGroup("light_blue_dye").addCriterion("has_light_blue_charnia", hasItem(ModBlocks.CHARNIA_LIGHT_BLUE)).build(consumer, rl("light_blue_dye_from_light_blue_charnia"));
		ShapelessRecipeBuilder.shapelessRecipe(new ItemStack(Items.DYE, 1, EnumDyeColor.CYAN.getDyeDamage())).addIngredient(ModBlocks.CHARNIA_CYAN).setGroup("cyan_dye").addCriterion("has_cyan_charnia", hasItem(ModBlocks.CHARNIA_CYAN)).build(consumer, rl("cyan_dye_from_cyan_charnia"));
		ShapelessRecipeBuilder.shapelessRecipe(new ItemStack(Items.DYE, 1, EnumDyeColor.GREEN.getDyeDamage())).addIngredient(ModBlocks.CHARNIA_GREEN).setGroup("green_dye").addCriterion("has_green_charnia", hasItem(ModBlocks.CHARNIA_GREEN)).build(consumer, rl("green_dye_from_green_charnia"));

		// ITEMS
		ShapedRecipeBuilder.shapedRecipe(Items.PAPER, 3).key('#', ModItems.END_LILY_LEAF_DRIED).patternLine("###").addCriterion("has_end_lily_leaf_dried", hasItem(ModItems.END_LILY_LEAF_DRIED)).build(consumer, rl("paper_from_end_lily_leaf_dried"));
		ShapedRecipeBuilder.shapedRecipe(Items.SUGAR).key('#', ModItems.AMBER_ROOT_RAW).patternLine("###").addCriterion("has_amber_root_raw", hasItem(ModItems.AMBER_ROOT_RAW)).build(consumer, rl("sugar_from_root"));
		ShapelessRecipeBuilder.shapelessRecipe(Items.STICK, 2).addIngredient(ModBlocks.NEEDLEGRASS).addCriterion("has_needlegrass", hasItem(ModBlocks.NEEDLEGRASS)).build(consumer, rl("stick_from_needlegrass"));
		ShapelessRecipeBuilder.shapelessRecipe(ModBlocks.SHADOW_BERRY, 4).addIngredient(ModItems.SHADOW_BERRY_RAW).addCriterion("has_shadow_berry_raw", hasItem(ModItems.SHADOW_BERRY_RAW)).build(consumer, rl("shadow_berry_from_shadow_berry_raw"));
		ShapelessRecipeBuilder.shapelessRecipe(ModItems.BLOSSOM_BERRY_JELLY).addIngredient(ModItems.GELATINE).addIngredient(Items.POTIONITEM).addIngredient(Items.SUGAR).addIngredient(ModItems.BLOSSOM_BERRY).addCriterion("has_gelatine", hasItem(ModItems.GELATINE)).build(consumer, rl("blossom_berry_jelly"));
	    Item sweetBerries = BackportCompat.item("sweet_berries");
	    if (sweetBerries != null) {
	        ItemStack waterBottle = PotionUtils.addPotionToItemStack(new ItemStack(Items.POTIONITEM), PotionTypes.WATER);
	        ShapelessRecipeBuilder.shapelessRecipe(ModItems.SWEET_BERRY_JELLY).addIngredient(ModItems.GELATINE).addIngredient(waterBottle).addIngredient(Items.SUGAR).addIngredient(sweetBerries).addCriterion("has_gelatine", hasItem(ModItems.GELATINE)).build(consumer, rl("sweet_berry_jelly"));
	        ShapelessRecipeBuilder.shapelessRecipe(ModItems.SHADOW_BERRY_JELLY).addIngredient(ModItems.GELATINE).addIngredient(waterBottle).addIngredient(Items.SUGAR).addIngredient(ModItems.SHADOW_BERRY_COOKED).addCriterion("has_gelatine", hasItem(ModItems.GELATINE)).build(consumer, rl("shadow_berry_jelly"));
	    }
	    ShapedRecipeBuilder.shapedRecipe(ModItems.AMBER_GEM).key('#', ModItems.RAW_AMBER).patternLine("##").patternLine("##").addCriterion("has_raw_amber", hasItem(ModItems.RAW_AMBER)).build(consumer);
	    ShapelessRecipeBuilder.shapelessRecipe(Items.GUNPOWDER).addIngredient(ModItems.CRYSTALLINE_SULPHUR).addIngredient(Items.COAL).addIngredient(new ItemStack(Items.DYE, 1, EnumDyeColor.WHITE.getDyeDamage())).addCriterion("has_crystalline_sulphur", hasItem(ModItems.CRYSTALLINE_SULPHUR)).build(consumer, rl("gunpowder_from_sulphur"));
	    Block sulfurSpikeBlock = BackportCompat.block("sulfur_spike");
	    if (sulfurSpikeBlock != null) {
	        ShapedRecipeBuilder.shapedRecipe(Item.getItemFromBlock(sulfurSpikeBlock)).key('O', ModItems.CRYSTALLINE_SULPHUR).patternLine("OO").patternLine("OO").addCriterion("has_crystalline_sulphur", hasItem(ModItems.CRYSTALLINE_SULPHUR)).build(consumer);
	        ShapelessRecipeBuilder.shapelessRecipe(ModItems.CRYSTALLINE_SULPHUR, 4).addIngredient(sulfurSpikeBlock).addCriterion("has_sulfur_spike", hasItem(sulfurSpikeBlock)).build(consumer, rl("sulfur_spike_to_crystalline_sulphur"));
	    }
	    Block tintedGlassBlock = BackportCompat.block("tinted_glass");
	    if (tintedGlassBlock != null) {
	        ShapedRecipeBuilder.shapedRecipe(Item.getItemFromBlock(tintedGlassBlock)).key('#', Item.getItemFromBlock(ModBlocks.SMARAGDANT_CRYSTAL_SHARD)).key('G', Blocks.GLASS).patternLine(" # ").patternLine("#G#").patternLine(" # ").addCriterion("has_smaragdant_crystal_shard", hasItem(ModBlocks.SMARAGDANT_CRYSTAL_SHARD)).build(consumer, rl("tinted_glass_from_smaragdant"));
	    }
	    ShapedRecipeBuilder.shapedRecipe(ModItems.GUIDE_BOOK).key('D', ModItems.ENDER_DUST).key('B', Items.BOOK).key('C', ModItems.CRYSTAL_SHARDS).patternLine("D").patternLine("B").patternLine("C").addCriterion("has_crystal_shards", hasItem(ModItems.CRYSTAL_SHARDS)).build(consumer);
	    ShapelessRecipeBuilder.shapelessRecipe(ModItems.LEATHER_STRIPE, 3).addIngredient(Items.LEATHER).addCriterion("has_leather", hasItem(Items.LEATHER)).build(consumer, rl("leather_to_stripes"));
	    ShapelessRecipeBuilder.shapelessRecipe(Items.LEATHER).addIngredient(ModItems.LEATHER_STRIPE).addIngredient(ModItems.LEATHER_STRIPE).addIngredient(ModItems.LEATHER_STRIPE).addCriterion("has_leather_stripe", hasItem(ModItems.LEATHER_STRIPE)).build(consumer, rl("stripes_to_leather"));
	    ShapelessRecipeBuilder.shapelessRecipe(ModItems.LEATHER_WRAPPED_STICK).addIngredient(Items.STICK).addIngredient(ModItems.LEATHER_STRIPE).addCriterion("has_leather_stripe", hasItem(ModItems.LEATHER_STRIPE)).build(consumer);
	    ShapedRecipeBuilder.shapedRecipe(Items.ENDER_EYE).key('S', ModItems.CRYSTAL_SHARDS).key('A', ModItems.AMBER_GEM).key('P', Items.ENDER_PEARL).patternLine("SAS").patternLine("APA").patternLine("SAS").addCriterion("has_amber_gem", hasItem(ModItems.AMBER_GEM)).build(consumer, rl("ender_eye_from_amber_gem"));
	    ShapedRecipeBuilder.shapedRecipe(Items.STRING, 6).key('#', ModItems.SILK_FIBER).patternLine("#").patternLine("#").patternLine("#").addCriterion("has_silk_fiber", hasItem(ModItems.SILK_FIBER)).build(consumer, rl("fiber_string"));

		// Aeternium armor and the armored elytra are upgraded at the smithing table (see ModSmithing).
//		ShapelessRecipeBuilder.shapelessRecipe(ModItems.AETERNIUM_HELMET, 1).addIngredient(ModItems.AETERNIUM_INGOT).addIngredient(ModBlocks.TERMINITE.helmet).build(consumer, rl("aeternium_helmet"));
//		ShapelessRecipeBuilder.shapelessRecipe(ModItems.AETERNIUM_CHESTPLATE, 1).addIngredient(ModItems.AETERNIUM_INGOT).addIngredient(ModBlocks.TERMINITE.chestplate).build(consumer, rl("aeternium_chestplate"));
//		ShapelessRecipeBuilder.shapelessRecipe(ModItems.AETERNIUM_LEGGINGS, 1).addIngredient(ModItems.AETERNIUM_INGOT).addIngredient(ModBlocks.TERMINITE.leggings).build(consumer, rl("aeternium_leggings"));
//		ShapelessRecipeBuilder.shapelessRecipe(ModItems.AETERNIUM_BOOTS, 1).addIngredient(ModItems.AETERNIUM_INGOT).addIngredient(ModBlocks.TERMINITE.boots).build(consumer, rl("aeternium_boots"));
//		ShapelessRecipeBuilder.shapelessRecipe(ModItems.ARMORED_ELYTRA, 1).addIngredient(ModItems.AETERNIUM_INGOT).addIngredient(Items.ELYTRA).build(consumer, rl("elytra_armored"));

		// SMITHING TEMPLATES (duplication) and forged plates
		makeTemplateCopyRecipe("copy_leather_handle_attachment", ModItems.LEATHER_HANDLE_ATTACHMENT_SMITHING_TEMPLATE, Items.LEATHER, Items.DIAMOND);
		makeTemplateCopyRecipe("copy_tool_assembly", ModItems.TOOL_ASSEMBLY_SMITHING_TEMPLATE, Blocks.IRON_BLOCK, Items.STICK);
		makeTemplateCopyRecipe("copy_handle_attachment", ModItems.HANDLE_ATTACHMENT_SMITHING_TEMPLATE, Items.DIAMOND, Items.STICK);
		makeTemplateCopyRecipe("copy_plate_upgrade", ModItems.PLATE_UPGRADE_SMITHING_TEMPLATE, Items.IRON_INGOT, Items.DIAMOND);
		makeTemplateCopyRecipe("copy_thallasium_upgrade", ModItems.THALLASIUM_UPGRADE_SMITHING_TEMPLATE, ModBlocks.THALLASIUM.ingot, Items.STICK);
		makeTemplateCopyRecipe("copy_terminite_upgrade", ModItems.TERMINITE_UPGRADE_SMITHING_TEMPLATE, ModBlocks.TERMINITE.ingot, Items.STICK);
		makeTemplateCopyRecipe("copy_aeternium_upgrade", ModItems.AETERNIUM_UPGRADE_SMITHING_TEMPLATE, Blocks.LAPIS_BLOCK, Items.DIAMOND);
		makeTemplateCopyRecipe("copy_netherite_upgrade", ModItems.NETHERITE_UPGRADE_SMITHING_TEMPLATE, Blocks.NETHERRACK, Items.DIAMOND);
		makeAnvilSmithingRecipe("thallasium_forged_plate", ModBlocks.THALLASIUM.ingot, ModItems.THALLASIUM_FORGED_PLATE, 2, 2, 2);
		makeAnvilSmithingRecipe("terminite_forged_plate", ModBlocks.TERMINITE.ingot, ModItems.TERMINITE_FORGED_PLATE, 3, 3, 3);
		makeAnvilSmithingRecipe("aeternium_forged_plate", ModItems.AETERNIUM_INGOT, ModItems.AETERNIUM_FORGED_PLATE, 4, 6, 4);
		makeAnvilSmithingRecipe("thallasium_hammer_head", ModBlocks.THALLASIUM.ingot, ModItems.THALLASIUM_HAMMER_HEAD, 3, 2, 2, 2);
		makeAnvilSmithingRecipe("terminite_hammer_head", ModBlocks.TERMINITE.ingot, ModItems.TERMINITE_HAMMER_HEAD, 3, 3, 3, 3);
		makeAnvilSmithingRecipe("aeternium_hammer_head", ModItems.AETERNIUM_INGOT, ModItems.AETERNIUM_HAMMER_HEAD, 1, 4, 6, 4);
		// Tool heads
		makeAnvilSmithingRecipe("thallasium_axe_head", ModBlocks.THALLASIUM.ingot, ModBlocks.THALLASIUM.axeHead, 3, 2, 2, 2);
		makeAnvilSmithingRecipe("thallasium_hoe_head", ModBlocks.THALLASIUM.ingot, ModBlocks.THALLASIUM.hoeHead, 1, 2, 2, 2);
		makeAnvilSmithingRecipe("thallasium_pickaxe_head", ModBlocks.THALLASIUM.ingot, ModBlocks.THALLASIUM.pickaxeHead, 3, 2, 2, 2);
		makeAnvilSmithingRecipe("thallasium_shovel_head", ModBlocks.THALLASIUM.ingot, ModBlocks.THALLASIUM.shovelHead, 1, 2, 2, 2);
		makeAnvilSmithingRecipe("thallasium_sword_blade", ModBlocks.THALLASIUM.ingot, ModBlocks.THALLASIUM.swordBlade, 2, 2, 2, 2);
		makeAnvilSmithingRecipe("terminite_axe_head", ModBlocks.TERMINITE.ingot, ModBlocks.TERMINITE.axeHead, 3, 3, 3, 3);
		makeAnvilSmithingRecipe("terminite_hoe_head", ModBlocks.TERMINITE.ingot, ModBlocks.TERMINITE.hoeHead, 1, 3, 3, 3);
		makeAnvilSmithingRecipe("terminite_pickaxe_head", ModBlocks.TERMINITE.ingot, ModBlocks.TERMINITE.pickaxeHead, 3, 3, 3, 3);
		makeAnvilSmithingRecipe("terminite_shovel_head", ModBlocks.TERMINITE.ingot, ModBlocks.TERMINITE.shovelHead, 1, 3, 3, 3);
		makeAnvilSmithingRecipe("terminite_sword_blade", ModBlocks.TERMINITE.ingot, ModBlocks.TERMINITE.swordBlade, 2, 3, 3, 3);
		makeAnvilSmithingRecipe("aeternium_axe_head", ModItems.AETERNIUM_INGOT, ModItems.AETERNIUM_AXE_HEAD, 1, 4, 6, 4);
		makeAnvilSmithingRecipe("aeternium_hoe_head", ModItems.AETERNIUM_INGOT, ModItems.AETERNIUM_HOE_HEAD, 1, 4, 6, 4);
		makeAnvilSmithingRecipe("aeternium_pickaxe_head", ModItems.AETERNIUM_INGOT, ModItems.AETERNIUM_PICKAXE_HEAD, 1, 4, 6, 4);
		makeAnvilSmithingRecipe("aeternium_shovel_head", ModItems.AETERNIUM_INGOT, ModItems.AETERNIUM_SHOVEL_HEAD, 1, 4, 6, 4);
		makeAnvilSmithingRecipe("aeternium_sword_blade", ModItems.AETERNIUM_INGOT, ModItems.AETERNIUM_SWORD_BLADE, 1, 3, 6, 4);
		// Spear tips follow the 1.21 head recipes: 2 ingots for thallasium/terminite, 1 for aeternium.
		makeAnvilSmithingRecipe("thallasium_spear_tip", ModBlocks.THALLASIUM.ingot, ModItems.THALLASIUM_SPEAR_TIP, 2, 2, 2, 2);
		makeAnvilSmithingRecipe("terminite_spear_tip", ModBlocks.TERMINITE.ingot, ModItems.TERMINITE_SPEAR_TIP, 2, 3, 3, 3);
		makeAnvilSmithingRecipe("aeternium_spear_tip", ModItems.AETERNIUM_INGOT, ModItems.AETERNIUM_SPEAR_TIP, 1, 3, 6, 4);
		makeAnvilSmithingRecipe("ender_pearl_to_dust", Items.ENDER_PEARL, ModItems.ENDER_DUST, 1, 2, 5, 2);
		makeAnvilSmithingRecipe("ender_shard_to_dust", ModItems.ENDER_SHARD, ModItems.ENDER_DUST, 1, 2, 3, 2);
		// LANTERNS
		Block retroAndesiteSlab = BackportCompat.block("andesite_slab");
		if (retroAndesiteSlab != null) {
			registerLantern(ModBlocks.ANDESITE_LANTERN, retroAndesiteSlab, "andesite");
		}
		Block retroDioriteSlab = BackportCompat.block("diorite_slab");
		if (retroDioriteSlab != null) {
			registerLantern(ModBlocks.DIORITE_LANTERN, retroDioriteSlab, "diorite");
		}
		Block retroGraniteSlab = BackportCompat.block("granite_slab");
		if (retroGraniteSlab != null) {
			registerLantern(ModBlocks.GRANITE_LANTERN, retroGraniteSlab, "granite");
		}
		registerLantern(ModBlocks.QUARTZ_LANTERN, new ItemStack(Blocks.STONE_SLAB, 1, 7), "quartz");
		registerLantern(ModBlocks.PURPUR_LANTERN, Blocks.PURPUR_SLAB, "purple");
		Block retroBlackstoneSlab = BackportCompat.block("blackstone_slab");
		if (retroBlackstoneSlab != null) {
			registerLantern(ModBlocks.BLACKSTONE_LANTERN, retroBlackstoneSlab, "blackstone");
		}
		Block retroEndStoneBrickSlab = BackportCompat.block("end_stone_brick_slab");
		if (retroEndStoneBrickSlab != null) {
			registerLantern(ModBlocks.END_STONE_LANTERN, retroEndStoneBrickSlab, "end_stone");
		}

		// PEDESTALS
		registerPedestal(ModBlocks.QUARTZ_PEDESTAL, new ItemStack(Blocks.STONE_SLAB, 1, 7), new ItemStack(Blocks.QUARTZ_BLOCK, 1, 2), "quartz");
		registerPedestal(ModBlocks.PURPUR_PEDESTAL, Blocks.PURPUR_SLAB, Blocks.PURPUR_PILLAR, "purple");
		Block retroPolishedAndesiteSlab = BackportCompat.block("polished_andesite_slab");
		if (retroPolishedAndesiteSlab != null) {
			registerPedestal(ModBlocks.ANDESITE_PEDESTAL, retroPolishedAndesiteSlab, new ItemStack(Blocks.STONE, 1, 6), "andesite");
		}
		Block retroPolishedDioriteSlab = BackportCompat.block("polished_diorite_slab");
		if (retroPolishedDioriteSlab != null) {
			registerPedestal(ModBlocks.DIORITE_PEDESTAL, retroPolishedDioriteSlab, new ItemStack(Blocks.STONE, 1, 4), "diorite");
		}
		Block retroPolishedGraniteSlab = BackportCompat.block("polished_granite_slab");
		if (retroPolishedGraniteSlab != null) {
			registerPedestal(ModBlocks.GRANITE_PEDESTAL, retroPolishedGraniteSlab, new ItemStack(Blocks.STONE, 1, 2), "granite");
		}

		ShapedRecipeBuilder.shapedRecipe(ModBlocks.INFUSION_PEDESTAL).key('O', Items.ENDER_PEARL).key('Y', Items.ENDER_EYE).key('#', Blocks.OBSIDIAN).patternLine(" Y ").patternLine("O#O").patternLine(" # ").addCriterion("has_ender_pearl", hasItem(Items.ENDER_PEARL)).addCriterion("has_ender_eye", hasItem(Items.ENDER_EYE)).addCriterion("has_obsidian", hasItem(Blocks.OBSIDIAN)).build(consumer);

		// FURNACE
		cookFood(ModItems.END_FISH_RAW, ModItems.END_FISH_COOKED, 0.35F, 200);
		cookFood(ModItems.END_LILY_LEAF, ModItems.END_LILY_LEAF_DRIED, 0.35F, 200);
		cookFood(ModItems.SHADOW_BERRY_RAW, ModItems.SHADOW_BERRY_COOKED, 0.35F, 200);
		cookFood(ModItems.CHORUS_MUSHROOM_RAW, ModItems.CHORUS_MUSHROOM_COOKED, 0.35F, 200);
		cookFood(Item.getItemFromBlock(ModBlocks.BOLUX_MUSHROOM), ModItems.BOLUX_MUSHROOM_COOKED, 0.35F, 200);
		GameRegistry.addSmelting(ModItems.THALLASIUM_RAW, new ItemStack(ModBlocks.THALLASIUM.ingot, 1, 0), 0.35F);
		GameRegistry.addSmelting(ModBlocks.ENDSTONE_DUST, new ItemStack(Blocks.GLASS, 1, 0), 0.35F);
		GameRegistry.addSmelting(ModBlocks.JELLYSHROOM_CAP_PURPLE, new ItemStack(Items.SLIME_BALL, 1, 0), 0.35F);
		GameRegistry.addSmelting(ModBlocks.MENGER_SPONGE_WET, new ItemStack(ModBlocks.MENGER_SPONGE, 1, 0), 0.35F);

		// ARMORS AND TOOLS
		makeIngotAndBlockRecipes(ModBlocks.AETERNIUM_BLOCK, ModItems.AETERNIUM_INGOT, "aeternium");

		makeHammerRecipe(ModItems.GOLDEN_HAMMER, Items.GOLD_INGOT, "gold");
		makeHammerRecipe(ModItems.IRON_HAMMER, Items.IRON_INGOT, "iron");
		makeHammerRecipe(ModItems.DIAMOND_HAMMER, Items.DIAMOND, "diamond");

//		// SMITHING TABLE
//		makeSmithingRecipe(ModItems.DIAMOND_HAMMER, Items., ModItems.NETHERITE_HAMMER);
//
//		makeSmithingRecipe(ItemBlock.getItemFromBlock(ModBlocks.THALLASIUM.anvil), ItemBlock.getItemFromBlock(ModBlocks.TERMINITE.block), ItemBlock.getItemFromBlock(ModBlocks.TERMINITE.anvil));
//		makeSmithingRecipe(ItemBlock.getItemFromBlock(ModBlocks.TERMINITE.anvil), ItemBlock.getItemFromBlock(ModBlocks.AETERNIUM_BLOCK), ItemBlock.getItemFromBlock(ModBlocks.AETERNIUM_ANVIL));
//
//		makeSmithingRecipe(ModBlocks.TERMINITE.ingot, ModItems.LEATHER_WRAPPED_STICK, ModItems.AETERNIUM_SWORD_HANDLE);
//		makeSmithingRecipe(ModItems.AETERNIUM_SWORD_BLADE, ModItems.AETERNIUM_SWORD_HANDLE, ModItems.AETERNIUM_SWORD);
//		makeSmithingRecipe(ModItems.AETERNIUM_PICKAXE_HEAD, ModItems.LEATHER_WRAPPED_STICK, ModItems.AETERNIUM_PICKAXE);
//		makeSmithingRecipe(ModItems.AETERNIUM_AXE_HEAD, ModItems.LEATHER_WRAPPED_STICK, ModItems.AETERNIUM_AXE);
//		makeSmithingRecipe(ModItems.AETERNIUM_SHOVEL_HEAD, ModItems.LEATHER_WRAPPED_STICK, ModItems.AETERNIUM_SHOVEL);
//		makeSmithingRecipe(ModItems.AETERNIUM_HOE_HEAD, ModItems.LEATHER_WRAPPED_STICK, ModItems.AETERNIUM_HOE);
//		makeSmithingRecipe(ModItems.AETERNIUM_HAMMER_HEAD, ModItems.LEATHER_WRAPPED_STICK, ModItems.AETERNIUM_HAMMER);
//		makeSmithingRecipe(ModBlocks.TERMINITE.helmet, ModItems.AETERNIUM_INGOT, ModItems.AETERNIUM_HELMET);
//		makeSmithingRecipe(ModBlocks.TERMINITE.chestplate, ModItems.AETERNIUM_INGOT, ModItems.AETERNIUM_CHESTPLATE);
//		makeSmithingRecipe(ModBlocks.TERMINITE.leggings, ModItems.AETERNIUM_INGOT, ModItems.AETERNIUM_LEGGINGS);
//		makeSmithingRecipe(ModBlocks.TERMINITE.boots, ModItems.AETERNIUM_INGOT, ModItems.AETERNIUM_BOOTS);


		// NEON CACTUS
	    ShapedRecipeBuilder.shapedRecipe(ModBlocks.NEON_CACTUS_BLOCK).key('#', ModBlocks.NEON_CACTUS).patternLine("##").patternLine("##").addCriterion("has_neon_cactus", hasItem(ModBlocks.NEON_CACTUS)).build(consumer);
	    ShapedRecipeBuilder.shapedRecipe(ModBlocks.NEON_CACTUS_BLOCK_SLAB, 6).key('#', ModBlocks.NEON_CACTUS_BLOCK).patternLine("###").addCriterion("has_neon_cactus_block", hasItem(ModBlocks.NEON_CACTUS_BLOCK)).build(consumer);
	    ShapedRecipeBuilder.shapedRecipe(ModBlocks.NEON_CACTUS_BLOCK_STAIRS, 4).key('#', ModBlocks.NEON_CACTUS_BLOCK).patternLine("#  ").patternLine("## ").patternLine("###").addCriterion("has_neon_cactus_block", hasItem(ModBlocks.NEON_CACTUS_BLOCK)).build(consumer);

		// WOODEN MATERIALS
		makeWoodenMaterialRecipes(ModBlocks.MOSSY_GLOWSHROOM);
		makeWoodenMaterialRecipes(ModBlocks.LACUGROVE);
		makeWoodenMaterialRecipes(ModBlocks.END_LOTUS);
		makeWoodenMaterialRecipes(ModBlocks.PYTHADENDRON);
		makeWoodenMaterialRecipes(ModBlocks.DRAGON_TREE);
		makeWoodenMaterialRecipes(ModBlocks.TENANEA);
		makeWoodenMaterialRecipes(ModBlocks.HELIX_TREE);
		makeWoodenMaterialRecipes(ModBlocks.UMBRELLA_TREE);
		makeWoodenMaterialRecipes(ModBlocks.JELLYSHROOM);
		makeWoodenMaterialRecipes(ModBlocks.LUCERNIA);

		ShapedRecipeBuilder.shapedRecipe(ModBlocks.LUCERNIA_JELLYSHROOM_CHAIR).key('#', ModBlocks.LUCERNIA.slab).key('I', Items.STICK).patternLine("I ").patternLine("##").patternLine("II").setGroup("chair").addCriterion("has_planks", hasItem(ModBlocks.LUCERNIA.planks)).build(consumer);
		ShapedRecipeBuilder.shapedRecipe(ModBlocks.LUCERNIA_JELLYSHROOM_TABURET).key('#', ModBlocks.LUCERNIA.slab).key('I', Items.STICK).patternLine("##").patternLine("II").setGroup("taburet").addCriterion("has_planks", hasItem(ModBlocks.LUCERNIA.planks)).build(consumer);
		ShapedRecipeBuilder.shapedRecipe(ModBlocks.LUCERNIA_JELLYSHROOM_BAR_STOOL).key('#', ModBlocks.LUCERNIA.slab).key('I', Items.STICK).patternLine("##").patternLine("II").patternLine("II").setGroup("bar_stool").addCriterion("has_planks", hasItem(ModBlocks.LUCERNIA.planks)).build(consumer);
		ShapedRecipeBuilder.shapedRecipe(ModBlocks.LUCERNIA_JELLYSHROOM_HANGING_SIGN_ITEM, 3).key('I', retroChain()).key('#', ModBlocks.LUCERNIA.log_stripped).key('o', ModBlocks.JELLYSHROOM.log).patternLine("I I").patternLine("o#o").patternLine("o#o").setGroup("hanging_sign").addCriterion("has_planks", hasItem(ModBlocks.LUCERNIA.planks)).build(consumer);

		// STONE MATERIALS
		makeStoneMaterialRecipes(ModBlocks.FLAVOLITE);
		makeStoneMaterialRecipes(ModBlocks.VIOLECITE);
		makeStoneMaterialRecipes(ModBlocks.SULPHURIC_ROCK);
		makeStoneMaterialRecipes(ModBlocks.VIRID_JADESTONE);
		makeStoneMaterialRecipes(ModBlocks.AZURE_JADESTONE);
		makeStoneMaterialRecipes(ModBlocks.SANDY_JADESTONE);
		makeStoneMaterialRecipes(ModBlocks.UMBRALITH);

		// SMARAGDANT CRYSTAL SUBBLOCKS
		makeSmaragdantCrystalRecipes();

		// CAVE PUMPKIN & SILK MOTH HIVE
		ShapedRecipeBuilder.shapedRecipe(ModItems.CAVE_PUMPKIN_PIE).key('P', ModBlocks.CAVE_PUMPKIN).key('B', ModItems.BLOSSOM_BERRY).key('S', Items.SUGAR).patternLine("SBS").patternLine("BPB").patternLine("SBS").addCriterion("has_cave_pumpkin", hasItem(ModBlocks.CAVE_PUMPKIN)).build(consumer);
		ShapelessRecipeBuilder.shapelessRecipe(ModBlocks.CAVE_PUMPKIN_SEED, 4).addIngredient(ModBlocks.CAVE_PUMPKIN).addCriterion("has_cave_pumpkin", hasItem(ModBlocks.CAVE_PUMPKIN)).build(consumer, rl("cave_pumpkin_seeds"));
		ShapedRecipeBuilder.shapedRecipe(ModBlocks.SILK_MOTH_HIVE).key('#', ModBlocks.TENANEA.planks).key('L', ModBlocks.TENANEA_LEAVES).key('M', ModItems.SILK_MOTH_MATRIX).patternLine("#L#").patternLine("LML").patternLine("#L#").addCriterion("has_silk_moth_matrix", hasItem(ModItems.SILK_MOTH_MATRIX)).build(consumer);

		// METAL MATERIALS
		makeMetalMaterialRecipes(ModBlocks.THALLASIUM);
		makeMetalMaterialRecipes(ModBlocks.TERMINITE);

		// COLORED MATERIALS
		makeColoredMaterialRecipes(ModBlocks.HYDRALUX_PETAL_BLOCK_COLORED);
		makeColoredMaterialRecipes(ModBlocks.IRON_BULB_LANTERN_COLORED);
	}

	private static void makeWoodenMaterialRecipes(WoodenMaterial material)
	{
		Object consumer = null;
		ShapelessRecipeBuilder.shapelessRecipe(material.planks, 4).addIngredient(material.log).setGroup("end_planks").addCriterion("has_logs", hasItem(material.logItemTag)).build(consumer);
		ShapedRecipeBuilder.shapedRecipe(material.stairs, 4).key('#', material.planks).patternLine("#  ").patternLine("## ").patternLine("###").setGroup("end_planks__stairs").addCriterion("has_planks", hasItem(material.planks)).build(consumer);
		ShapedRecipeBuilder.shapedRecipe(material.slab, 6).key('#', material.planks).patternLine("###").setGroup("end_planks_slabs").addCriterion("has_planks", hasItem(material.planks)).build(consumer);
	    ShapedRecipeBuilder.shapedRecipe(material.fence, 3).key('#', Items.STICK).key('W', material.planks).patternLine("W#W").patternLine("W#W").setGroup("end_planks_fences").addCriterion("has_planks", hasItem(material.planks)).build(consumer);
	    ShapedRecipeBuilder.shapedRecipe(material.wall, 6).key('#', material.planks).patternLine("###").patternLine("###").setGroup("end_wall").addCriterion("has_planks", hasItem(material.planks)).build(consumer);
	    ShapedRecipeBuilder.shapedRecipe(material.chair).key('#', material.slab).key('I', Items.STICK).patternLine("I ").patternLine("##").patternLine("II").setGroup("chair").addCriterion("has_planks", hasItem(material.planks)).build(consumer);
	    ShapedRecipeBuilder.shapedRecipe(material.taburet).key('#', material.slab).key('I', Items.STICK).patternLine("##").patternLine("II").setGroup("taburet").addCriterion("has_planks", hasItem(material.planks)).build(consumer);
	    ShapedRecipeBuilder.shapedRecipe(material.bar_stool).key('#', material.slab).key('I', Items.STICK).patternLine("##").patternLine("II").patternLine("II").setGroup("bar_stool").addCriterion("has_planks", hasItem(material.planks)).build(consumer);
	    ShapedRecipeBuilder.shapedRecipe(material.composter).key('#', material.slab).patternLine("# #").patternLine("# #").patternLine("###").setGroup("composter").addCriterion("has_planks", hasItem(material.planks)).build(consumer);
	    ShapedRecipeBuilder.shapedRecipe(material.hanging_sign_item, 3).key('I', retroChain()).key('#', material.log_stripped).patternLine("I I").patternLine("###").patternLine("###").setGroup("hanging_sign").addCriterion("has_planks", hasItem(material.planks)).build(consumer);
	    ShapedRecipeBuilder.shapedRecipe(material.shelf_block, 6).key('#', material.log_stripped).patternLine("###").patternLine("   ").patternLine("###").setGroup("shelf").addCriterion("has_planks", hasItem(material.planks)).build(consumer);
	    ShapedRecipeBuilder.shapedRecipe(material.chiseled_bookshelf).key('#', material.planks).key('S', material.slab).patternLine("###").patternLine("SSS").patternLine("###").setGroup("chiseled_bookshelf").addCriterion("has_planks", hasItem(material.planks)).build(consumer);
	    ShapedRecipeBuilder.shapedRecipe(material.gate).key('#', Items.STICK).key('W', material.planks).patternLine("#W#").patternLine("#W#").setGroup("end_planks_gates").addCriterion("has_planks", hasItem(material.planks)).build(consumer);
	    ShapelessRecipeBuilder.shapelessRecipe(material.button).addIngredient(material.planks).setGroup("end_planks_buttons").addCriterion("has_planks", hasItem(material.planks)).build(consumer);
	    ShapedRecipeBuilder.shapedRecipe(material.pressurePlate).key('#', material.planks).patternLine("##").setGroup("end_planks_plates").addCriterion("has_planks", hasItem(material.planks)).build(consumer);
	    ShapedRecipeBuilder.shapedRecipe(material.trapdoor, 2).key('#', material.planks).patternLine("###").patternLine("###").setGroup("end_trapdoors").addCriterion("has_planks", hasItem(material.planks)).build(consumer);
	    ShapedRecipeBuilder.shapedRecipe(material.door, 3).key('#', material.planks).patternLine("##").patternLine("##").patternLine("##").setGroup("end_doors").addCriterion("has_planks", hasItem(material.planks)).build(consumer);
	    ShapedRecipeBuilder.shapedRecipe(material.log, 3).key('#', material.bark).patternLine("##").patternLine("##").setGroup("log").addCriterion("has_bark", hasItem(material.bark)).build(consumer);
	    ShapedRecipeBuilder.shapedRecipe(material.log_stripped, 3).key('#', material.bark_stripped).patternLine("##").patternLine("##").setGroup("log").addCriterion("has_bark_stripped", hasItem(material.bark_stripped)).build(consumer);
	    ShapedRecipeBuilder.shapedRecipe(material.bark, 3).key('#', material.log).patternLine("##").patternLine("##").addCriterion("has_log", hasItem(material.log)).build(consumer);
	    ShapedRecipeBuilder.shapedRecipe(material.bark_stripped, 3).key('#', material.log_stripped).patternLine("##").patternLine("##").addCriterion("has_log_stripped", hasItem(material.log_stripped)).build(consumer);

	    //ShapedRecipeBuilder.shapedRecipe(material.composter, 1).key('#', material.slab).patternLine("# #").patternLine("# #").patternLine("###").setGroup("end_composters").addCriterion("has_slabs", hasItem(material.slab)).build(consumer);
	    ShapedRecipeBuilder.shapedRecipe(material.craftingTable, 1).key('#', material.planks).patternLine("##").patternLine("##").setGroup("end_crafting_tables").addCriterion("has_planks", hasItem(material.planks)).build(consumer);
	    ShapedRecipeBuilder.shapedRecipe(material.ladder, 3).key('#', material.planks).key('I', Items.STICK).patternLine("I I").patternLine("I#I").patternLine("I I").setGroup("end_ladders").addCriterion("has_planks", hasItem(material.planks)).build(consumer);
	    ShapedRecipeBuilder.shapedRecipe(material.chest, 1).key('#', material.planks).patternLine("###").patternLine("# #").patternLine("###").setGroup("end_chests").addCriterion("has_planks", hasItem(material.planks)).build(consumer);
	    ShapedRecipeBuilder.shapedRecipe(material.sign, 3).key('#', material.planks).key('I', Items.STICK).patternLine("###").patternLine("###").patternLine(" I ").setGroup("end_signs").addCriterion("has_planks", hasItem(material.planks)).build(consumer);
	    ShapedRecipeBuilder.shapedRecipe(material.barrel, 1).key('#', material.planks).key('S', material.slab).patternLine("#S#").patternLine("# #").patternLine("#S#").setGroup("end_barrels").addCriterion("has_planks", hasItem(material.planks)).build(consumer);
	    ShapedRecipeBuilder.shapedRecipe(material.shelf, 1).key('#', material.planks).key('P', Items.BOOK).patternLine("###").patternLine("PPP").patternLine("###").setGroup("end_bookshelves").addCriterion("has_planks", hasItem(material.planks)).build(consumer);
	}

	private static void makeStoneMaterialRecipes(StoneMaterial material)
	{
		Object consumer = null;
		// Crafting
		ShapedRecipeBuilder.shapedRecipe(material.bricks, 4).key('#', material.stone).patternLine("##").patternLine("##").setGroup("end_bricks").addCriterion("has_" + material.stone.getRegistryName().getPath(), hasItem(material.stone)).build(consumer);
		ShapedRecipeBuilder.shapedRecipe(material.polished, 4).key('#', material.bricks).patternLine("##").patternLine("##").setGroup("end_tile").addCriterion("has_" + material.bricks.getRegistryName().getPath(), hasItem(material.bricks)).build(consumer);
		ShapedRecipeBuilder.shapedRecipe(material.tiles, 4).key('#', material.polished).patternLine("##").patternLine("##").setGroup("end_small_tile").addCriterion("has_" + material.polished.getRegistryName().getPath(), hasItem(material.polished)).build(consumer);
	    ShapedRecipeBuilder.shapedRecipe(material.pillar).key('#', material.slab).patternLine("#").patternLine("#").setGroup("end_pillar").addCriterion("has_" + material.slab.getRegistryName().getPath(), hasItem(material.slab)).build(consumer);
	    ShapedRecipeBuilder.shapedRecipe(material.stairs, 4).key('#', material.stone).patternLine("#  ").patternLine("## ").patternLine("###").setGroup("end_stone_stairs").addCriterion("has_" + material.stone.getRegistryName().getPath(), hasItem(material.stone)).build(consumer);
	    ShapedRecipeBuilder.shapedRecipe(material.slab, 6).key('#', material.stone).patternLine("###").setGroup("end_stone_slabs").addCriterion("has_" + material.stone.getRegistryName().getPath(), hasItem(material.stone)).build(consumer);
	    ShapedRecipeBuilder.shapedRecipe(material.brick_stairs, 4).key('#', material.bricks).patternLine("#  ").patternLine("## ").patternLine("###").setGroup("end_stone_stairs").addCriterion("has_" + material.bricks.getRegistryName().getPath(), hasItem(material.bricks)).build(consumer);
	    ShapedRecipeBuilder.shapedRecipe(material.brick_slab, 6).key('#', material.bricks).patternLine("###").setGroup("end_stone_slabs").addCriterion("has_" + material.bricks.getRegistryName().getPath(), hasItem(material.bricks)).build(consumer);
	    ShapedRecipeBuilder.shapedRecipe(material.wall, 6).key('#', material.stone).patternLine("###").patternLine("###").setGroup("end_wall").addCriterion("has_" + material.stone.getRegistryName().getPath(), hasItem(material.stone)).build(consumer);
	    ShapedRecipeBuilder.shapedRecipe(material.brick_wall, 6).key('#', material.bricks).patternLine("###").patternLine("###").setGroup("end_wall").addCriterion("has_" + material.bricks.getRegistryName().getPath(), hasItem(material.bricks)).build(consumer);
	    ShapelessRecipeBuilder.shapelessRecipe(material.button).addIngredient(material.stone).setGroup("end_stone_buttons").addCriterion("has_" + material.stone.getRegistryName().getPath(), hasItem(material.stone)).build(consumer);
	    ShapedRecipeBuilder.shapedRecipe(material.pressure_plate).key('#', material.stone).patternLine("##").setGroup("end_stone_plates").addCriterion("has_" + material.stone.getRegistryName().getPath(), hasItem(material.stone)).build(consumer);
	    registerLantern(material.lantern, material.slab, material.name);
	    registerPedestal(material.pedestal, material.slab, material.pillar, material.name);
	    if (material.furnace != null) {
	        ShapedRecipeBuilder.shapedRecipe(material.furnace).key('#', material.stone).patternLine("###").patternLine("# #").patternLine("###").setGroup("end_stone_furnaces").addCriterion("has_" + material.stone.getRegistryName().getPath(), hasItem(material.stone)).build(consumer);
	    }
	    ShapedRecipeBuilder.shapedRecipe(material.flower_pot, 3).key('#', material.bricks).patternLine("# #").patternLine(" # ").setGroup("end_pots").addCriterion("has_" + material.bricks.getRegistryName().getPath(), hasItem(material.bricks)).build(consumer);

//		// Stonecutting
//		SingleItemRecipeBuilder.stonecuttingRecipe(Ingredient.fromItems(material.stone), material.bricks).addCriterion("has_" + material.stone.getRegistryName().getPath(), hasItem(material.stone)).build(consumer, rl(material.name + "_bricks_from_" + material.name + "_stonecutting"));
//		SingleItemRecipeBuilder.stonecuttingRecipe(Ingredient.fromItems(material.stone), material.polished).addCriterion("has_" + material.stone.getRegistryName().getPath(), hasItem(material.stone)).build(consumer, rl(material.name + "_polished_from_" + material.name + "_stonecutting"));
//		SingleItemRecipeBuilder.stonecuttingRecipe(Ingredient.fromItems(material.stone), material.tiles).addCriterion("has_" + material.stone.getRegistryName().getPath(), hasItem(material.stone)).build(consumer, rl(material.name + "_tiles_from_" + material.name + "_stonecutting"));
//		SingleItemRecipeBuilder.stonecuttingRecipe(Ingredient.fromItems(material.stone), material.pillar).addCriterion("has_" + material.stone.getRegistryName().getPath(), hasItem(material.stone)).build(consumer, rl(material.name + "_pillar_from_" + material.name + "_stonecutting"));
//		SingleItemRecipeBuilder.stonecuttingRecipe(Ingredient.fromItems(material.stone), material.stairs).addCriterion("has_" + material.stone.getRegistryName().getPath(), hasItem(material.stone)).build(consumer, rl(material.name + "_stairs_from_" + material.name + "_stonecutting"));
//		SingleItemRecipeBuilder.stonecuttingRecipe(Ingredient.fromItems(material.stone), material.slab, 2).addCriterion("has_" + material.stone.getRegistryName().getPath(), hasItem(material.stone)).build(consumer, rl(material.name + "_slab_from_" + material.name + "_stonecutting"));
//		SingleItemRecipeBuilder.stonecuttingRecipe(Ingredient.fromItems(material.stone), material.brick_stairs).addCriterion("has_" + material.stone.getRegistryName().getPath(), hasItem(material.stone)).build(consumer, rl(material.name + "_bricks_stairs_from_" + material.name + "_stonecutting"));
//		SingleItemRecipeBuilder.stonecuttingRecipe(Ingredient.fromItems(material.stone), material.brick_slab, 2).addCriterion("has_" + material.stone.getRegistryName().getPath(), hasItem(material.stone)).build(consumer, rl(material.name + "_bricks_slab_from_" + material.name + "_stonecutting"));
//		SingleItemRecipeBuilder.stonecuttingRecipe(Ingredient.fromItems(material.stone), material.wall).addCriterion("has_" + material.stone.getRegistryName().getPath(), hasItem(material.stone)).build(consumer, rl(material.name + "_wall_from_" + material.name + "_stonecutting"));
//		SingleItemRecipeBuilder.stonecuttingRecipe(Ingredient.fromItems(material.stone), material.brick_wall).addCriterion("has_" + material.stone.getRegistryName().getPath(), hasItem(material.stone)).build(consumer, rl(material.name + "_bricks_wall_from_" + material.name + "_stonecutting"));
//		SingleItemRecipeBuilder.stonecuttingRecipe(Ingredient.fromItems(material.stone), material.button).addCriterion("has_" + material.stone.getRegistryName().getPath(), hasItem(material.stone)).build(consumer, rl(material.name + "_button_from_" + material.name + "_stonecutting"));
//		SingleItemRecipeBuilder.stonecuttingRecipe(Ingredient.fromItems(material.bricks), material.brick_stairs).addCriterion("has_" + material.bricks.getRegistryName().getPath(), hasItem(material.bricks)).build(consumer, rl(material.name + "_bricks_stairs_from_" + material.name + "_bricks_stonecutting"));
//		SingleItemRecipeBuilder.stonecuttingRecipe(Ingredient.fromItems(material.bricks), material.brick_slab, 2).addCriterion("has_" + material.bricks.getRegistryName().getPath(), hasItem(material.bricks)).build(consumer, rl(material.name + "_bricks_slab_from_" + material.name + "_bricks_stonecutting"));
//		SingleItemRecipeBuilder.stonecuttingRecipe(Ingredient.fromItems(material.bricks), material.brick_wall).addCriterion("has_" + material.bricks.getRegistryName().getPath(), hasItem(material.bricks)).build(consumer, rl(material.name + "_bricks_wall_from_" + material.name + "_bricks_stonecutting"));
	}

	private static void makeSmaragdantCrystalRecipes()
	{
		Object consumer = null;
		Block source = ModBlocks.SMARAGDANT_CRYSTAL;
		Block bricks = ModBlocks.SMARAGDANT_CRYSTAL_BRICKS;
		ShapedRecipeBuilder.shapedRecipe(bricks, 4).key('#', source).patternLine("##").patternLine("##").setGroup("end_bricks").addCriterion("has_smaragdant_crystal", hasItem(source)).build(consumer);
		ShapedRecipeBuilder.shapedRecipe(ModBlocks.SMARAGDANT_CRYSTAL_POLISHED, 4).key('#', bricks).patternLine("##").patternLine("##").setGroup("end_tile").addCriterion("has_smaragdant_crystal_bricks", hasItem(bricks)).build(consumer);
		ShapedRecipeBuilder.shapedRecipe(ModBlocks.SMARAGDANT_CRYSTAL_TILES, 4).key('#', ModBlocks.SMARAGDANT_CRYSTAL_POLISHED).patternLine("##").patternLine("##").setGroup("end_small_tile").addCriterion("has_smaragdant_crystal_polished", hasItem(ModBlocks.SMARAGDANT_CRYSTAL_POLISHED)).build(consumer);
		ShapedRecipeBuilder.shapedRecipe(ModBlocks.SMARAGDANT_CRYSTAL_PILLAR).key('#', ModBlocks.SMARAGDANT_CRYSTAL_SLAB).patternLine("#").patternLine("#").setGroup("end_pillar").addCriterion("has_smaragdant_crystal_slab", hasItem(ModBlocks.SMARAGDANT_CRYSTAL_SLAB)).build(consumer);
		ShapedRecipeBuilder.shapedRecipe(ModBlocks.SMARAGDANT_CRYSTAL_STAIRS, 4).key('#', source).patternLine("#  ").patternLine("## ").patternLine("###").setGroup("end_stone_stairs").addCriterion("has_smaragdant_crystal", hasItem(source)).build(consumer);
		ShapedRecipeBuilder.shapedRecipe(ModBlocks.SMARAGDANT_CRYSTAL_SLAB, 6).key('#', source).patternLine("###").setGroup("end_stone_slabs").addCriterion("has_smaragdant_crystal", hasItem(source)).build(consumer);
		ShapedRecipeBuilder.shapedRecipe(ModBlocks.SMARAGDANT_CRYSTAL_BRICKS_STAIRS, 4).key('#', bricks).patternLine("#  ").patternLine("## ").patternLine("###").setGroup("end_stone_stairs").addCriterion("has_smaragdant_crystal_bricks", hasItem(bricks)).build(consumer);
		ShapedRecipeBuilder.shapedRecipe(ModBlocks.SMARAGDANT_CRYSTAL_BRICKS_SLAB, 6).key('#', bricks).patternLine("###").setGroup("end_stone_slabs").addCriterion("has_smaragdant_crystal_bricks", hasItem(bricks)).build(consumer);
		ShapedRecipeBuilder.shapedRecipe(ModBlocks.SMARAGDANT_CRYSTAL_WALL, 6).key('#', source).patternLine("###").patternLine("###").setGroup("end_wall").addCriterion("has_smaragdant_crystal", hasItem(source)).build(consumer);
		ShapedRecipeBuilder.shapedRecipe(ModBlocks.SMARAGDANT_CRYSTAL_BRICKS_WALL, 6).key('#', bricks).patternLine("###").patternLine("###").setGroup("end_wall").addCriterion("has_smaragdant_crystal_bricks", hasItem(bricks)).build(consumer);
		registerPedestal(ModBlocks.SMARAGDANT_CRYSTAL_PEDESTAL, ModBlocks.SMARAGDANT_CRYSTAL_SLAB, ModBlocks.SMARAGDANT_CRYSTAL_PILLAR, "smaragdant_crystal");
	}

	private static void makeMetalMaterialRecipes(MetalMaterial material)
	{
		Object consumer = null;
		// Base
	    makeIngotAndBlockRecipes(material.block, material.ingot, material.name);
	    ShapedRecipeBuilder.shapedRecipe(material.ingot).key('#', material.nugget).patternLine("###").patternLine("###").patternLine("###").addCriterion("has_" + material.name + "_nugget", hasItem(material.nugget)).build(consumer, rl(material.name + "_ingot_from_" + material.name + "_nuggets"));
	    ShapelessRecipeBuilder.shapelessRecipe(material.nugget, 9).addIngredient(material.ingot).setGroup("end_metal_ingot").addCriterion("has_" + material.name + "_ingot", hasItem(material.ingot)).build(consumer, rl(material.name + "_nuggets_from_ingot"));
	    Item spear = "thallasium".equals(material.name) ? ModItems.THALLASIUM_SPEAR : ModItems.TERMINITE_SPEAR;
	    Item[] recyclable = new Item[] { material.axe, material.boots, material.chestplate, material.hammer, material.helmet,
	            material.hoe, material.leggings, material.pickaxe, spear, material.sword };
	    for (Item gear : recyclable) {
	        GameRegistry.addSmelting(gear, new ItemStack(material.nugget), 0.0F);
	    }

	    // Blocks
	    ShapedRecipeBuilder.shapedRecipe(material.tile, 4).key('#', material.block).patternLine("##").patternLine("##").setGroup("end_metal_tile").addCriterion("has_" + material.name + "_block", hasItem(material.block)).build(consumer);
	    ShapedRecipeBuilder.shapedRecipe(material.stairs, 4).key('#', material.block).patternLine("#  ").patternLine("## ").patternLine("###").setGroup("end_metal_stairs").addCriterion("has_" + material.name + "_block", hasItem(material.block)).build(consumer);
	    ShapedRecipeBuilder.shapedRecipe(material.slab, 6).key('#', material.block).patternLine("###").setGroup("end_metal_slabs").addCriterion("has_" + material.name + "_block", hasItem(material.block)).build(consumer);
	    ShapedRecipeBuilder.shapedRecipe(material.door, 3).key('#', material.ingot).patternLine("##").patternLine("##").patternLine("##").setGroup("end_metal_doors").addCriterion("has_" + material.name + "_ingot", hasItem(material.ingot)).build(consumer);
	    ShapedRecipeBuilder.shapedRecipe(material.trapdoor).key('#', material.ingot).patternLine("##").patternLine("##").setGroup("end_metal_trapdoors").addCriterion("has_" + material.name + "_ingot", hasItem(material.ingot)).build(consumer);
	    ShapedRecipeBuilder.shapedRecipe(material.pressure_plate).key('#', material.ingot).patternLine("##").setGroup("end_metal_plates").addCriterion("has_" + material.name + "_ingot", hasItem(material.ingot)).build(consumer);
	    ShapedRecipeBuilder.shapedRecipe(material.bars, 16).key('#', material.ingot).patternLine("###").patternLine("###").setGroup("end_metal_bars").addCriterion("has_" + material.name + "_ingot", hasItem(material.ingot)).build(consumer);
	    ShapedRecipeBuilder.shapedRecipe(material.chain).key('N', material.nugget).key('#', material.ingot).patternLine("N").patternLine("#").patternLine("N").setGroup("end_metal_chain").addCriterion("has_" + material.name + "_ingot", hasItem(material.ingot)).build(consumer);
	    ShapedRecipeBuilder.shapedRecipe(material.anvil).key('#', material.block).key('I', material.ingot).patternLine("###").patternLine(" I ").patternLine("III").setGroup("end_metal_anvil").addCriterion("has_" + material.name + "_ingot", hasItem(material.ingot)).build(consumer);
	    ShapedRecipeBuilder.shapedRecipe(material.chandelier).key('I', ModItems.LUMECORN_ROD).key('#', material.ingot).patternLine("I#I").patternLine(" # ").setGroup("end_metal_chandelier").addCriterion("has_" + material.name + "_ingot", hasItem(material.ingot)).build(consumer);
	    ShapedRecipeBuilder.shapedRecipe(material.bulb_lantern).key('C', Blocks.IRON_BARS).key('I', material.ingot).key('#', ModItems.GLOWING_BULB).patternLine("C").patternLine("I").patternLine("#").addCriterion("has_glowing_bulb", hasItem(ModItems.GLOWING_BULB)).build(consumer);
	    makeColoredMaterialRecipes(material.bulb_lantern_colored);
	    //ShapedRecipeBuilder.shapedRecipe(Blocks.SMITHING_TABLE).key('I', material.ingot).key('#', ItemTags.PLANKS).patternLine("II").patternLine("##").patternLine("##").addCriterion("has_" + material.name + "_ingot", hasItem(material.ingot)).build(consumer, rl("smithing_table_from_" + material.name + "_ingot"));

	    // Furnace & blast furnace
	    float exp = 0.35f;
	    int smeltTime = 200;
	    int blastTime = smeltTime / 2;
	    if (material.hasOre)
	    {
			GameRegistry.addSmelting(material.ore, new ItemStack( material.ingot, 1, 0) ,exp);
		}

	    // Smithing table
	    makeSmithingRecipe(ItemBlock.getItemFromBlock(material.block), Items.STICK, material.hammer);
		makeSmithingRecipe(material.shovelHead, Items.STICK, material.shovel);
		makeSmithingRecipe(material.axeHead, Items.STICK, material.axe);
		makeSmithingRecipe(material.pickaxeHead, Items.STICK, material.pickaxe);
		makeSmithingRecipe(material.hoeHead, Items.STICK, material.hoe);
		makeSmithingRecipe(material.ingot, Items.STICK, material.swordHandle);
		makeSmithingRecipe(material.swordBlade, material.swordHandle, material.sword);

		// Armor
	    makeHelmetRecipe(material.helmet, material.ingot, material.name);
		makeChestplateRecipe(material.chestplate, material.ingot, material.name);
		makeLeggingsRecipe(material.leggings, material.ingot, material.name);
		makeBootsRecipe(material.boots, material.ingot, material.name);
	}

	private static void makeColoredMaterialRecipes(ColoredMaterial material)
	{
		if (material.craftEight)
		{
			for (EnumDyeColor color : EnumDyeColor.values())
			{
				ShapedRecipeBuilder.shapedRecipe(material.getByColor(color), 8).key('#', material.craftMaterial).key('D', new ItemStack(Items.DYE, 1, color.getDyeDamage())).patternLine("###").patternLine("#D#").patternLine("###").addCriterion("has_" + material.name, hasItem(material.craftMaterial)).build(null);
			}
		}
		else
		{
			for (EnumDyeColor color : EnumDyeColor.values())
			{
				ShapelessRecipeBuilder.shapelessRecipe(material.getByColor(color)).addIngredient(material.craftMaterial).addIngredient(new ItemStack(Items.DYE, 1, color.getDyeDamage())).addCriterion("has_" + material.name, hasItem(material.craftMaterial)).build(null);
			}
		}

	}

	private static void cookFood(Item in, Item out, float exp, int time) {
		GameRegistry.addSmelting(in, new ItemStack(out, 1, 0), exp);
	    }

	private static void makeSmithingRecipe(Item base, Item addition, Item output)
	{
		//SmithingRecipeBuilder.smithingRecipe(Ingredient.fromItems(base), Ingredient.fromItems(addition), output).addCriterion("has_" + addition.getRegistryName().getPath(), hasItem(addition)).build(null, rl(output.getRegistryName().getPath() + "_smithing"));
	}

	private static void makeTemplateCopyRecipe(String name, Item template, Object center, Object ring)
	{
		ShapedRecipeBuilder.shapedRecipe(template, 2)
				.key('#', ring)
				.key('S', template)
				.key('C', center)
				.patternLine("#S#")
				.patternLine("#C#")
				.patternLine("###")
				.addCriterion("has_" + template.getRegistryName().getPath(), hasItem(template))
				.build(null, rl(name));
	}

	private static void makeAnvilSmithingRecipe(String name, Item input, Item output, int level, int damage, int anvilLevel)
	{
		makeAnvilSmithingRecipe(name, input, output, 1, level, damage, anvilLevel);
	}

	private static void makeAnvilSmithingRecipe(String name, Item input, Item output, int inputCount, int level, int damage, int anvilLevel)
	{
		ResourceLocation id = rl(name);
		AnvilSmithingRecipe recipe = new AnvilSmithingRecipe(id, Ingredient.fromItem(input), new ItemStack(output), inputCount, level, damage, anvilLevel);
		ForgeRegistries.RECIPES.register(recipe.setRegistryName(id));
	}

	private static void makeIngotAndBlockRecipes(Block block, Item ingot, String material)
	{
	    ShapedRecipeBuilder.shapedRecipe(block).key('#', ingot).patternLine("###").patternLine("###").patternLine("###").addCriterion("has_" + material + "_ingot", hasItem(ingot)).build(null);
	    ShapelessRecipeBuilder.shapelessRecipe(ingot, 9).addIngredient(block).setGroup(material + "_ingot").addCriterion("has_" + material + "_block", hasItem(block)).build(null, rl(material + "_ingot_from_" + material + "_block"));
	}

	private static void makeHelmetRecipe(Item result, Item ingredient, String material)
	{
		ShapedRecipeBuilder.shapedRecipe(result).key('X', ingredient).patternLine("XXX").patternLine("X X").addCriterion("has_" + material + "_ingot", hasItem(ingredient)).build(null);
	}

	private static void makeChestplateRecipe(Item result, Item ingredient, String material)
	{
		ShapedRecipeBuilder.shapedRecipe(result).key('X', ingredient).patternLine("X X").patternLine("XXX").patternLine("XXX").addCriterion("has_" + material + "_ingot", hasItem(ingredient)).build(null);
	}

	private static void makeLeggingsRecipe(Item result, Item ingredient, String material)
	{
		ShapedRecipeBuilder.shapedRecipe(result).key('X', ingredient).patternLine("XXX").patternLine("X X").patternLine("X X").addCriterion("has_" + material + "_ingot", hasItem(ingredient)).build(null);
	}

	private static void makeBootsRecipe(Item result, Item ingredient, String material)
	{
		ShapedRecipeBuilder.shapedRecipe(result).key('X', ingredient).patternLine("X X").patternLine("X X").addCriterion("has_" + material + "_ingot", hasItem(ingredient)).build(null);
	}

	private static void makeSwordRecipe(Item sword, Item ingredient, String material)
	{
		ShapedRecipeBuilder.shapedRecipe(sword).key('#', Items.STICK).key('X', ingredient).patternLine("X").patternLine("X").patternLine("#").addCriterion("has_" + material + "_ingot", hasItem(ingredient)).build(null);
	}

	private static void makePickaxeRecipe(Item pickaxe, Item ingredient, String material)
	{
		ShapedRecipeBuilder.shapedRecipe(pickaxe).key('#', Items.STICK).key('X', ingredient).patternLine("XXX").patternLine(" # ").patternLine(" # ").addCriterion("has_" + material + "_ingot", hasItem(ingredient)).build(null);
	}

	private static void makeAxeRecipe(Item axe, Item ingredient, String material)
	{
		ShapedRecipeBuilder.shapedRecipe(axe).key('#', Items.STICK).key('X', ingredient).patternLine("XX").patternLine("X#").patternLine(" #").addCriterion("has_" + material + "_ingot", hasItem(ingredient)).build(null);
	}

	private static void makeShovelRecipe(Item shovel, Item ingredient, String material)
	{
		ShapedRecipeBuilder.shapedRecipe(shovel).key('#', Items.STICK).key('X', ingredient).patternLine("X").patternLine("#").patternLine("#").addCriterion("has_" + material + "_ingot", hasItem(ingredient)).build(null);
	}

	private static void makeHoeRecipe(Item hoe, Item ingredient, String material)
	{
		ShapedRecipeBuilder.shapedRecipe(hoe).key('#', Items.STICK).key('X', ingredient).patternLine("XX").patternLine(" #").patternLine(" #").addCriterion("has_" + material + "_ingot", hasItem(ingredient)).build(null);
	}

	private static void makeHammerRecipe(Item hammer, Item ingredient, String material)
	{
		ShapedRecipeBuilder.shapedRecipe(hammer).key('#', Items.STICK).key('X', ingredient).patternLine("X X").patternLine("X#X").patternLine(" # ").addCriterion("has_" + material + "_ingot", hasItem(ingredient)).build(null);
	}

	private static void registerPedestal(Block pedestal, Object slab, Object pillar, String material)
	{
		if (slab == null || pillar == null) return;
		ShapedRecipeBuilder.shapedRecipe(pedestal, 2).key('S', slab).key('#', pillar).patternLine("S").patternLine("#").patternLine("S").addCriterion("has_" + material + "_slab", hasItem(slab)).addCriterion("has_" + material + "_pillar", hasItem(pillar)).build(null);
	}

	private static void registerLantern(Block lantern, Object slab, String material)
	{
		if (slab == null) return;
		ShapedRecipeBuilder.shapedRecipe(lantern).key('S', slab).key('#', ModItems.CRYSTAL_SHARDS).patternLine("S").patternLine("#").patternLine("S").addCriterion("has_" + material + "_slab", hasItem(slab)).addCriterion("has_crystal_shard", hasItem(ModItems.CRYSTAL_SHARDS)).build(null);
	}
}
