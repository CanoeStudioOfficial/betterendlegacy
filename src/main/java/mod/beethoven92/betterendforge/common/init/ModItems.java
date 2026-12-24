package mod.beethoven92.betterendforge.common.init;

import java.util.ArrayList;
import java.util.function.Supplier;

import com.canoestudio.retrofuturetrickytrials.spear.SpearTier;

import mod.beethoven92.betterendforge.BetterEnd;
import mod.beethoven92.betterendforge.common.block.material.ColoredMaterial;
import mod.beethoven92.betterendforge.common.block.material.StoneMaterial;
import mod.beethoven92.betterendforge.common.entity.CubozoaEntity;
import mod.beethoven92.betterendforge.common.entity.EndFishEntity;
import mod.beethoven92.betterendforge.common.item.*;
import mod.beethoven92.betterendforge.common.util.ModMathHelper;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.*;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.SoundEvent;
import net.minecraftforge.client.event.ModelRegistryEvent;
import net.minecraftforge.client.model.ModelLoader;
import net.minecraftforge.common.IRarity;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

@Mod.EventBusSubscriber(modid = BetterEnd.MOD_ID)
public class ModItems 
{
	public static final ArrayList<Item> ITEMS = new ArrayList<>();//DeferredRegister.create(ForgeRegistries.ITEMS, BetterEnd.MOD_ID);
	
	// MATERIAL ITEMS
	public final static Item AETERNIUM_INGOT = registerItem("aeternium_ingot",() -> new Item().setCreativeTab(ModCreativeTabs.CREATIVE_TAB));
	public final static Item AETERNIUM_FORGED_PLATE = registerItem("aeternium_forged_plate", () -> new Item().setCreativeTab(ModCreativeTabs.CREATIVE_TAB));
	public final static Item TERMINITE_FORGED_PLATE = registerItem("terminite_forged_plate", () -> new Item().setCreativeTab(ModCreativeTabs.CREATIVE_TAB));
	public final static Item THALLASIUM_FORGED_PLATE = registerItem("thallasium_forged_plate", () -> new Item().setCreativeTab(ModCreativeTabs.CREATIVE_TAB));
	public final static Item THALLASIUM_RAW = registerItem("thallasium_raw", () -> new Item().setCreativeTab(ModCreativeTabs.CREATIVE_TAB));
	public final static Item THALLASIUM_HAMMER_HEAD = registerItem("thallasium_hammer_head", () -> new Item().setCreativeTab(ModCreativeTabs.CREATIVE_TAB));
	public final static Item TERMINITE_HAMMER_HEAD = registerItem("terminite_hammer_head", () -> new Item().setCreativeTab(ModCreativeTabs.CREATIVE_TAB));
	public final static Item ENDER_DUST = registerItem("ender_dust",() -> new Item().setCreativeTab(ModCreativeTabs.CREATIVE_TAB));
	public final static Item END_LILY_LEAF = registerItem("end_lily_leaf",() -> new Item().setCreativeTab(ModCreativeTabs.CREATIVE_TAB));
	public final static Item END_LILY_LEAF_DRIED = registerItem("end_lily_leaf_dried",() -> new Item().setCreativeTab(ModCreativeTabs.CREATIVE_TAB));
	public final static Item CRYSTAL_SHARDS = registerItem("crystal_shards",() -> new Item().setCreativeTab(ModCreativeTabs.CREATIVE_TAB));
	public final static Item ETERNAL_CRYSTAL = registerItem("eternal_crystal",() -> new Item(){
		@Override
		public IRarity getForgeRarity(ItemStack stack) {
			return EnumRarity.EPIC;
		}
	}.setMaxStackSize(16).setCreativeTab(ModCreativeTabs.CREATIVE_TAB));
	public final static Item ENDER_SHARD = registerItem("ender_shard", () -> new Item().setCreativeTab(ModCreativeTabs.CREATIVE_TAB));
	public final static Item RAW_AMBER = registerItem("raw_amber", () -> new Item().setCreativeTab(ModCreativeTabs.CREATIVE_TAB));
	public final static Item AMBER_GEM = registerItem("amber_gem", () -> new Item().setCreativeTab(ModCreativeTabs.CREATIVE_TAB));
	public final static Item GLOWING_BULB = registerItem("glowing_bulb", () -> new Item().setCreativeTab(ModCreativeTabs.CREATIVE_TAB));
	public final static Item GELATINE = registerItem("gelatine", () -> new Item().setCreativeTab(ModCreativeTabs.CREATIVE_TAB));
	public final static Item CRYSTALLINE_SULPHUR = registerItem("crystalline_sulphur", () -> new Item().setCreativeTab(ModCreativeTabs.CREATIVE_TAB));
	public final static Item HYDRALUX_PETAL = registerItem("hydralux_petal", () -> new Item().setCreativeTab(ModCreativeTabs.CREATIVE_TAB));
	public final static Item ENCHANTED_PETAL = registerItem("enchanted_petal", () -> new EnchantedPetalItem().setMaxStackSize(16).setCreativeTab(ModCreativeTabs.CREATIVE_TAB));
	public final static Item LEATHER_STRIPE = registerItem("leather_stripe", () -> new Item().setCreativeTab(ModCreativeTabs.CREATIVE_TAB));
	public final static Item LEATHER_WRAPPED_STICK = registerItem("leather_wrapped_stick", () -> new Item().setCreativeTab(ModCreativeTabs.CREATIVE_TAB));
	public final static Item SILK_FIBER = registerItem("silk_fiber", () -> new Item().setCreativeTab(ModCreativeTabs.CREATIVE_TAB));
	public final static Item SILK_MOTH_MATRIX = registerItem("silk_moth_matrix", () -> new Item().setCreativeTab(ModCreativeTabs.CREATIVE_TAB));
	public final static Item ENCHANTED_MEMBRANE = registerItem("enchanted_membrane", () -> new Item() {
		@Override
		public boolean hasEffect(ItemStack stack) {
			return true;
		}

		@Override
		public EnumRarity getForgeRarity(ItemStack stack) {
			return EnumRarity.RARE;
		}
	}.setMaxStackSize(16).setCreativeTab(ModCreativeTabs.CREATIVE_TAB));
	public final static Item LUMECORN_ROD = registerItem("lumecorn_rod", () -> new Item().setCreativeTab(ModCreativeTabs.CREATIVE_TAB));
	
