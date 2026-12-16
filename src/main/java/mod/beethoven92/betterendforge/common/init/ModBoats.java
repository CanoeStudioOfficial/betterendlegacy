package mod.beethoven92.betterendforge.common.init;

import java.util.ArrayList;

import com.canoestudio.retrofuturecore.boat.BoatItems;

import mod.beethoven92.betterendforge.BetterEnd;
import mod.beethoven92.betterendforge.common.block.material.WoodenMaterial;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.IRecipe;
import net.minecraftforge.client.event.ModelRegistryEvent;
import net.minecraftforge.client.model.ModelLoader;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import net.minecraftforge.registries.IForgeRegistry;

/**
 * Boats and chest boats of every Better End wood, built on RetroFutureCore's boat API.
 * The entity pair is Core's (one boat, one chest boat), the wood only picks the item pair and the textures.
 */
@Mod.EventBusSubscriber(modid = BetterEnd.MOD_ID)
public class ModBoats
{
	public static final ArrayList<Item> ITEMS = new ArrayList<>();

	public static final BoatItems BOATS = new BoatItems(BetterEnd.MOD_ID)
			.wood("dragon_tree", false, () -> planks(ModBlocks.DRAGON_TREE), () -> true)
			.wood("end_lotus", true, () -> planks(ModBlocks.END_LOTUS), () -> true)
			.wood("helix_tree", false, () -> planks(ModBlocks.HELIX_TREE), () -> true)
			.wood("jellyshroom", false, () -> planks(ModBlocks.JELLYSHROOM), () -> true)
			.wood("lacugrove", false, () -> planks(ModBlocks.LACUGROVE), () -> true)
			.wood("lucernia", false, () -> planks(ModBlocks.LUCERNIA), () -> true)
			.wood("mossy_glowshroom", false, () -> planks(ModBlocks.MOSSY_GLOWSHROOM), () -> true)
			.wood("pythadendron", false, () -> planks(ModBlocks.PYTHADENDRON), () -> true)
			.wood("tenanea", false, () -> planks(ModBlocks.TENANEA), () -> true)
			.wood("umbrella_tree", false, () -> planks(ModBlocks.UMBRELLA_TREE), () -> true);

	private ModBoats()
	{
	}

	private static ItemStack planks(WoodenMaterial material)
	{
		return new ItemStack(material.planks);
	}

	private static Item item(IForgeRegistry<Item> registry, String name, Item item)
	{
		item.setRegistryName(BetterEnd.MOD_ID, name);
		item.setTranslationKey(BetterEnd.MOD_ID + "." + name);
		item.setCreativeTab(ModCreativeTabs.CREATIVE_TAB);
		registry.register(item);
		ITEMS.add(item);
		return item;
	}

	@SubscribeEvent
	public static void registerBoats(RegistryEvent.Register<Item> evt)
	{
		// Core builds the items, links them to the wood and points the textures at
		// betterendforge:textures/entity/boat/<wood>.png and .../chest_boat/<wood>.png.
		BOATS.registerItems(evt.getRegistry(), ModBoats::item, true);
	}

	@SubscribeEvent(priority = EventPriority.LOW)
	public static void registerBoatRecipes(RegistryEvent.Register<IRecipe> evt)
	{
		BOATS.registerRecipes(evt.getRegistry());
	}

	@SubscribeEvent
	@SideOnly(Side.CLIENT)
	public static void registerBoatModels(ModelRegistryEvent event)
	{
		for (Item item : ITEMS)
		{
			ModelResourceLocation loc = new ModelResourceLocation(item.getRegistryName(), "inventory");
			ModelLoader.setCustomModelResourceLocation(item, 0, loc);
		}
	}
}
