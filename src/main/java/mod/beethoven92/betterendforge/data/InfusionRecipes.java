package mod.beethoven92.betterendforge.data;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

import com.canoestudio.retrofutureupdateaquatic.phantom.PhantomContent;
import com.google.common.collect.ImmutableMap;

import mod.beethoven92.betterendforge.BetterEnd;
import mod.beethoven92.betterendforge.common.init.ModBlocks;
import mod.beethoven92.betterendforge.common.init.ModEnchantments;
import mod.beethoven92.betterendforge.common.init.ModItems;
import mod.beethoven92.betterendforge.common.recipes.InfusionRecipe;
import mod.beethoven92.betterendforge.common.rituals.InfusionRitual;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.init.Blocks;
import net.minecraft.init.Enchantments;
import net.minecraft.init.Items;
import net.minecraft.item.EnumDyeColor;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.registry.ForgeRegistries;

public class InfusionRecipes {

	private static ArrayList<InfusionRecipe> recipes;

	public static void init(){
		recipes = new ArrayList<>();
		registerRecipes(recipes::add);
	}

	public static InfusionRecipe findRecipe(InfusionRitual ritual, World world){
		for(InfusionRecipe recipe: recipes){
			if(recipe.matches(ritual.getInvCrafting(), world)){
				return recipe;
			}
		}
		return null;
	}

	private static ResourceLocation rl(String s) {
		return new ResourceLocation(BetterEnd.MOD_ID, s);
	}

