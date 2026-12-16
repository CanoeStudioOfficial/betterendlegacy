package mod.beethoven92.betterendforge.common.item;

import java.util.function.Supplier;

import com.canoestudio.retrofuturetrickytrials.spear.ItemSpear;
import com.canoestudio.retrofuturetrickytrials.spear.SpearContent;
import com.canoestudio.retrofuturetrickytrials.spear.SpearTier;

import net.minecraft.enchantment.Enchantment;
import net.minecraft.item.ItemStack;

/**
 * Better End spear built on RetroFuture's {@link ItemSpear}: charging, lunging and the attack
 * attribute modifiers all come from the mapped {@link SpearTier}. Because that enum is fixed,
 * durability and enchantability are taken from the mod's own {@code ModItemTier} instead, and
 * the repair material is the matching ingot.
 */
public class SpearItem extends ItemSpear
{
	private final int enchantability;

	public SpearItem(SpearTier tier, Supplier<Object> repair, int maxDamage, int enchantability)
	{
		super(tier, repair);
		this.enchantability = enchantability;
		setMaxDamage(maxDamage);
	}

	@Override
	public int getItemEnchantability()
	{
		return enchantability;
	}

	@Override
	public boolean canApplyAtEnchantingTable(ItemStack stack, Enchantment enchantment)
	{
		// SpearContent.atTable() dereferences RetroFuture's own iron spear, which is not registered
		// when the RetroFuture spear config is disabled; fall back to the vanilla check there.
		if (SpearContent.spear(SpearTier.IRON) != null)
		{
			return super.canApplyAtEnchantingTable(stack, enchantment);
		}
		return enchantment.type != null && enchantment.type.canEnchantItem(stack.getItem());
	}
}