	// ARMOR ITEMS
	public static final Item AETERNIUM_HELMET = registerItem("aeternium_helmet", () -> new ModArmorMaterial.ArmorItem(ModArmorMaterial.AETERNIUM, 0, EntityEquipmentSlot.HEAD, ModArmorMaterial.getKnockbackResistance(ModArmorMaterial.AETERNIUM)).setCreativeTab(ModCreativeTabs.CREATIVE_TAB));
	public static final Item AETERNIUM_CHESTPLATE = registerItem("aeternium_chestplate", () -> new ModArmorMaterial.ArmorItem(ModArmorMaterial.AETERNIUM, 0, EntityEquipmentSlot.CHEST, ModArmorMaterial.getKnockbackResistance(ModArmorMaterial.AETERNIUM)).setCreativeTab(ModCreativeTabs.CREATIVE_TAB));
	public static final Item AETERNIUM_LEGGINGS = registerItem("aeternium_leggings", () -> new ModArmorMaterial.ArmorItem(ModArmorMaterial.AETERNIUM, 0, EntityEquipmentSlot.LEGS, ModArmorMaterial.getKnockbackResistance(ModArmorMaterial.AETERNIUM)).setCreativeTab(ModCreativeTabs.CREATIVE_TAB));
	public static final Item AETERNIUM_BOOTS = registerItem("aeternium_boots", () -> new ModArmorMaterial.ArmorItem(ModArmorMaterial.AETERNIUM, 0, EntityEquipmentSlot.FEET, ModArmorMaterial.getKnockbackResistance(ModArmorMaterial.AETERNIUM)).setCreativeTab(ModCreativeTabs.CREATIVE_TAB));
	public static final Item CRYSTALITE_HELMET = registerItem("crystalite_helmet", () -> new CrystaliteArmor(ModArmorMaterial.CRYSTALITE,0, EntityEquipmentSlot.HEAD).setCreativeTab(ModCreativeTabs.CREATIVE_TAB));
	public static final Item CRYSTALITE_CHESTPLATE = registerItem("crystalite_chestplate", () -> new CrystaliteArmor(ModArmorMaterial.CRYSTALITE,0, EntityEquipmentSlot.CHEST).setCreativeTab(ModCreativeTabs.CREATIVE_TAB));
	public static final Item CRYSTALITE_LEGGINGS = registerItem("crystalite_leggings", () -> new CrystaliteArmor(ModArmorMaterial.CRYSTALITE,0, EntityEquipmentSlot.LEGS).setCreativeTab(ModCreativeTabs.CREATIVE_TAB));
	public static final Item CRYSTALITE_BOOTS = registerItem("crystalite_boots", () -> new CrystaliteArmor(ModArmorMaterial.CRYSTALITE,0, EntityEquipmentSlot.FEET).setCreativeTab(ModCreativeTabs.CREATIVE_TAB));