	public static void registerRecipes(Consumer<InfusionRecipe> consumer) {

		InfusionRecipe.Builder.create().
				setInput(Items.END_CRYSTAL).
				setOutput(ModItems.ETERNAL_CRYSTAL).
				setTime(250).
				addCatalyst(0, ModItems.ENDER_SHARD).
				addCatalyst(2, ModItems.ENDER_SHARD).
				addCatalyst(4, ModItems.ENDER_SHARD).
				addCatalyst(6, ModItems.ENDER_SHARD).
				addCatalyst(1, ModItems.CRYSTAL_SHARDS).
				addCatalyst(3, ModItems.CRYSTAL_SHARDS).
				addCatalyst(5, ModItems.CRYSTAL_SHARDS).
				addCatalyst(7, ModItems.CRYSTAL_SHARDS).

				build(consumer, rl("eternal_crystal"));

		InfusionRecipe.Builder.create().
				setInput(ModItems.HYDRALUX_PETAL).
				setOutput(ModItems.ENCHANTED_PETAL).
				setTime(75).
				addCatalyst(0, ModItems.CRYSTAL_SHARDS).
				addCatalyst(2, ModItems.CRYSTAL_SHARDS).
				addCatalyst(4, ModItems.CRYSTAL_SHARDS).
				addCatalyst(6, ModItems.CRYSTAL_SHARDS).
				build(consumer, rl("enchanted_petal"));

		Item phantomMembrane = PhantomContent.membrane();
		if (phantomMembrane == null || phantomMembrane == Items.AIR)
		{
			phantomMembrane = ForgeRegistries.ITEMS.getValue(new ResourceLocation("retrofutureupdateaquatic", "phantom_membrane"));
		}
		if (phantomMembrane != null && phantomMembrane != Items.AIR)
		{
			InfusionRecipe.Builder.create().
					setInput(phantomMembrane).
					setOutput(ModItems.ENCHANTED_MEMBRANE).
					setTime(75).
					addCatalyst(0, ModItems.CRYSTAL_SHARDS).
					addCatalyst(2, ModItems.CRYSTAL_SHARDS).
					addCatalyst(4, ModItems.CRYSTAL_SHARDS).
					addCatalyst(6, ModItems.CRYSTAL_SHARDS).
					build(consumer, rl("enchanted_membrane"));
		}

		Item heartOfTheSea = retroItem("retrofutureupdateaquatic", "heart_of_the_sea");
		Item nautilusShell = retroItem("retrofutureupdateaquatic", "nautilus_shell");
		Item turtleScute = retroItem("retrofutureupdateaquatic", "scute");
		if (turtleScute == null)
		{
			turtleScute = retroItem("retrofutureupdateaquatic", "turtle_scute");
		}
		Item ironChain = retroItem("retrofuturecore", "iron_chain");
		if (ironChain == null)
		{
			ironChain = retroItem("retrofuturenetherupdate", "chain");
		}
		Item echoShard = retroItem("retrofuturethewildupdate", "echo_shard");
		Item sculkSensor = retroBlockItem("retrofuturethewildupdate", "sculk_sensor");
		Item sculkVein = retroBlockItem("retrofuturethewildupdate", "sculk_vein");
		Item sculkCatalyst = retroBlockItem("retrofuturethewildupdate", "sculk_catalyst");
		Item soulSoil = retroBlockItem("retrofuturenetherupdate", "soul_soil");
		if (soulSoil == null)
		{
			soulSoil = retroBlockItem("retrofuturecore", "soul_soil");
		}
		Enchantment loyalty = retroEnchantment("loyalty");
		Enchantment impaling = retroEnchantment("impaling");
		Enchantment riptide = retroEnchantment("riptide");
		Enchantment channeling = retroEnchantment("channeling");
		Enchantment multishot = retroEnchantment("multishot");
		Enchantment quickCharge = retroEnchantment("quick_charge");
		Enchantment piercing = retroEnchantment("piercing");
		Enchantment soulSpeed = retroEnchantment("soul_speed");
		Enchantment swiftSneak = retroEnchantment("swift_sneak");

		InfusionRecipe.Builder.create().
				setInput(Item.getItemFromBlock(ModBlocks.FLAVOLITE.polished)).
				setOutput(Item.getItemFromBlock(ModBlocks.FLAVOLITE_RUNED)).
				setTime(100).
				addCatalyst(0, ModItems.CRYSTAL_SHARDS).
				addCatalyst(2, ModItems.CRYSTAL_SHARDS).
				addCatalyst(4, ModItems.CRYSTAL_SHARDS).
				addCatalyst(6, ModItems.CRYSTAL_SHARDS).
				build(consumer, rl("runed_flavolite"));

		InfusionRecipe.Builder.create().
				setInput(ModBlocks.TERMINITE.chestplate).
				setOutput(ModItems.CRYSTALITE_CHESTPLATE).
				setTime(300).
				addCatalyst(1, ModItems.CRYSTAL_SHARDS).
				addCatalyst(3, ModItems.CRYSTAL_SHARDS).
				addCatalyst(5, ModItems.CRYSTAL_SHARDS).
				addCatalyst(7, ModItems.CRYSTAL_SHARDS).
				addCatalyst(0, ModItems.AMBER_GEM).
				build(consumer, rl("crystal_chestplate"));

		InfusionRecipe.Builder.create().
				setInput(Items.ELYTRA).
				setOutput(ModItems.CRYSTAL_ELYTRA).
				setTime(500).
				addCatalyst(1, ModItems.CRYSTAL_SHARDS).
				addCatalyst(3, ModItems.CRYSTAL_SHARDS).
				addCatalyst(5, ModItems.CRYSTAL_SHARDS).
				addCatalyst(7, ModItems.CRYSTAL_SHARDS).
				addCatalyst(2, Items.FEATHER).
				addCatalyst(4, Items.FEATHER).
				addCatalyst(6, Items.FEATHER).
				addCatalyst(0, ModItems.AMBER_GEM).
				build(consumer, rl("crystal_elytra"));

		InfusionRecipe.Builder.create().
				setInput(ModBlocks.TERMINITE.leggings).
				setOutput(ModItems.CRYSTALITE_LEGGINGS).
				setTime(225).
				addCatalyst(2, ModItems.CRYSTAL_SHARDS).
				addCatalyst(4, ModItems.CRYSTAL_SHARDS).
				addCatalyst(6, ModItems.CRYSTAL_SHARDS).
				addCatalyst(0, ModItems.AMBER_GEM).
				build(consumer, rl("crystal_leggings"));

		InfusionRecipe.Builder.create().
				setInput(ModBlocks.TERMINITE.helmet).
				setOutput(ModItems.CRYSTALITE_HELMET).
				setTime(150).
				addCatalyst(2, ModItems.CRYSTAL_SHARDS).
				addCatalyst(6, ModItems.CRYSTAL_SHARDS).
				addCatalyst(0, ModItems.AMBER_GEM).
				build(consumer, rl("crystal_helmet"));

		InfusionRecipe.Builder.create().
				setInput(ModBlocks.TERMINITE.boots).
				setOutput(ModItems.CRYSTALITE_BOOTS).
				setTime(150).
				addCatalyst(2, ModItems.CRYSTAL_SHARDS).
				addCatalyst(6, ModItems.CRYSTAL_SHARDS).
				addCatalyst(0, ModItems.AMBER_GEM).
				build(consumer, rl("crystal_boots"));

		InfusionRecipe.Builder.create().
        setInput(Items.BOOK).
        setOutput(enchBook(Enchantments.PROTECTION, 1)).
        setTime(300).
        addCatalyst(0, ModItems.ENCHANTED_PETAL).
        addCatalyst(4, Items.IRON_CHESTPLATE).
        addCatalyst(1, Items.DYE, EnumDyeColor.BLUE.getDyeDamage()).
        addCatalyst(3, Items.DYE, EnumDyeColor.BLUE.getDyeDamage()).
        addCatalyst(5, Items.DYE, EnumDyeColor.BLUE.getDyeDamage()).
        addCatalyst(7, Items.DYE, EnumDyeColor.BLUE.getDyeDamage()).
        build(consumer, rl("protection_book"));
		
		InfusionRecipe.Builder.create()
		.setInput(Items.BOOK)
		.setOutput(enchBook(Enchantments.FIRE_PROTECTION, 1))
		.addCatalyst(0, ModItems.ENCHANTED_PETAL)
		.addCatalyst(2, Items.BLAZE_ROD)
		.addCatalyst(4, Items.BLAZE_ROD)
		.addCatalyst(6, Items.BLAZE_ROD)
		.addCatalyst(1, Items.DYE, EnumDyeColor.BLUE.getDyeDamage())
		.addCatalyst(3, Items.DYE, EnumDyeColor.BLUE.getDyeDamage())
		.addCatalyst(5, Items.DYE, EnumDyeColor.BLUE.getDyeDamage())
		.addCatalyst(7, Items.DYE, EnumDyeColor.BLUE.getDyeDamage())
		.setGroup("enchantment")
		.setTime(300)
		.build(consumer, rl("fire_protection_book"));
	     
		InfusionRecipe.Builder.create()
		.setInput(Items.BOOK)
		.setOutput(enchBook(Enchantments.FEATHER_FALLING, 1))
		.addCatalyst(0, ModItems.ENCHANTED_PETAL)
		.addCatalyst(2, Items.FEATHER)
		.addCatalyst(4, Items.FEATHER)
		.addCatalyst(6, Items.FEATHER)
		.addCatalyst(1, Items.DYE, EnumDyeColor.BLUE.getDyeDamage())
		.addCatalyst(3, Items.DYE, EnumDyeColor.BLUE.getDyeDamage())
		.addCatalyst(5, Items.DYE, EnumDyeColor.BLUE.getDyeDamage())
		.addCatalyst(7, Items.DYE, EnumDyeColor.BLUE.getDyeDamage())
		.setGroup("enchantment")
		.setTime(300)
		.build(consumer, rl("feather_falling_book"));
	     
		InfusionRecipe.Builder.create()
		.setInput(Items.BOOK)
		.setOutput(enchBook(Enchantments.BLAST_PROTECTION, 1))
		.addCatalyst(0, ModItems.ENCHANTED_PETAL)
		.addCatalyst(2, Blocks.OBSIDIAN)
		.addCatalyst(4, Blocks.OBSIDIAN)
		.addCatalyst(6, Blocks.OBSIDIAN)
		.addCatalyst(1, Items.DYE, EnumDyeColor.BLUE.getDyeDamage())
		.addCatalyst(3, Items.DYE, EnumDyeColor.BLUE.getDyeDamage())
		.addCatalyst(5, Items.DYE, EnumDyeColor.BLUE.getDyeDamage())
		.addCatalyst(7, Items.DYE, EnumDyeColor.BLUE.getDyeDamage())
		.setGroup("enchantment")
		.setTime(300)
		.build(consumer, rl("blast_protection_book"));
	    
		Item projectileProtectionCatalyst = turtleScute != null ? turtleScute : Items.IRON_INGOT;
		InfusionRecipe.Builder.create()
		.setInput(Items.BOOK)
		.setOutput(enchBook(Enchantments.PROJECTILE_PROTECTION, 1))
		.addCatalyst(0, ModItems.ENCHANTED_PETAL)
		.addCatalyst(2, projectileProtectionCatalyst)
		.addCatalyst(4, Items.SHIELD)
		.addCatalyst(6, projectileProtectionCatalyst)
		.addCatalyst(1, Items.DYE, EnumDyeColor.BLUE.getDyeDamage())
		.addCatalyst(3, Items.DYE, EnumDyeColor.BLUE.getDyeDamage())
		.addCatalyst(5, Items.DYE, EnumDyeColor.BLUE.getDyeDamage())
		.addCatalyst(7, Items.DYE, EnumDyeColor.BLUE.getDyeDamage())
		.setGroup("enchantment")
		.setTime(300)
		.build(consumer, rl("projectile_protection_book"));
	    
		Item respirationCatalyst = nautilusShell != null ? nautilusShell : Items.WATER_BUCKET;
		InfusionRecipe.Builder.create()
		.setInput(Items.BOOK)
		.setOutput(enchBook(Enchantments.RESPIRATION, 1))
		.addCatalyst(0, ModItems.ENCHANTED_PETAL)
		.addCatalyst(2, respirationCatalyst)
		.addCatalyst(4, respirationCatalyst)
		.addCatalyst(6, respirationCatalyst)
		.addCatalyst(1, Items.DYE, EnumDyeColor.BLUE.getDyeDamage())
		.addCatalyst(3, Items.DYE, EnumDyeColor.BLUE.getDyeDamage())
		.addCatalyst(5, Items.DYE, EnumDyeColor.BLUE.getDyeDamage())
		.addCatalyst(7, Items.DYE, EnumDyeColor.BLUE.getDyeDamage())
		.setGroup("enchantment")
		.setTime(300)
		.build(consumer, rl("respiration_book"));
	    
		InfusionRecipe.Builder.create()
		.setInput(Items.BOOK)
		.setOutput(enchBook(Enchantments.AQUA_AFFINITY, 1))
		.addCatalyst(0, ModItems.ENCHANTED_PETAL)
		.addCatalyst(2, Items.PRISMARINE_CRYSTALS)
		.addCatalyst(4, Items.PRISMARINE_CRYSTALS)
		.addCatalyst(6, Items.PRISMARINE_CRYSTALS)
		.addCatalyst(1, Items.DYE, EnumDyeColor.BLUE.getDyeDamage())
		.addCatalyst(3, Items.DYE, EnumDyeColor.BLUE.getDyeDamage())
		.addCatalyst(5, Items.DYE, EnumDyeColor.BLUE.getDyeDamage())
		.addCatalyst(7, Items.DYE, EnumDyeColor.BLUE.getDyeDamage())
		.setGroup("enchantment")
		.setTime(300)
		.build(consumer, rl("aqua_affinity_book"));
	    
		InfusionRecipe.Builder.create()
		.setInput(Items.BOOK)
		.setOutput(enchBook(Enchantments.THORNS, 1))
		.addCatalyst(0, ModItems.ENCHANTED_PETAL)
		.addCatalyst(2, Blocks.CACTUS)
		.addCatalyst(4, Blocks.CACTUS)
		.addCatalyst(6, Blocks.CACTUS)
		.addCatalyst(1, Items.DYE, EnumDyeColor.BLUE.getDyeDamage())
		.addCatalyst(3, Items.DYE, EnumDyeColor.BLUE.getDyeDamage())
		.addCatalyst(5, Items.DYE, EnumDyeColor.BLUE.getDyeDamage())
		.addCatalyst(7, Items.DYE, EnumDyeColor.BLUE.getDyeDamage())
		.setGroup("enchantment")
		.setTime(300)
		.build(consumer, rl("thorns_book"));
	    
		InfusionRecipe.Builder.create()
		.setInput(Items.BOOK)
		.setOutput(enchBook(Enchantments.DEPTH_STRIDER, 1))
		.addCatalyst(0, ModItems.ENCHANTED_PETAL)
		.addCatalyst(2, Blocks.WATERLILY)
		.addCatalyst(4, ModBlocks.END_LILY_SEED)
		.addCatalyst(6, Blocks.WATERLILY)
		.addCatalyst(1, Items.DYE, EnumDyeColor.BLUE.getDyeDamage())
		.addCatalyst(3, Items.DYE, EnumDyeColor.BLUE.getDyeDamage())
		.addCatalyst(5, Items.DYE, EnumDyeColor.BLUE.getDyeDamage())
		.addCatalyst(7, Items.DYE, EnumDyeColor.BLUE.getDyeDamage())
		.setGroup("enchantment")
		.setTime(300)
		.build(consumer, rl("depth_strider_book"));
	    
		InfusionRecipe.Builder.create()
		.setInput(Items.BOOK)
		.setOutput(enchBook(Enchantments.FROST_WALKER, 1))
		.addCatalyst(0, ModItems.ENCHANTED_PETAL)
		.addCatalyst(4, ModBlocks.ANCIENT_EMERALD_ICE)
		.addCatalyst(1, Items.DYE, EnumDyeColor.BLUE.getDyeDamage())
		.addCatalyst(3, Items.DYE, EnumDyeColor.BLUE.getDyeDamage())
		.addCatalyst(5, Items.DYE, EnumDyeColor.BLUE.getDyeDamage())
		.addCatalyst(7, Items.DYE, EnumDyeColor.BLUE.getDyeDamage())
		.setGroup("enchantment")
		.setTime(300)
		.build(consumer, rl("frost_walker_book"));
	    
		if (soulSpeed != null)
		{
			ItemStack soulCatalystA = new ItemStack(Blocks.SOUL_SAND);
			if (soulSoil != null)
			{
				InfusionRecipe.Builder.create()
				.setInput(Items.BOOK)
				.setOutput(enchBook(soulSpeed, 1))
				.addCatalyst(0, ModItems.ENCHANTED_PETAL)
				.addCatalyst(2, soulCatalystA, new ItemStack(soulSoil))
				.addCatalyst(4, soulCatalystA, new ItemStack(soulSoil))
				.addCatalyst(6, soulCatalystA, new ItemStack(soulSoil))
				.addCatalyst(1, Items.DYE, EnumDyeColor.BLUE.getDyeDamage())
				.addCatalyst(3, Items.DYE, EnumDyeColor.BLUE.getDyeDamage())
				.addCatalyst(5, Items.DYE, EnumDyeColor.BLUE.getDyeDamage())
				.addCatalyst(7, Items.DYE, EnumDyeColor.BLUE.getDyeDamage())
				.setGroup("enchantment")
				.setTime(300)
				.build(consumer, rl("soul_speed_book"));
			}
			else
			{
				InfusionRecipe.Builder.create()
				.setInput(Items.BOOK)
				.setOutput(enchBook(soulSpeed, 1))
				.addCatalyst(0, ModItems.ENCHANTED_PETAL)
				.addCatalyst(2, Blocks.SOUL_SAND)
				.addCatalyst(4, Blocks.SOUL_SAND)
				.addCatalyst(6, Blocks.SOUL_SAND)
				.addCatalyst(1, Items.DYE, EnumDyeColor.BLUE.getDyeDamage())
				.addCatalyst(3, Items.DYE, EnumDyeColor.BLUE.getDyeDamage())
				.addCatalyst(5, Items.DYE, EnumDyeColor.BLUE.getDyeDamage())
				.addCatalyst(7, Items.DYE, EnumDyeColor.BLUE.getDyeDamage())
				.setGroup("enchantment")
				.setTime(300)
				.build(consumer, rl("soul_speed_book"));
			}
		}
	    
		net.minecraft.item.Item sharpnessCatalyst = net.minecraftforge.fml.common.registry.ForgeRegistries.ITEMS.getValue(
				new net.minecraft.util.ResourceLocation("retrofuturenetherupdate", "netherite_scrap"));
		if (sharpnessCatalyst == null)
		{
			sharpnessCatalyst = Items.IRON_SWORD;
		}
		InfusionRecipe.Builder.create()
		.setInput(Items.BOOK)
		.setOutput(enchBook(Enchantments.SHARPNESS, 1))
		.addCatalyst(0, ModItems.ENCHANTED_PETAL)
		.addCatalyst(4, sharpnessCatalyst)
		.addCatalyst(1, Items.DYE, EnumDyeColor.BLUE.getDyeDamage())
		.addCatalyst(3, Items.DYE, EnumDyeColor.BLUE.getDyeDamage())
		.addCatalyst(5, Items.DYE, EnumDyeColor.BLUE.getDyeDamage())
		.addCatalyst(7, Items.DYE, EnumDyeColor.BLUE.getDyeDamage())
		.setGroup("enchantment")
		.setTime(300)
		.build(consumer, rl("sharpness_book"));
	    
		InfusionRecipe.Builder.create()
		.setInput(Items.BOOK)
		.setOutput(enchBook(Enchantments.SMITE, 1))
		.addCatalyst(0, ModItems.ENCHANTED_PETAL)
		.addCatalyst(2, Blocks.YELLOW_FLOWER)
		.addCatalyst(4, Items.GOLD_INGOT)
		.addCatalyst(6, Blocks.YELLOW_FLOWER)
		.addCatalyst(1, Items.DYE, EnumDyeColor.BLUE.getDyeDamage())
		.addCatalyst(3, Items.DYE, EnumDyeColor.BLUE.getDyeDamage())
		.addCatalyst(5, Items.DYE, EnumDyeColor.BLUE.getDyeDamage())
		.addCatalyst(7, Items.DYE, EnumDyeColor.BLUE.getDyeDamage())
		.setGroup("enchantment")
		.setTime(300)
		.build(consumer, rl("smite_book"));
	    
		InfusionRecipe.Builder.create()
		.setInput(Items.BOOK)
		.setOutput(enchBook(Enchantments.BANE_OF_ARTHROPODS, 1))
		.addCatalyst(0, ModItems.ENCHANTED_PETAL)
		.addCatalyst(2, Items.FERMENTED_SPIDER_EYE)
		.addCatalyst(4, Items.IRON_INGOT)
		.addCatalyst(6, Items.FERMENTED_SPIDER_EYE)
		.addCatalyst(1, Items.DYE, EnumDyeColor.BLUE.getDyeDamage())
		.addCatalyst(3, Items.DYE, EnumDyeColor.BLUE.getDyeDamage())
		.addCatalyst(5, Items.DYE, EnumDyeColor.BLUE.getDyeDamage())
		.addCatalyst(7, Items.DYE, EnumDyeColor.BLUE.getDyeDamage())
		.setGroup("enchantment")
		.setTime(300)
		.build(consumer, rl("bane_of_arthropods_book"));
	    
		InfusionRecipe.Builder.create()
		.setInput(Items.BOOK)
		.setOutput(enchBook(Enchantments.KNOCKBACK, 1))
		.addCatalyst(0, ModItems.ENCHANTED_PETAL)
		.addCatalyst(2, Items.REDSTONE)
		.addCatalyst(4, Blocks.PISTON)
		.addCatalyst(6, Items.REDSTONE)
		.addCatalyst(1, Items.DYE, EnumDyeColor.BLUE.getDyeDamage())
		.addCatalyst(3, Items.DYE, EnumDyeColor.BLUE.getDyeDamage())
		.addCatalyst(5, Items.DYE, EnumDyeColor.BLUE.getDyeDamage())
		.addCatalyst(7, Items.DYE, EnumDyeColor.BLUE.getDyeDamage())
		.setGroup("enchantment")
		.setTime(300)
		.build(consumer, rl("knockback_book"));
	    
		InfusionRecipe.Builder.create()
		.setInput(Items.BOOK)
		.setOutput(enchBook(Enchantments.FIRE_ASPECT, 1))
		.addCatalyst(0, ModItems.ENCHANTED_PETAL)
		.addCatalyst(2, Items.BLAZE_POWDER)
		.addCatalyst(4, Items.MAGMA_CREAM)
		.addCatalyst(6, Items.BLAZE_POWDER)
		.addCatalyst(1, Items.DYE, EnumDyeColor.BLUE.getDyeDamage())
		.addCatalyst(3, Items.DYE, EnumDyeColor.BLUE.getDyeDamage())
		.addCatalyst(5, Items.DYE, EnumDyeColor.BLUE.getDyeDamage())
		.addCatalyst(7, Items.DYE, EnumDyeColor.BLUE.getDyeDamage())
		.setGroup("enchantment")
		.setTime(300)
		.build(consumer, rl("fire_aspect_book"));
	    
		InfusionRecipe.Builder.create()
		.setInput(Items.BOOK)
		.setOutput(enchBook(Enchantments.LOOTING, 1))
		.addCatalyst(0, ModItems.ENCHANTED_PETAL)
		.addCatalyst(2, Items.EMERALD)
		.addCatalyst(4, Items.GOLD_INGOT)
		.addCatalyst(6, Items.EMERALD)
		.addCatalyst(1, Items.DYE, EnumDyeColor.BLUE.getDyeDamage())
		.addCatalyst(3, Items.DYE, EnumDyeColor.BLUE.getDyeDamage())
		.addCatalyst(5, Items.DYE, EnumDyeColor.BLUE.getDyeDamage())
		.addCatalyst(7, Items.DYE, EnumDyeColor.BLUE.getDyeDamage())
		.setGroup("enchantment")
		.setTime(300)
		.build(consumer, rl("looting_book"));
	    
		InfusionRecipe.Builder.create()
		.setInput(Items.BOOK)
		.setOutput(enchBook(Enchantments.SWEEPING, 1))
		.addCatalyst(0, ModItems.ENCHANTED_PETAL)
		.addCatalyst(2, Items.GOLDEN_SWORD)
		.addCatalyst(4, Items.IRON_SWORD)
		.addCatalyst(6, Items.GOLDEN_SWORD)
		.addCatalyst(1, Items.DYE, EnumDyeColor.BLUE.getDyeDamage())
		.addCatalyst(3, Items.DYE, EnumDyeColor.BLUE.getDyeDamage())
		.addCatalyst(5, Items.DYE, EnumDyeColor.BLUE.getDyeDamage())
		.addCatalyst(7, Items.DYE, EnumDyeColor.BLUE.getDyeDamage())
		.setGroup("enchantment")
		.setTime(300)
		.build(consumer, rl("sweeping_book"));
	    
		InfusionRecipe.Builder.create()
		.setInput(Items.BOOK)
		.setOutput(enchBook(Enchantments.EFFICIENCY, 1))
		.addCatalyst(0, ModItems.ENCHANTED_PETAL)
		.addCatalyst(2, ModItems.AMBER_GEM)
		.addCatalyst(4, ModItems.AMBER_GEM)
		.addCatalyst(6, ModItems.AMBER_GEM)
		.addCatalyst(1, Items.DYE, EnumDyeColor.BLUE.getDyeDamage())
		.addCatalyst(3, Items.DYE, EnumDyeColor.BLUE.getDyeDamage())
		.addCatalyst(5, Items.DYE, EnumDyeColor.BLUE.getDyeDamage())
		.addCatalyst(7, Items.DYE, EnumDyeColor.BLUE.getDyeDamage())
		.setGroup("enchantment")
		.setTime(300)
		.build(consumer, rl("efficiency_book"));
	    
		InfusionRecipe.Builder.create()
		.setInput(Items.BOOK)
		.setOutput(enchBook(Enchantments.SILK_TOUCH, 1))
		.addCatalyst(0, ModItems.ENCHANTED_PETAL)
		.addCatalyst(2, Blocks.WEB)
		.addCatalyst(4, ModItems.ETERNAL_CRYSTAL)
		.addCatalyst(6, Blocks.WEB)
		.addCatalyst(1, Items.DYE, EnumDyeColor.BLUE.getDyeDamage())
		.addCatalyst(3, Items.DYE, EnumDyeColor.BLUE.getDyeDamage())
		.addCatalyst(5, Items.DYE, EnumDyeColor.BLUE.getDyeDamage())
		.addCatalyst(7, Items.DYE, EnumDyeColor.BLUE.getDyeDamage())
		.setGroup("enchantment")
		.setTime(375)
		.build(consumer, rl("silk_touch_book"));
	    
		InfusionRecipe.Builder.create()
		.setInput(Items.BOOK)
		.setOutput(enchBook(Enchantments.UNBREAKING, 1))
		.addCatalyst(0, ModItems.ENCHANTED_PETAL)
		.addCatalyst(2, Items.DIAMOND)
		.addCatalyst(4, Items.DIAMOND)
		.addCatalyst(6, Items.DIAMOND)
		.addCatalyst(1, Items.DYE, EnumDyeColor.BLUE.getDyeDamage())
		.addCatalyst(3, Items.DYE, EnumDyeColor.BLUE.getDyeDamage())
		.addCatalyst(5, Items.DYE, EnumDyeColor.BLUE.getDyeDamage())
		.addCatalyst(7, Items.DYE, EnumDyeColor.BLUE.getDyeDamage())
		.setGroup("enchantment")
		.setTime(300)
		.build(consumer, rl("unbreaking_book"));
	    
		InfusionRecipe.Builder.create()
		.setInput(Items.BOOK)
		.setOutput(enchBook(Enchantments.FORTUNE, 1))
		.addCatalyst(0, ModItems.ENCHANTED_PETAL)
		.addCatalyst(2, Items.EMERALD)
		.addCatalyst(4, Items.RABBIT_FOOT)
		.addCatalyst(6, Items.EMERALD)
		.addCatalyst(1, Items.DYE, EnumDyeColor.BLUE.getDyeDamage())
		.addCatalyst(3, Items.DYE, EnumDyeColor.BLUE.getDyeDamage())
		.addCatalyst(5, Items.DYE, EnumDyeColor.BLUE.getDyeDamage())
		.addCatalyst(7, Items.DYE, EnumDyeColor.BLUE.getDyeDamage())
		.setGroup("enchantment")
		.setTime(300)
		.build(consumer, rl("fortune_book"));
	    
		InfusionRecipe.Builder.create()
		.setInput(Items.BOOK)
		.setOutput(enchBook(Enchantments.POWER, 1))
		.addCatalyst(0, ModItems.ENCHANTED_PETAL)
		.addCatalyst(2, ModItems.AMBER_GEM)
		.addCatalyst(4, Items.DIAMOND_SWORD)
		.addCatalyst(6, ModItems.AMBER_GEM)
		.addCatalyst(1, Items.DYE, EnumDyeColor.BLUE.getDyeDamage())
		.addCatalyst(3, Items.DYE, EnumDyeColor.BLUE.getDyeDamage())
		.addCatalyst(5, Items.DYE, EnumDyeColor.BLUE.getDyeDamage())
		.addCatalyst(7, Items.DYE, EnumDyeColor.BLUE.getDyeDamage())
		.setGroup("enchantment")
		.setTime(300)
		.build(consumer, rl("power_book"));
	    
		InfusionRecipe.Builder.create()
		.setInput(Items.BOOK)
		.setOutput(enchBook(Enchantments.PUNCH, 1))
		.addCatalyst(0, ModItems.ENCHANTED_PETAL)
		.addCatalyst(2, Items.CHORUS_FRUIT_POPPED)
		.addCatalyst(4, Items.SPECTRAL_ARROW)
		.addCatalyst(6, Items.CHORUS_FRUIT_POPPED)
		.addCatalyst(1, Items.DYE, EnumDyeColor.BLUE.getDyeDamage())
		.addCatalyst(3, Items.DYE, EnumDyeColor.BLUE.getDyeDamage())
		.addCatalyst(5, Items.DYE, EnumDyeColor.BLUE.getDyeDamage())
		.addCatalyst(7, Items.DYE, EnumDyeColor.BLUE.getDyeDamage())
		.setGroup("enchantment")
		.setTime(300)
		.build(consumer, rl("punch_book"));
	    
		InfusionRecipe.Builder.create()
		.setInput(Items.BOOK)
		.setOutput(enchBook(Enchantments.FLAME, 1))
		.addCatalyst(0, ModItems.ENCHANTED_PETAL)
		.addCatalyst(2, Items.BLAZE_POWDER)
		.addCatalyst(4, Items.SPECTRAL_ARROW)
		.addCatalyst(6, Items.BLAZE_POWDER)
		.addCatalyst(1, Items.DYE, EnumDyeColor.BLUE.getDyeDamage())
		.addCatalyst(3, Items.DYE, EnumDyeColor.BLUE.getDyeDamage())
		.addCatalyst(5, Items.DYE, EnumDyeColor.BLUE.getDyeDamage())
		.addCatalyst(7, Items.DYE, EnumDyeColor.BLUE.getDyeDamage())
		.setGroup("enchantment")
		.setTime(300)
		.build(consumer, rl("flame_book"));
	    
		InfusionRecipe.Builder.create()
		.setInput(Items.BOOK)
		.setOutput(enchBook(Enchantments.INFINITY, 1))
		.addCatalyst(0, ModItems.ENCHANTED_PETAL)
		.addCatalyst(2, Items.SPECTRAL_ARROW)
		.addCatalyst(4, ModItems.ETERNAL_CRYSTAL)
		.addCatalyst(6, Items.SPECTRAL_ARROW)
		.addCatalyst(1, Items.DYE, EnumDyeColor.BLUE.getDyeDamage())
		.addCatalyst(3, Items.DYE, EnumDyeColor.BLUE.getDyeDamage())
		.addCatalyst(5, Items.DYE, EnumDyeColor.BLUE.getDyeDamage())
		.addCatalyst(7, Items.DYE, EnumDyeColor.BLUE.getDyeDamage())
		.setGroup("enchantment")
		.setTime(375)
		.build(consumer, rl("infinity_book"));
	    
		InfusionRecipe.Builder.create()
		.setInput(Items.BOOK)
		.setOutput(enchBook(Enchantments.LUCK_OF_THE_SEA, 1))
		.addCatalyst(0, ModItems.ENCHANTED_PETAL)
		.addCatalyst(2, Items.EMERALD)
		.addCatalyst(4, Items.FISHING_ROD)
		.addCatalyst(6, Items.EMERALD)
		.addCatalyst(1, Items.DYE, EnumDyeColor.BLUE.getDyeDamage())
		.addCatalyst(3, Items.DYE, EnumDyeColor.BLUE.getDyeDamage())
		.addCatalyst(5, Items.DYE, EnumDyeColor.BLUE.getDyeDamage())
		.addCatalyst(7, Items.DYE, EnumDyeColor.BLUE.getDyeDamage())
		.setGroup("enchantment")
		.setTime(300)
		.build(consumer, rl("luck_of_sea_book"));
	    
		InfusionRecipe.Builder.create()
		.setInput(Items.BOOK)
		.setOutput(enchBook(Enchantments.LURE, 1))
		.addCatalyst(0, ModItems.ENCHANTED_PETAL)
		.addCatalyst(2, Items.GOLD_NUGGET)
		.addCatalyst(4, Items.FISHING_ROD)
		.addCatalyst(6, Items.GOLD_NUGGET)
		.addCatalyst(1, Items.DYE, EnumDyeColor.BLUE.getDyeDamage())
		.addCatalyst(3, Items.DYE, EnumDyeColor.BLUE.getDyeDamage())
		.addCatalyst(5, Items.DYE, EnumDyeColor.BLUE.getDyeDamage())
		.addCatalyst(7, Items.DYE, EnumDyeColor.BLUE.getDyeDamage())
		.setGroup("enchantment")
		.setTime(300)
		.build(consumer, rl("lure_book"));
	    
		if (loyalty != null && heartOfTheSea != null)
		{
			InfusionRecipe.Builder.create()
			.setInput(Items.BOOK)
			.setOutput(enchBook(loyalty, 1))
			.addCatalyst(0, ModItems.ENCHANTED_PETAL)
			.addCatalyst(2, Items.ENDER_EYE)
			.addCatalyst(4, heartOfTheSea)
			.addCatalyst(6, Items.ENDER_EYE)
			.addCatalyst(1, Items.DYE, EnumDyeColor.BLUE.getDyeDamage())
			.addCatalyst(3, Items.DYE, EnumDyeColor.BLUE.getDyeDamage())
			.addCatalyst(5, Items.DYE, EnumDyeColor.BLUE.getDyeDamage())
			.addCatalyst(7, Items.DYE, EnumDyeColor.BLUE.getDyeDamage())
			.setGroup("enchantment")
			.setTime(375)
			.build(consumer, rl("loyalty_book"));
		}

		if (impaling != null)
		{
			InfusionRecipe.Builder.create()
			.setInput(Items.BOOK)
			.setOutput(enchBook(impaling, 1))
			.addCatalyst(0, ModItems.ENCHANTED_PETAL)
			.addCatalyst(2, Items.PRISMARINE_SHARD)
			.addCatalyst(4, Items.IRON_SWORD)
			.addCatalyst(6, Items.PRISMARINE_SHARD)
			.addCatalyst(1, Items.DYE, EnumDyeColor.BLUE.getDyeDamage())
			.addCatalyst(3, Items.DYE, EnumDyeColor.BLUE.getDyeDamage())
			.addCatalyst(5, Items.DYE, EnumDyeColor.BLUE.getDyeDamage())
			.addCatalyst(7, Items.DYE, EnumDyeColor.BLUE.getDyeDamage())
			.setGroup("enchantment")
			.setTime(300)
			.build(consumer, rl("impaling_book"));
		}

		if (riptide != null && heartOfTheSea != null)
		{
			InfusionRecipe.Builder.create()
			.setInput(Items.BOOK)
			.setOutput(enchBook(riptide, 1))
			.addCatalyst(0, ModItems.ENCHANTED_PETAL)
			.addCatalyst(2, Items.LEAD)
			.addCatalyst(4, heartOfTheSea)
			.addCatalyst(6, Items.LEAD)
			.addCatalyst(1, Items.DYE, EnumDyeColor.BLUE.getDyeDamage())
			.addCatalyst(3, Items.DYE, EnumDyeColor.BLUE.getDyeDamage())
			.addCatalyst(5, Items.DYE, EnumDyeColor.BLUE.getDyeDamage())
			.addCatalyst(7, Items.DYE, EnumDyeColor.BLUE.getDyeDamage())
			.setGroup("enchantment")
			.setTime(375)
			.build(consumer, rl("riptide_book"));
		}

		Item channelingChain = ironChain != null ? ironChain : Item.getItemFromBlock(Blocks.IRON_BARS);
		if (channeling != null && heartOfTheSea != null)
		{
			InfusionRecipe.Builder.create()
			.setInput(Items.BOOK)
			.setOutput(enchBook(channeling, 1))
			.addCatalyst(0, ModItems.ENCHANTED_PETAL)
			.addCatalyst(2, channelingChain)
			.addCatalyst(4, heartOfTheSea)
			.addCatalyst(6, channelingChain)
			.addCatalyst(1, Items.DYE, EnumDyeColor.BLUE.getDyeDamage())
			.addCatalyst(3, Items.DYE, EnumDyeColor.BLUE.getDyeDamage())
			.addCatalyst(5, Items.DYE, EnumDyeColor.BLUE.getDyeDamage())
			.addCatalyst(7, Items.DYE, EnumDyeColor.BLUE.getDyeDamage())
			.setGroup("enchantment")
			.setTime(375)
			.build(consumer, rl("channeling_book"));
		}

		if (multishot != null)
		{
			InfusionRecipe.Builder.create()
			.setInput(Items.BOOK)
			.setOutput(enchBook(multishot, 1))
			.addCatalyst(0, ModItems.ENCHANTED_PETAL)
			.addCatalyst(2, Items.ARROW)
			.addCatalyst(4, Items.SPECTRAL_ARROW)
			.addCatalyst(6, Items.ARROW)
			.addCatalyst(1, Items.DYE, EnumDyeColor.BLUE.getDyeDamage())
			.addCatalyst(3, Items.DYE, EnumDyeColor.BLUE.getDyeDamage())
			.addCatalyst(5, Items.DYE, EnumDyeColor.BLUE.getDyeDamage())
			.addCatalyst(7, Items.DYE, EnumDyeColor.BLUE.getDyeDamage())
			.setGroup("enchantment")
			.setTime(300)
			.build(consumer, rl("multishot_book"));
		}

		if (quickCharge != null)
		{
			InfusionRecipe.Builder.create()
			.setInput(Items.BOOK)
			.setOutput(enchBook(quickCharge, 1))
			.addCatalyst(0, ModItems.ENCHANTED_PETAL)
			.addCatalyst(2, Items.QUARTZ)
			.addCatalyst(4, Items.GLOWSTONE_DUST)
			.addCatalyst(6, Items.QUARTZ)
			.addCatalyst(1, Items.DYE, EnumDyeColor.BLUE.getDyeDamage())
			.addCatalyst(3, Items.DYE, EnumDyeColor.BLUE.getDyeDamage())
			.addCatalyst(5, Items.DYE, EnumDyeColor.BLUE.getDyeDamage())
			.addCatalyst(7, Items.DYE, EnumDyeColor.BLUE.getDyeDamage())
			.setGroup("enchantment")
			.setTime(300)
			.build(consumer, rl("quick_charge_book"));
		}

		if (piercing != null)
		{
			InfusionRecipe.Builder.create()
			.setInput(Items.BOOK)
			.setOutput(enchBook(piercing, 1))
			.addCatalyst(0, ModItems.ENCHANTED_PETAL)
			.addCatalyst(2, Items.GLOWSTONE_DUST)
			.addCatalyst(4, Items.SPECTRAL_ARROW)
			.addCatalyst(6, Items.GLOWSTONE_DUST)
			.addCatalyst(1, Items.DYE, EnumDyeColor.BLUE.getDyeDamage())
			.addCatalyst(3, Items.DYE, EnumDyeColor.BLUE.getDyeDamage())
			.addCatalyst(5, Items.DYE, EnumDyeColor.BLUE.getDyeDamage())
			.addCatalyst(7, Items.DYE, EnumDyeColor.BLUE.getDyeDamage())
			.setGroup("enchantment")
			.setTime(300)
			.build(consumer, rl("piercing_book"));
		}
	    
		InfusionRecipe.Builder.create()
		.setInput(Items.BOOK)
		.setOutput(enchBook(Enchantments.MENDING, 1))
		.addCatalyst(0, ModItems.ENCHANTED_PETAL)
		.addCatalyst(2, Items.EXPERIENCE_BOTTLE)
		.addCatalyst(4, Blocks.ANVIL)
		.addCatalyst(6, Items.EXPERIENCE_BOTTLE)
		.addCatalyst(1, Items.DYE, EnumDyeColor.BLUE.getDyeDamage())
		.addCatalyst(3, Items.DYE, EnumDyeColor.BLUE.getDyeDamage())
		.addCatalyst(5, Items.DYE, EnumDyeColor.BLUE.getDyeDamage())
		.addCatalyst(7, Items.DYE, EnumDyeColor.BLUE.getDyeDamage())
		.setGroup("enchantment")
		.setTime(375)
		.build(consumer, rl("mending_book"));

		if (swiftSneak != null && sculkSensor != null && sculkVein != null && sculkCatalyst != null)
		{
			InfusionRecipe.Builder.create()
			.setInput(Items.BOOK)
			.setOutput(enchBook(swiftSneak, 1))
			.addCatalyst(0, ModItems.ETERNAL_CRYSTAL)
			.addCatalyst(2, sculkSensor)
			.addCatalyst(4, sculkCatalyst)
			.addCatalyst(6, sculkSensor)
			.addCatalyst(1, sculkVein)
			.addCatalyst(7, sculkVein)
			.addCatalyst(3, ModItems.ENCHANTED_PETAL)
			.addCatalyst(5, ModItems.ENCHANTED_PETAL)
			.setGroup("enchantment")
			.setTime(500)
			.build(consumer, rl("swift_sneak_book"));
		}

		if (echoShard != null)
		{
			InfusionRecipe.Builder.create()
			.setInput(Items.BOOK)
			.setOutput(enchBook(ModEnchantments.RESONANCE, 1))
			.addCatalyst(0, ModItems.ENCHANTED_PETAL)
			.addCatalyst(2, echoShard)
			.addCatalyst(4, echoShard)
			.addCatalyst(6, echoShard)
			.addCatalyst(1, Items.DYE, EnumDyeColor.BLUE.getDyeDamage())
			.addCatalyst(3, Items.DYE, EnumDyeColor.BLUE.getDyeDamage())
			.addCatalyst(5, Items.DYE, EnumDyeColor.BLUE.getDyeDamage())
			.addCatalyst(7, Items.DYE, EnumDyeColor.BLUE.getDyeDamage())
			.setGroup("enchantment")
			.setTime(300)
			.build(consumer, rl("resonance_1_book"));
		}
	}
	
