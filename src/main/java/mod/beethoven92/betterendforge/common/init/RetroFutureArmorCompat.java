package mod.beethoven92.betterendforge.common.init;

import com.canoestudio.retrofuturecore.smithing.ArmorTrims;

import mod.beethoven92.betterendforge.BetterEnd;
import mod.beethoven92.betterendforge.common.item.CustomElytraItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemArmor;
import net.minecraft.util.ResourceLocation;

/**
 * 通过 RetroFutureCore 的 ArmorTrims API 注册 Better End 盔甲的纹饰（装饰）支持。
 */
public final class RetroFutureArmorCompat
{
	private RetroFutureArmorCompat()
	{
	}

	public static void register()
	{
		ArmorTrims.drawOnIcon(RetroFutureArmorCompat::isBetterEndArmor);
		ArmorTrims.excludeArmor(stack -> {
			if (stack.isEmpty())
			{
				return false;
			}
			Item item = stack.getItem();
			return item == ModItems.ARMORED_ELYTRA || item == ModItems.CRYSTAL_ELYTRA;
		});
	}

	private static boolean isBetterEndArmor(Item item)
	{
		if (!(item instanceof ItemArmor) || item instanceof CustomElytraItem)
		{
			return false;
		}
		ResourceLocation id = item.getRegistryName();
		return id != null && BetterEnd.MOD_ID.equals(id.getNamespace());
	}
}
