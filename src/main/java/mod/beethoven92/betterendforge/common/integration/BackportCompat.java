package mod.beethoven92.betterendforge.common.integration;

import java.util.Map;

import mod.beethoven92.betterendforge.BetterEnd;
import net.minecraft.block.Block;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.registry.ForgeRegistries;
import net.minecraftforge.registries.IForgeRegistry;
import net.minecraftforge.registries.IForgeRegistryEntry;

/**
 * 高版本原版内容兼容解析器。
 * <p>
 * 查找顺序：minecraft 命名空间 → RetroFuture 各模块命名空间 → 其他任意模组。
 * 这样只要安装了任意一个提供同名高版本物品/方块/附魔的移植模组（例如 RetroFuture、
 * 其他 1.16+ 内容回移模组），Better End 的配方、合金与附魔书都会自动使用该内容。
 */
public final class BackportCompat
{
	/** RetroFuture 系列模块命名空间，按优先级排列（同时作为已知移植模组的优先候选）。 */
	private static final String[] PREFERRED_NAMESPACES = {
			"retrofuturecore",
			"retrofuturelushcave",
			"retrofuturenetherupdate",
			"retrofutureupdateaquatic",
			"retrofuturevillageandpillage",
			"retrofuturethewildupdate",
			"retrofuturegamedrops",
			"retrofuturetrickytrials",
			"retrofuturetrailsandtales",
			"retrofuturebuzzybees"
	};

	private BackportCompat()
	{
	}

	/**
	 * 按高版本原版路径查找物品，支持多个别名（如 turtle_scute / scute）。
	 */
	public static Item item(String... paths)
	{
		Item item = find(ForgeRegistries.ITEMS, paths);
		return item == null || item == Items.AIR ? null : item;
	}

	/**
	 * 按高版本原版路径查找方块，支持多个别名。
	 */
	public static Block block(String... paths)
	{
		Block block = find(ForgeRegistries.BLOCKS, paths);
		return block == null || block == Blocks.AIR ? null : block;
	}

	/**
	 * 查找方块对应的物品形式；若某些模组只为方块注册了物品，也会回退到物品注册表。
	 */
	public static Item blockItem(String... paths)
	{
		Block block = block(paths);
		if (block != null)
		{
			Item item = Item.getItemFromBlock(block);
			if (item != null && item != Items.AIR)
			{
				return item;
			}
		}
		return item(paths);
	}

	/**
	 * 按高版本原版路径查找附魔（如 loyalty、soul_speed、swift_sneak、lunge）。
	 */
	public static Enchantment enchantment(String path)
	{
		Enchantment enchantment = ForgeRegistries.ENCHANTMENTS.getValue(new ResourceLocation("minecraft", path));
		if (enchantment != null)
		{
			return enchantment;
		}
		for (String namespace : PREFERRED_NAMESPACES)
		{
			enchantment = ForgeRegistries.ENCHANTMENTS.getValue(new ResourceLocation(namespace, path));
			if (enchantment != null)
			{
				return enchantment;
			}
		}
		for (Map.Entry<ResourceLocation, Enchantment> entry : ForgeRegistries.ENCHANTMENTS.getEntries())
		{
			ResourceLocation key = entry.getKey();
			if (isOwnOrVanilla(key) || !path.equals(key.getPath()))
			{
				continue;
			}
			enchantment = entry.getValue();
			if (enchantment != null)
			{
				return enchantment;
			}
		}
		return null;
	}

	private static <T extends IForgeRegistryEntry<T>> T find(IForgeRegistry<T> registry, String... paths)
	{
		if (paths == null || paths.length == 0)
		{
			return null;
		}
		// 1. 标准 minecraft 命名空间（部分移植模组会直接注册在 minecraft 下）
		for (String path : paths)
		{
			T value = registry.getValue(new ResourceLocation("minecraft", path));
			if (value != null)
			{
				return value;
			}
		}
		// 2. RetroFuture 系列命名空间
		for (String path : paths)
		{
			for (String namespace : PREFERRED_NAMESPACES)
			{
				T value = registry.getValue(new ResourceLocation(namespace, path));
				if (value != null)
				{
					return value;
				}
			}
		}
		// 3. 任意其他模组提供的同名高版本物品/方块
		for (String path : paths)
		{
			for (Map.Entry<ResourceLocation, T> entry : registry.getEntries())
			{
				ResourceLocation key = entry.getKey();
				if (isOwnOrVanilla(key) || !path.equals(key.getPath()))
				{
					continue;
				}
				T value = entry.getValue();
				if (value != null)
				{
					return value;
				}
			}
		}
		return null;
	}

	private static boolean isOwnOrVanilla(ResourceLocation key)
	{
		String namespace = key.getNamespace();
		return "minecraft".equals(namespace) || BetterEnd.MOD_ID.equals(namespace);
	}
}
