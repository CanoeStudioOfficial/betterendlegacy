package mod.beethoven92.betterendforge.common.item;

import java.util.Map;
import java.util.UUID;

import com.google.common.collect.ImmutableMultimap;
import com.google.common.collect.Multimap;

import mod.beethoven92.betterendforge.common.init.ModItems;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.MobEffects;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.PotionEffect;
import net.minecraft.world.World;

public class CustomElytraItem extends ItemArmor {
    private static final UUID ARMORED_ARMOR_UUID = UUID.fromString("0d2e4f6a-8b1c-4d3e-9f5a-6b7c8d9e0f12");
    private static final UUID CRYSTALITE_ARMOR_UUID = UUID.fromString("1e3f5a7b-9c2d-4e4f-8a6b-7c8d9e0f1a23");
    private static final UUID ARMORED_KNOCKBACK_UUID = UUID.fromString("5c0b8f5c-4b6a-4a0d-9c3e-2f1d8c7a6b11");
    private static final UUID CRYSTALITE_KNOCKBACK_UUID = UUID.fromString("b3e6d2a4-7f8c-4c1d-8e2f-9a0b1c2d3e4f");

    private final float movementFactor;

    public CustomElytraItem(ArmorMaterial materialIn, int renderIndexIn, EntityEquipmentSlot equipmentSlotIn, int durability, float movementFactor) {
        super(materialIn, renderIndexIn, equipmentSlotIn);
        this.setMaxDamage(durability);
        this.movementFactor = movementFactor;
    }

    public float getMovementFactor() {
        return movementFactor;
    }

    @Override
    public Multimap<String, AttributeModifier> getItemAttributeModifiers(EntityEquipmentSlot equipmentSlot) {
        Multimap<String, AttributeModifier> superModifiers = super.getItemAttributeModifiers(equipmentSlot);
        ImmutableMultimap.Builder<String, AttributeModifier> builder = ImmutableMultimap.builder();
        for (Map.Entry<String, AttributeModifier> entry : superModifiers.entries()) {
            if (equipmentSlot == EntityEquipmentSlot.CHEST
                    && SharedMonsterAttributes.ARMOR.getName().equals(entry.getKey())) {
                continue;
            }
            builder.put(entry.getKey(), entry.getValue());
        }
        if (equipmentSlot == EntityEquipmentSlot.CHEST) {
            if (this == ModItems.ARMORED_ELYTRA) {
                builder.put(SharedMonsterAttributes.ARMOR.getName(),
                        new AttributeModifier(ARMORED_ARMOR_UUID, "Armor modifier", 7.5D, 0));
                builder.put(SharedMonsterAttributes.KNOCKBACK_RESISTANCE.getName(),
                        new AttributeModifier(ARMORED_KNOCKBACK_UUID, "Elytra knockback resistance", 0.2D, 0));
            } else if (this == ModItems.CRYSTAL_ELYTRA) {
                builder.put(SharedMonsterAttributes.ARMOR.getName(),
                        new AttributeModifier(CRYSTALITE_ARMOR_UUID, "Armor modifier", 6.5D, 0));
                builder.put(SharedMonsterAttributes.KNOCKBACK_RESISTANCE.getName(),
                        new AttributeModifier(CRYSTALITE_KNOCKBACK_UUID, "Elytra knockback resistance", 0.1D, 0));
            }
        }
        return builder.build();
    }

    @Override
    public boolean getIsRepairable(ItemStack toRepair, ItemStack repair) {
        if (this == ModItems.CRYSTAL_ELYTRA) {
            return repair.getItem() == ModItems.ENCHANTED_MEMBRANE;
        }
        if (this == ModItems.ARMORED_ELYTRA) {
            return repair.getItem() == ModItems.AETERNIUM_FORGED_PLATE;
        }
        return super.getIsRepairable(toRepair, repair);
    }

    @Override
    public void onArmorTick(World world, EntityPlayer player, ItemStack stack) {
        if (this == ModItems.CRYSTAL_ELYTRA) {
            player.addPotionEffect(new PotionEffect(MobEffects.HASTE, 80, 0, true, false));
        }
    }
}