	public static final Item ARMORED_ELYTRA = registerItem("elytra_armored", () -> new CustomElytraItem(ModArmorMaterial.AETERNIUM_ELYTRA, 0, EntityEquipmentSlot.CHEST, 900, 0.97F).setCreativeTab(ModCreativeTabs.CREATIVE_TAB));
	public static final Item CRYSTAL_ELYTRA = registerItem("elytra_crystalite", () -> new CustomElytraItem(ModArmorMaterial.CRYSTALITE_ELYTRA, 0, EntityEquipmentSlot.CHEST, 650, 1.0F).setCreativeTab(ModCreativeTabs.CREATIVE_TAB));

	// TOOL ITEMS
	public static final Item AETERNIUM_SWORD = registerItem("aeternium_sword", () -> new ItemSword(ModItemTier.AETERNIUM).setCreativeTab(ModCreativeTabs.CREATIVE_TAB));
	public static final Item AETERNIUM_SHOVEL = registerItem("aeternium_shovel", () -> new ItemSpade(ModItemTier.AETERNIUM).setCreativeTab(ModCreativeTabs.CREATIVE_TAB));
	public static final Item AETERNIUM_PICKAXE = registerItem("aeternium_pickaxe", () -> new ItemPickaxe(ModItemTier.AETERNIUM){

	}.setCreativeTab(ModCreativeTabs.CREATIVE_TAB));
	public static final Item AETERNIUM_AXE = registerItem("aeternium_axe", () -> new ItemAxe(ModItemTier.AETERNIUM, ModItemTier.AETERNIUM.getAttackDamage(), -3){

	}.setCreativeTab(ModCreativeTabs.CREATIVE_TAB));
	public static final Item AETERNIUM_HOE = registerItem("aeternium_hoe", () -> new ItemHoe(ModItemTier.AETERNIUM).setCreativeTab(ModCreativeTabs.CREATIVE_TAB));
	public static final Item AETERNIUM_HAMMER = registerItem("aeternium_hammer", () -> new HammerItem(ModItemTier.AETERNIUM, 6.0F, -3.0F, 0.3D).setCreativeTab(ModCreativeTabs.CREATIVE_TAB));
	public static final Item IRON_HAMMER = registerItem("iron_hammer", () -> new HammerItem(Item.ToolMaterial.IRON, 5.0F, -3.2F, 0.2D).setCreativeTab(ModCreativeTabs.CREATIVE_TAB));
	public static final Item GOLDEN_HAMMER = registerItem("golden_hammer", () -> new HammerItem(Item.ToolMaterial.GOLD, 4.5F, -3.4F, 0.3D).setCreativeTab(ModCreativeTabs.CREATIVE_TAB));
	public static final Item DIAMOND_HAMMER = registerItem("diamond_hammer", () -> new HammerItem(Item.ToolMaterial.DIAMOND, 5.5F, -3.1F, 0.2D).setCreativeTab(ModCreativeTabs.CREATIVE_TAB));
	public static final Item NETHERITE_HAMMER = registerItem("netherite_hammer", () -> new HammerItem(ModItemTier.NETHERITE, 5.0F, -3.0F, 0.2D).setCreativeTab(ModCreativeTabs.CREATIVE_TAB));
	public static final Item THALLASIUM_SPEAR = registerItem("thallasium_spear", () -> new SpearItem(SpearTier.IRON, () -> ModItems.THALLASIUM_FORGED_PLATE, ModItemTier.THALLASIUM.getMaxUses(), ModItemTier.THALLASIUM.getEnchantability()).setCreativeTab(ModCreativeTabs.CREATIVE_TAB));
	public static final Item TERMINITE_SPEAR = registerItem("terminite_spear", () -> new SpearItem(SpearTier.DIAMOND, () -> ModItems.TERMINITE_FORGED_PLATE, ModItemTier.TERMINITE.getMaxUses(), ModItemTier.TERMINITE.getEnchantability()).setCreativeTab(ModCreativeTabs.CREATIVE_TAB));
	public static final Item AETERNIUM_SPEAR = registerItem("aeternium_spear", () -> new SpearItem(SpearTier.NETHERITE, () -> ModItems.AETERNIUM_FORGED_PLATE, ModItemTier.AETERNIUM.getMaxUses(), ModItemTier.AETERNIUM.getEnchantability()).setCreativeTab(ModCreativeTabs.CREATIVE_TAB));
	