	private static Item retroItem(String namespace, String path) {
		Item item = ForgeRegistries.ITEMS.getValue(new ResourceLocation(namespace, path));
		return item == null || item == Items.AIR ? null : item;
	}

	private static Item retroBlockItem(String namespace, String path) {
		net.minecraft.block.Block block = ForgeRegistries.BLOCKS.getValue(new ResourceLocation(namespace, path));
		if (block == null || block == Blocks.AIR) {
			return null;
		}
		Item item = Item.getItemFromBlock(block);
		return item == null || item == Items.AIR ? null : item;
	}

	private static Enchantment retroEnchantment(String path) {
		Enchantment enchantment = ForgeRegistries.ENCHANTMENTS.getValue(new ResourceLocation("minecraft", path));
		if (enchantment == null) {
			enchantment = ForgeRegistries.ENCHANTMENTS.getValue(new ResourceLocation("retrofuturenetherupdate", path));
		}
		if (enchantment == null) {
			enchantment = ForgeRegistries.ENCHANTMENTS.getValue(new ResourceLocation("retrofuturevillageandpillage", path));
		}
		return enchantment;
	}

	private static ItemStack enchBook(Enchantment enchantment, int level) {
		ItemStack book = new ItemStack(Items.ENCHANTED_BOOK);
		EnchantmentHelper.setEnchantments(ImmutableMap.of(enchantment, level), book);
		return book;
	}

    public static List<InfusionRecipe> getRecipes() {
		return recipes;
    }
}
