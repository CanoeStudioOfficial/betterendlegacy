package mod.beethoven92.betterendforge.common.recipes;

import mod.beethoven92.betterendforge.common.init.ModTags;
import mod.beethoven92.betterendforge.common.item.HammerItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemTool;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.item.crafting.Ingredient;
import net.minecraft.util.NonNullList;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;

public class AnvilSmithingRecipe implements IRecipe {
	public final static String GROUP = "anvil_smithing";

	private ResourceLocation id;
	public final Ingredient input;
	public final ItemStack output;
	public final int damage;
	public final int inputCount;
	public final int level;
	public final int anvilLevel;

	public AnvilSmithingRecipe(ResourceLocation identifier, Ingredient input, ItemStack output, int inputCount,
							   int level, int damage, int anvilLevel) {
		this.id = identifier;
		this.input = input;
		this.output = output;
		this.inputCount = inputCount;
		this.level = level;
		this.damage = damage;
		this.anvilLevel = anvilLevel;
	}

	@Override
	public boolean matches(InventoryCrafting inv, World worldIn) {
		// Anvil smithing recipes are only valid in the 2-slot anvil grid, not the crafting table.
		if (inv.getSizeInventory() != 2) {
			return false;
		}
		int hammerSlot = getHammerSlot(inv);
		if (hammerSlot < 0) {
			return false;
		}
		ItemStack hammer = inv.getStackInSlot(hammerSlot);
		ItemStack material = inv.getStackInSlot(1 - hammerSlot);
		int materialCount = material.getCount();

		int level = ((HammerItem) hammer.getItem()).getHarvestLevel();
		return level >= this.level && this.input.apply(material) && materialCount >= this.inputCount;
	}

	public boolean matchesAnvil(InventoryCrafting inv, World worldIn, int anvilLevel) {
		return anvilLevel >= this.anvilLevel && matches(inv, worldIn);
	}

	public int getHammerSlot(InventoryCrafting inv) {
		for (int i = 0; i < 2; i++) {
			ItemStack stack = inv.getStackInSlot(i);
			if (!stack.isEmpty() && ModTags.HAMMERS.contains(stack.getItem())) {
				return i;
			}
		}
		return -1;
	}

	public boolean checkHammerDurability(InventoryCrafting craftingInventory, EntityPlayer player) {
		if (player.capabilities.isCreativeMode) return true;
		int hammerSlot = getHammerSlot(craftingInventory);
		if (hammerSlot < 0) return false;
		ItemStack hammer = craftingInventory.getStackInSlot(hammerSlot);
		int damage = hammer.getItemDamage() + this.damage;
		return damage < hammer.getMaxDamage();
	}

	@Override
	public NonNullList<Ingredient> getIngredients() {
		NonNullList<Ingredient> defaultedList = NonNullList.create();

		defaultedList.add(Ingredient.fromStacks(ModTags.HAMMERS.stream().filter(hammer -> {
			return ((HammerItem) hammer).getHarvestLevel() >= level;
		}).map(ItemStack::new).toArray(ItemStack[]::new)));

		// Needed for JEI to display the amount of input items required by this recipe
		ItemStack amount = new ItemStack(input.getMatchingStacks()[0].getItem(), inputCount);
		defaultedList.add(Ingredient.fromStacks(amount));

		return defaultedList;
	}

	@Override
	public ItemStack getCraftingResult(InventoryCrafting inv) {
		return this.output.copy();
	}

	@Override
	public NonNullList<ItemStack> getRemainingItems(InventoryCrafting inv) {
		NonNullList<ItemStack> remaining = NonNullList.withSize(inv.getSizeInventory(), ItemStack.EMPTY);
		int hammerSlot = getHammerSlot(inv);
		if (hammerSlot >= 0) {
			ItemStack hammer = inv.getStackInSlot(hammerSlot);
			ItemStack kept = hammer.copy();
			if (kept.isItemStackDamageable()) {
				int damage = kept.getItemDamage() + this.damage;
				if (damage >= kept.getMaxDamage()) {
					kept = ItemStack.EMPTY;
				} else {
					kept.setItemDamage(damage);
				}
			}
			remaining.set(hammerSlot, kept);
		}
		return remaining;
	}

	public ItemStack craft(InventoryCrafting craftingInventory, EntityPlayer player) {
		if (!player.capabilities.isCreativeMode) {
			if (!checkHammerDurability(craftingInventory, player)) return ItemStack.EMPTY;

			int hammerSlot = getHammerSlot(craftingInventory);
			ItemStack hammer = craftingInventory.getStackInSlot(hammerSlot);
			hammer.damageItem(this.damage, player);
		}
		return this.getCraftingResult(craftingInventory);
	}

	@Override
	public boolean canFit(int width, int height) {
		return true;
	}

	@Override
	public ItemStack getRecipeOutput() {
		return this.output;
	}

	@Override
	public IRecipe setRegistryName(ResourceLocation name) {
		this.id = name;
		return this;
	}

	@Override
	public ResourceLocation getRegistryName() {
		return this.id;
	}

	@Override
	public Class<IRecipe> getRegistryType() {
		return IRecipe.class;
	}

	@Override
	public boolean isDynamic() {
		return true;
	}
}