	// SMITHING TEMPLATES
	public final static Item LEATHER_HANDLE_ATTACHMENT_SMITHING_TEMPLATE = registerItem("leather_handle_attachment_smithing_template", () -> new SmithingTemplateItem("leather_handle_attachment").setCreativeTab(ModCreativeTabs.CREATIVE_TAB));
	public final static Item TOOL_ASSEMBLY_SMITHING_TEMPLATE = registerItem("tool_assembly_smithing_template", () -> new SmithingTemplateItem("tool_assembly").setCreativeTab(ModCreativeTabs.CREATIVE_TAB));
	public final static Item HANDLE_ATTACHMENT_SMITHING_TEMPLATE = registerItem("handle_attachment_smithing_template", () -> new SmithingTemplateItem("handle_attachment").setCreativeTab(ModCreativeTabs.CREATIVE_TAB));
	public final static Item PLATE_UPGRADE_SMITHING_TEMPLATE = registerItem("plate_upgrade_smithing_template", () -> new SmithingTemplateItem("plate_upgrade").setCreativeTab(ModCreativeTabs.CREATIVE_TAB));
	public final static Item THALLASIUM_UPGRADE_SMITHING_TEMPLATE = registerItem("thallasium_upgrade_smithing_template", () -> new SmithingTemplateItem("thallasium_upgrade").setCreativeTab(ModCreativeTabs.CREATIVE_TAB));
	public final static Item TERMINITE_UPGRADE_SMITHING_TEMPLATE = registerItem("terminite_upgrade_smithing_template", () -> new SmithingTemplateItem("terminite_upgrade").setCreativeTab(ModCreativeTabs.CREATIVE_TAB));
	public final static Item AETERNIUM_UPGRADE_SMITHING_TEMPLATE = registerItem("aeternium_upgrade_smithing_template", () -> new SmithingTemplateItem("aeternium_upgrade").setCreativeTab(ModCreativeTabs.CREATIVE_TAB));
	public final static Item NETHERITE_UPGRADE_SMITHING_TEMPLATE = registerItem("netherite_upgrade_smithing_template", () -> new SmithingTemplateItem("netherite_upgrade").setCreativeTab(ModCreativeTabs.CREATIVE_TAB));
	
