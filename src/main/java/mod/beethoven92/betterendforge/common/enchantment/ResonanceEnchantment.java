package mod.beethoven92.betterendforge.common.enchantment;

import mod.beethoven92.betterendforge.common.item.HammerItem;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnumEnchantmentType;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.ItemStack;

public class ResonanceEnchantment extends Enchantment
{
	public ResonanceEnchantment(Rarity rarityIn, EnumEnchantmentType typeIn, EntityEquipmentSlot[] slots)
	{
		super(rarityIn, typeIn, slots);
		this.name = "resonance";
	}

	@Override
	public int getMaxLevel()
	{
		return 2;
	}

	@Override
	public int getMinEnchantability(int enchantmentLevel)
	{
		return 20 + 15 * (enchantmentLevel - 1);
	}

	@Override
	public int getMaxEnchantability(int enchantmentLevel)
	{
		return 70 + 15 * (enchantmentLevel - 1);
	}

	@Override
	public boolean canApply(ItemStack stack)
	{
		return stack.getItem() instanceof HammerItem;
	}

	@Override
	public boolean canApplyAtEnchantingTable(ItemStack stack)
	{
		return stack.getItem() instanceof HammerItem;
	}

	@Override
	public boolean isTreasureEnchantment()
	{
		return false;
	}
}
