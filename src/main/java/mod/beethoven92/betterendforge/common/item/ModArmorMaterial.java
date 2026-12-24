package mod.beethoven92.betterendforge.common.item;

import java.util.UUID;

import com.google.common.collect.ImmutableMultimap;
import com.google.common.collect.Multimap;

import mod.beethoven92.betterendforge.BetterEnd;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.init.SoundEvents;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemArmor.ArmorMaterial;
import net.minecraftforge.common.util.EnumHelper;

public class ModArmorMaterial
{
	public static final ItemArmor.ArmorMaterial THALLASIUM = EnumHelper.addArmorMaterial("THALLASIUM",BetterEnd.MOD_ID + ":thallasium", 16, new int[] { 1, 4, 5, 2 }, 17,
			SoundEvents.ITEM_ARMOR_EQUIP_IRON, 0.0F);
	public static final ItemArmor.ArmorMaterial TERMINITE = EnumHelper.addArmorMaterial("TERMINITE",BetterEnd.MOD_ID + ":terminite", 25, new int[] {3, 6, 7, 3}, 26,
			SoundEvents.ITEM_ARMOR_EQUIP_IRON, 1.0F);
	public static final ItemArmor.ArmorMaterial AETERNIUM = EnumHelper.addArmorMaterial("AETERNIUM",BetterEnd.MOD_ID + ":aeternium", 42, new int[] { 4, 7, 9, 4 }, 40,
			SoundEvents.ITEM_ARMOR_EQUIP_IRON, 3.5F);
	public static final ItemArmor.ArmorMaterial CRYSTALITE = EnumHelper.addArmorMaterial("CRYSTALITE",BetterEnd.MOD_ID + ":crystalite", 33, new int[] { 3, 7, 8, 3 }, 30,
			SoundEvents.ITEM_ARMOR_EQUIP_DIAMOND, 3.2F);
	public static final ItemArmor.ArmorMaterial AETERNIUM_ELYTRA = EnumHelper.addArmorMaterial("AETERNIUM_ELYTRA",BetterEnd.MOD_ID + ":aeternium", 42, new int[] { 1, 4, 8, 2 }, 40,
			SoundEvents.ITEM_ARMOR_EQUIP_IRON, 3.0F);
	public static final ItemArmor.ArmorMaterial CRYSTALITE_ELYTRA = EnumHelper.addArmorMaterial("CRYSTALITE_ELYTRA",BetterEnd.MOD_ID + ":crystalite", 33, new int[] { 1, 4, 7, 2 }, 30,
			SoundEvents.ITEM_ARMOR_EQUIP_DIAMOND, 1.0F);

	public static float getKnockbackResistance(ArmorMaterial material)
	{
		if (material == TERMINITE) return 0.05F;
		if (material == AETERNIUM || material == AETERNIUM_ELYTRA) return 0.2F;
		if (material == CRYSTALITE || material == CRYSTALITE_ELYTRA) return 0.1F;
		return 0.0F;
	}

	public static class ArmorItem extends ItemArmor
	{
		private static final UUID[] KNOCKBACK_UUIDS = new UUID[] {
				UUID.fromString("8e6b1c2a-3f4d-4a5b-9c6d-7e8f9a0b1c2d"),
				UUID.fromString("9f7c2d3b-4e5f-4b6c-8d7e-6f9a0b1c2d3e"),
				UUID.fromString("a08d3e4c-5f6a-4c7d-9e8f-7a0b1c2d3e4f"),
				UUID.fromString("b19e4f5d-6a7b-4d8e-8f9a-8b1c2d3e4f5a") };

		private final float knockbackResistance;

		public ArmorItem(ArmorMaterial material, int renderIndex, EntityEquipmentSlot slot, float knockbackResistance)
		{
			super(material, renderIndex, slot);
			this.knockbackResistance = knockbackResistance;
		}

		@Override
		public Multimap<String, AttributeModifier> getItemAttributeModifiers(EntityEquipmentSlot equipmentSlot)
		{
			Multimap<String, AttributeModifier> modifiers = super.getItemAttributeModifiers(equipmentSlot);
			if (equipmentSlot == this.armorType && knockbackResistance > 0.0F)
			{
				ImmutableMultimap.Builder<String, AttributeModifier> builder = ImmutableMultimap.builder();
				builder.putAll(modifiers);
				builder.put(SharedMonsterAttributes.KNOCKBACK_RESISTANCE.getName(),
						new AttributeModifier(KNOCKBACK_UUIDS[equipmentSlot.getIndex()], "Armor knockback resistance",
								knockbackResistance, 0));
				return builder.build();
			}
			return modifiers;
		}
	}


//	private static final int[] MAX_DAMAGE_ARRAY = { 11, 16, 15, 13 };
//	private final String name;
//	private final int maxDamageFactor;
//	private final int[] damageReductionAmountArray;
//	private final int enchantability;
//	private final SoundEvent soundEvent;
//	private final float toughness;
//	private final Supplier<ItemStack> repairMaterial;
//	private final float knockbackResistance;
//
//	ModArmorMaterial(String name, int maxDamageFactor, int[] damageReductionAmountArray, int enchantability,
//					 SoundEvent soundEvent, float toughness, Supplier<ItemStack> repairMaterial, float knockbackResistance)
//	{
//		this.name = name;
//		this.maxDamageFactor = maxDamageFactor;
//		this.damageReductionAmountArray = damageReductionAmountArray;
//		this.enchantability = enchantability;
//		this.soundEvent = soundEvent;
//		this.toughness = toughness;
//		this.repairMaterial = repairMaterial;
//		this.knockbackResistance = knockbackResistance;
//	}
//
//	@Override
//	public int getDurability(EntityEquipmentSlot slotIn)
//	{
//		return MAX_DAMAGE_ARRAY[slotIn.getIndex()] * this.maxDamageFactor;
//	}
//
//	@Override
//	public int getDamageReductionAmount(EntityEquipmentSlot slotIn)
//	{
//		return damageReductionAmountArray[slotIn.getIndex()];
//	}
//
//	@Override
//	public int getEnchantability()
//	{
//		return enchantability;
//	}
//
//	@Override
//	public SoundEvent getSoundEvent()
//	{
//		return soundEvent;
//	}
//
//	@Override
//	public ItemStack getRepairItemStack()
//	{
//		return repairMaterial.get();
//	}
//
//	@Override
//	public String getName()
//	{
//		return name;
//	}
//
//	@Override
//	public float getToughness()
//	{
//		return toughness;
//	}
//
////	@Override
////	public float getKnockbackResistance()
////	{
////		return knockbackResistance;
////	}
}