	// TOOLPARTS
	public final static Item AETERNIUM_SHOVEL_HEAD = registerItem("aeternium_shovel_head", () -> new Item().setCreativeTab(ModCreativeTabs.CREATIVE_TAB));
	public final static Item AETERNIUM_PICKAXE_HEAD = registerItem("aeternium_pickaxe_head", () -> new Item().setCreativeTab(ModCreativeTabs.CREATIVE_TAB));
	public final static Item AETERNIUM_AXE_HEAD = registerItem("aeternium_axe_head", () -> new Item().setCreativeTab(ModCreativeTabs.CREATIVE_TAB));
	public final static Item AETERNIUM_HOE_HEAD = registerItem("aeternium_hoe_head", () -> new Item().setCreativeTab(ModCreativeTabs.CREATIVE_TAB));
	public final static Item AETERNIUM_HAMMER_HEAD = registerItem("aeternium_hammer_head", () -> new Item().setCreativeTab(ModCreativeTabs.CREATIVE_TAB));
	public final static Item AETERNIUM_SWORD_BLADE = registerItem("aeternium_sword_blade", () -> new Item().setCreativeTab(ModCreativeTabs.CREATIVE_TAB));
	public final static Item AETERNIUM_SWORD_HANDLE = registerItem("aeternium_sword_handle", () -> new Item().setCreativeTab(ModCreativeTabs.CREATIVE_TAB));
	public final static Item AETERNIUM_SPEAR_TIP = registerItem("aeternium_spear_tip", () -> new Item().setCreativeTab(ModCreativeTabs.CREATIVE_TAB));
	public final static Item THALLASIUM_SPEAR_TIP = registerItem("thallasium_spear_tip", () -> new Item().setCreativeTab(ModCreativeTabs.CREATIVE_TAB));
	public final static Item TERMINITE_SPEAR_TIP = registerItem("terminite_spear_tip", () -> new Item().setCreativeTab(ModCreativeTabs.CREATIVE_TAB));

	// FOOD ITEMS
    public final static Item SHADOW_BERRY_RAW = registerItem("shadow_berry_raw", () -> new ItemFood(4, 0.5f, false).setCreativeTab(ModCreativeTabs.CREATIVE_TAB));
	public final static Item SHADOW_BERRY_COOKED = registerItem("shadow_berry_cooked", () -> new ItemFood(6, 0.7f, false).setCreativeTab(ModCreativeTabs.CREATIVE_TAB));
	public final static Item END_FISH_RAW = registerItem("end_fish_raw", () -> new ItemFood(2, 0.1f, false).setCreativeTab(ModCreativeTabs.CREATIVE_TAB));
	public final static Item END_FISH_COOKED = registerItem("end_fish_cooked", () -> new ItemFood(6, 0.8f, false).setCreativeTab(ModCreativeTabs.CREATIVE_TAB));
	public final static Item SWEET_BERRY_JELLY = registerItem("sweet_berry_jelly", () -> new ItemFood(8, 0.7f, false).setCreativeTab(ModCreativeTabs.CREATIVE_TAB));
	public final static Item BLOSSOM_BERRY_JELLY = registerItem("blossom_berry_jelly", () -> new ItemFood(8, 0.7f, false).setCreativeTab(ModCreativeTabs.CREATIVE_TAB));
	public final static Item SHADOW_BERRY_JELLY = registerItem("shadow_berry_jelly", () -> new ItemFood(6, 0.8f, false).setPotionEffect(new PotionEffect(Potion.getPotionById(16), 400),1).setCreativeTab(ModCreativeTabs.CREATIVE_TAB));
	public final static Item BLOSSOM_BERRY = registerItem("blossom_berry", () -> new ItemFood(4, 0.3f, false).setCreativeTab(ModCreativeTabs.CREATIVE_TAB));
	public final static Item AMBER_ROOT_RAW = registerItem("amber_root_raw", () -> new ItemFood(2, 0.8f, false).setCreativeTab(ModCreativeTabs.CREATIVE_TAB));
	public final static Item CHORUS_MUSHROOM_RAW = registerItem("chorus_mushroom_raw", () -> new ItemFood(3, 0.5f, false).setCreativeTab(ModCreativeTabs.CREATIVE_TAB));
	public final static Item CHORUS_MUSHROOM_COOKED = registerItem("chorus_mushroom_cooked", () -> new ItemFood(6, 0.6f, false).setCreativeTab(ModCreativeTabs.CREATIVE_TAB));
	public final static Item BOLUX_MUSHROOM_COOKED = registerItem("bolux_mushroom_cooked", () -> new ItemFood(6, 0.6f, false).setCreativeTab(ModCreativeTabs.CREATIVE_TAB));
	public final static Item CAVE_PUMPKIN_PIE = registerItem("cave_pumpkin_pie", () -> new ItemFood(8, 0.3f, false).setCreativeTab(ModCreativeTabs.CREATIVE_TAB));
	
