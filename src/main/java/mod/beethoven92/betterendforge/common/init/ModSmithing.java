package mod.beethoven92.betterendforge.common.init;

import com.canoestudio.retrofuturecore.smithing.SmithingTemplates;

import mod.beethoven92.betterendforge.BetterEnd;
import net.minecraft.block.Block;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.Ingredient;
import net.minecraftforge.fml.common.registry.ForgeRegistries;
import net.minecraftforge.oredict.OreIngredient;

/**
 * Better End's 1.20-style smithing transforms, registered through RetroFutureCore's
 * {@link SmithingTemplates} API so the Trails &amp; Tales smithing table (three input slots)
 * picks them up without a second smithing implementation.
 */
public final class ModSmithing
{
	private ModSmithing()
	{
	}

	public static void registerTransforms()
	{
		select(ModItems.LEATHER_HANDLE_ATTACHMENT_SMITHING_TEMPLATE, ModItems.AETERNIUM_AXE_HEAD, ModItems.LEATHER_WRAPPED_STICK, ModItems.AETERNIUM_AXE);
		select(ModItems.LEATHER_HANDLE_ATTACHMENT_SMITHING_TEMPLATE, ModItems.AETERNIUM_PICKAXE_HEAD, ModItems.LEATHER_WRAPPED_STICK, ModItems.AETERNIUM_PICKAXE);
		select(ModItems.LEATHER_HANDLE_ATTACHMENT_SMITHING_TEMPLATE, ModItems.AETERNIUM_SHOVEL_HEAD, ModItems.LEATHER_WRAPPED_STICK, ModItems.AETERNIUM_SHOVEL);
		select(ModItems.LEATHER_HANDLE_ATTACHMENT_SMITHING_TEMPLATE, ModItems.AETERNIUM_HOE_HEAD, ModItems.LEATHER_WRAPPED_STICK, ModItems.AETERNIUM_HOE);
		select(ModItems.LEATHER_HANDLE_ATTACHMENT_SMITHING_TEMPLATE, ModItems.AETERNIUM_HAMMER_HEAD, ModItems.LEATHER_WRAPPED_STICK, ModItems.AETERNIUM_HAMMER);
		select(ModItems.LEATHER_HANDLE_ATTACHMENT_SMITHING_TEMPLATE, ModItems.AETERNIUM_SPEAR_TIP, ModItems.LEATHER_WRAPPED_STICK, ModItems.AETERNIUM_SPEAR);

		select(ModItems.TOOL_ASSEMBLY_SMITHING_TEMPLATE, ModBlocks.THALLASIUM.swordBlade, ModBlocks.THALLASIUM.swordHandle, ModBlocks.THALLASIUM.sword);
		select(ModItems.TOOL_ASSEMBLY_SMITHING_TEMPLATE, ModBlocks.TERMINITE.swordBlade, ModBlocks.TERMINITE.swordHandle, ModBlocks.TERMINITE.sword);
		select(ModItems.TOOL_ASSEMBLY_SMITHING_TEMPLATE, ModItems.AETERNIUM_SWORD_BLADE, ModItems.AETERNIUM_SWORD_HANDLE, ModItems.AETERNIUM_SWORD);

		select(ModItems.HANDLE_ATTACHMENT_SMITHING_TEMPLATE, ModBlocks.THALLASIUM.shovelHead, Items.STICK, ModBlocks.THALLASIUM.shovel);
		select(ModItems.HANDLE_ATTACHMENT_SMITHING_TEMPLATE, ModBlocks.THALLASIUM.pickaxeHead, Items.STICK, ModBlocks.THALLASIUM.pickaxe);
		select(ModItems.HANDLE_ATTACHMENT_SMITHING_TEMPLATE, ModBlocks.THALLASIUM.axeHead, Items.STICK, ModBlocks.THALLASIUM.axe);
		select(ModItems.HANDLE_ATTACHMENT_SMITHING_TEMPLATE, ModBlocks.THALLASIUM.hoeHead, Items.STICK, ModBlocks.THALLASIUM.hoe);
		select(ModItems.HANDLE_ATTACHMENT_SMITHING_TEMPLATE, ModItems.THALLASIUM_HAMMER_HEAD, Items.STICK, ModBlocks.THALLASIUM.hammer);
		select(ModItems.HANDLE_ATTACHMENT_SMITHING_TEMPLATE, ModBlocks.TERMINITE.shovelHead, Items.STICK, ModBlocks.TERMINITE.shovel);
		select(ModItems.HANDLE_ATTACHMENT_SMITHING_TEMPLATE, ModBlocks.TERMINITE.pickaxeHead, Items.STICK, ModBlocks.TERMINITE.pickaxe);
		select(ModItems.HANDLE_ATTACHMENT_SMITHING_TEMPLATE, ModBlocks.TERMINITE.axeHead, Items.STICK, ModBlocks.TERMINITE.axe);
		select(ModItems.HANDLE_ATTACHMENT_SMITHING_TEMPLATE, ModBlocks.TERMINITE.hoeHead, Items.STICK, ModBlocks.TERMINITE.hoe);
		select(ModItems.HANDLE_ATTACHMENT_SMITHING_TEMPLATE, ModItems.TERMINITE_HAMMER_HEAD, Items.STICK, ModBlocks.TERMINITE.hammer);
		select(ModItems.HANDLE_ATTACHMENT_SMITHING_TEMPLATE, ModItems.THALLASIUM_SPEAR_TIP, Items.STICK, ModItems.THALLASIUM_SPEAR);
		select(ModItems.HANDLE_ATTACHMENT_SMITHING_TEMPLATE, ModItems.TERMINITE_SPEAR_TIP, Items.STICK, ModItems.TERMINITE_SPEAR);

		select(ModItems.PLATE_UPGRADE_SMITHING_TEMPLATE, ModBlocks.TERMINITE.helmet, ModItems.AETERNIUM_FORGED_PLATE, ModItems.AETERNIUM_HELMET);
		select(ModItems.PLATE_UPGRADE_SMITHING_TEMPLATE, ModBlocks.TERMINITE.chestplate, ModItems.AETERNIUM_FORGED_PLATE, ModItems.AETERNIUM_CHESTPLATE);
		select(ModItems.PLATE_UPGRADE_SMITHING_TEMPLATE, ModBlocks.TERMINITE.leggings, ModItems.AETERNIUM_FORGED_PLATE, ModItems.AETERNIUM_LEGGINGS);
		select(ModItems.PLATE_UPGRADE_SMITHING_TEMPLATE, ModBlocks.TERMINITE.boots, ModItems.AETERNIUM_FORGED_PLATE, ModItems.AETERNIUM_BOOTS);

		select(ModItems.THALLASIUM_UPGRADE_SMITHING_TEMPLATE, Items.STICK, ModBlocks.THALLASIUM.ingot, ModBlocks.THALLASIUM.swordHandle);
		select(ModItems.TERMINITE_UPGRADE_SMITHING_TEMPLATE, Items.STICK, ModBlocks.TERMINITE.ingot, ModBlocks.TERMINITE.swordHandle);

		Item thallasiumAnvil = itemOf(ModBlocks.THALLASIUM.anvil);
		Item terminiteAnvil = itemOf(ModBlocks.TERMINITE.anvil);
		if (thallasiumAnvil != null && terminiteAnvil != null)
		{
			select(ModItems.TERMINITE_UPGRADE_SMITHING_TEMPLATE, thallasiumAnvil, ModBlocks.TERMINITE.ingot, terminiteAnvil);
			select(ModItems.AETERNIUM_UPGRADE_SMITHING_TEMPLATE, terminiteAnvil, ModItems.AETERNIUM_INGOT, ModItems.AETERNIUM_ANVIL);
		}

		select(ModItems.AETERNIUM_UPGRADE_SMITHING_TEMPLATE, ModItems.LEATHER_WRAPPED_STICK, ModItems.AETERNIUM_INGOT, ModItems.AETERNIUM_SWORD_HANDLE);
		select(ModItems.AETERNIUM_UPGRADE_SMITHING_TEMPLATE, Items.ELYTRA, ModItems.AETERNIUM_INGOT, ModItems.ARMORED_ELYTRA);

		select(ModItems.NETHERITE_UPGRADE_SMITHING_TEMPLATE, ModItems.DIAMOND_HAMMER,
				new OreIngredient("ingotNetherite"), ModItems.NETHERITE_HAMMER);
	}

	private static void select(Item template, Item base, Item addition, Item result)
	{
		select(template, base, Ingredient.fromItem(addition), result);
	}

	private static void select(Item template, Item base, Ingredient addition, Item result)
	{
		SmithingTemplates.addTransform(Ingredient.fromItem(template), Ingredient.fromItem(base), addition,
				new ItemStack(result), BetterEnd.MOD_ID);
	}

	private static Item itemOf(Block block)
	{
		if (block == null || block.getRegistryName() == null)
		{
			return null;
		}
		return ForgeRegistries.ITEMS.getValue(block.getRegistryName());
	}
}