	// DRINK ITEMS
	public final static Item UMBRELLA_CLUSTER_JUICE = registerItem("umbrella_cluster_juice", () -> new UmbrellaClusterJuiceItem().setCreativeTab(ModCreativeTabs.CREATIVE_TAB).setMaxStackSize(1));
	
	// MISC ITEMS
	public final static Item BUCKET_END_FISH = registerItem("bucket_end_fish", () -> new FishBucketItem<>(EndFishEntity.class).setCreativeTab(ModCreativeTabs.CREATIVE_TAB).setMaxStackSize(1));
	public final static Item BUCKET_CUBOZOA = registerItem("bucket_cubozoa", () -> new FishBucketItem<>(CubozoaEntity.class).setCreativeTab(ModCreativeTabs.CREATIVE_TAB).setMaxStackSize(1));
	public final static Item GUIDE_BOOK = registerItem("guidebook", () -> new GuideBookItem().setCreativeTab(ModCreativeTabs.CREATIVE_TAB).setMaxStackSize(1));

	
	public static Item AETERNIUM_ANVIL;

	
	// MUSIC DISCS
	public final static Item MUSIC_DISC_STRANGE_AND_ALIEN = registerItem("music_disc_strange_and_alien", () -> new ItemRecord("strange_and_alien", ModSoundEvents.RECORD_STRANGE_AND_ALIEN){}.setCreativeTab(ModCreativeTabs.CREATIVE_TAB).setMaxStackSize(1));
	public final static Item MUSIC_DISC_GRASPING_AT_STARS = registerItem("music_disc_grasping_at_stars", () -> new ItemRecord("grasping_at_stars", ModSoundEvents.RECORD_GRASPING_AT_STARS){}.setCreativeTab(ModCreativeTabs.CREATIVE_TAB).setMaxStackSize(1));
	public final static Item MUSIC_DISC_ENDSEEKER = registerItem("music_disc_endseeker", () -> new ItemRecord("endseeker", ModSoundEvents.RECORD_ENDSEEKER){}.setCreativeTab(ModCreativeTabs.CREATIVE_TAB).setMaxStackSize(1));
	public final static Item MUSIC_DISC_EO_DRACONA = registerItem("music_disc_eo_dracona", () -> new ItemRecord("eo_dracona", ModSoundEvents.RECORD_EO_DRACONA){}.setCreativeTab(ModCreativeTabs.CREATIVE_TAB).setMaxStackSize(1));
	public final static Item MUSIC_DISC_ENDER_HOLLOW = registerItem("music_disc_ender_hollow", () -> new ItemRecord("ender_hollow", ModSoundEvents.RECORD_ENDER_HOLLOW){}.setCreativeTab(ModCreativeTabs.CREATIVE_TAB).setMaxStackSize(1));
	public final static Item MUSIC_DISC_MOONLIT_UNDERCURRENTS = registerItem("music_disc_moonlit_undercurrents", () -> new ItemRecord("moonlit_undercurrents", ModSoundEvents.RECORD_MOONLIT_UNDERCURRENTS){}.setCreativeTab(ModCreativeTabs.CREATIVE_TAB).setMaxStackSize(1));




	//////////////////////////////////////////////////////
	//
	// Item registration helpers
	//
	/////////////////////////////////////////////////////

	public static Item registerItem(Item item, String name){
		return registerItem(name, ()->item);
	}

	public static <T extends Item> T registerItem(String name, Supplier<? extends T> itemSupplier)
	{
		T item = itemSupplier.get();
		item.setRegistryName(name);
		item.setTranslationKey(BetterEnd.MOD_ID+"."+name);
		ITEMS.add(item);
		return item;
	}

	@SubscribeEvent
	public static void registerItems(RegistryEvent.Register<Item> evt)
	{
		// ModBlocks 与 ModItems 存在静态初始化循环，字段初始化阶段取到的 ModBlocks.AETERNIUM_ANVIL 还是 null，延后到注册事件里创建
		AETERNIUM_ANVIL = registerItem("aeternium_anvil", () -> new EndAnvilItem(ModBlocks.AETERNIUM_ANVIL).setCreativeTab(ModCreativeTabs.CREATIVE_TAB));
		setupRepairMaterials();
		evt.getRegistry().registerAll(ITEMS.toArray(new Item[0]));
	}

	private static void setupRepairMaterials()
	{
		ModItemTier.THALLASIUM.setRepairItem(new ItemStack(THALLASIUM_FORGED_PLATE));
		ModItemTier.TERMINITE.setRepairItem(new ItemStack(TERMINITE_FORGED_PLATE));
		ModItemTier.AETERNIUM.setRepairItem(new ItemStack(AETERNIUM_FORGED_PLATE));
		ModArmorMaterial.THALLASIUM.setRepairItem(new ItemStack(THALLASIUM_FORGED_PLATE));
		ModArmorMaterial.TERMINITE.setRepairItem(new ItemStack(TERMINITE_FORGED_PLATE));
		ModArmorMaterial.AETERNIUM.setRepairItem(new ItemStack(AETERNIUM_FORGED_PLATE));
		ModArmorMaterial.AETERNIUM_ELYTRA.setRepairItem(new ItemStack(AETERNIUM_FORGED_PLATE));
		ModArmorMaterial.CRYSTALITE.setRepairItem(new ItemStack(ENCHANTED_MEMBRANE));
		ModArmorMaterial.CRYSTALITE_ELYTRA.setRepairItem(new ItemStack(ENCHANTED_MEMBRANE));
	}

	@SubscribeEvent
	public static void onMissingMappings(RegistryEvent.MissingMappings<Item> event)
	{
		ColoredMaterial[] coloredMaterials = new ColoredMaterial[] {
				ModBlocks.HYDRALUX_PETAL_BLOCK_COLORED, ModBlocks.IRON_BULB_LANTERN_COLORED,
				ModBlocks.THALLASIUM.bulb_lantern_colored, ModBlocks.TERMINITE.bulb_lantern_colored
		};
		for (RegistryEvent.MissingMappings.Mapping<Item> mapping : event.getAllMappings()) {
			if (!BetterEnd.MOD_ID.equals(mapping.key.getNamespace())) continue;
			String path = mapping.key.getPath();
			switch (path) {
				case "armored_elytra":
					mapping.remap(ARMORED_ELYTRA);
					continue;
				case "crystal_elytra":
					mapping.remap(CRYSTAL_ELYTRA);
					continue;
				case "purpur_lantern":
					mapping.remap(Item.getItemFromBlock(ModBlocks.PURPUR_LANTERN));
					continue;
				case "purpur_pedestal":
					mapping.remap(Item.getItemFromBlock(ModBlocks.PURPUR_PEDESTAL));
					continue;
				case "ivis_vine":
					mapping.ignore();
					continue;
			}
			boolean handled = false;
			for (StoneMaterial material : ModBlocks.getStoneMaterials()) {
				if (path.equals(material.name + "_bricks")) {
					mapping.remap(Item.getItemFromBlock(material.bricks));
					handled = true;
				} else if (path.equals(material.name + "_bricks_stairs")) {
					mapping.remap(Item.getItemFromBlock(material.brick_stairs));
					handled = true;
				} else if (path.equals(material.name + "_bricks_slab")) {
					mapping.remap(Item.getItemFromBlock(material.brick_slab));
					handled = true;
				} else if (path.equals(material.name + "_bricks_wall")) {
					mapping.remap(Item.getItemFromBlock(material.brick_wall));
					handled = true;
				}
				if (handled) break;
			}
			if (handled) continue;
			if (path.endsWith("_silver")) {
				String base = path.substring(0, path.length() - "_silver".length());
				for (ColoredMaterial material : coloredMaterials) {
					if (material.name.equals(base)) {
						mapping.remap(Item.getItemFromBlock(material.getByColor(EnumDyeColor.SILVER)));
						break;
					}
				}
			}
		}
	}

	@SubscribeEvent
	@SideOnly(Side.CLIENT)
	public static void registerModels(ModelRegistryEvent event) {
		for(Item item : ITEMS) {
			ModelResourceLocation loc = new ModelResourceLocation(item.getRegistryName(), "inventory");
			ModelLoader.setCustomModelResourceLocation(item, 0, loc);
		}
	}
}
