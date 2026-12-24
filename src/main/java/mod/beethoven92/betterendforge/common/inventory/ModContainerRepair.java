package mod.beethoven92.betterendforge.common.inventory;

import mod.beethoven92.betterendforge.common.block.template.EndAnvilBlock;
import mod.beethoven92.betterendforge.common.recipes.AnvilSmithingRecipe;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.common.ForgeHooks;
import net.minecraftforge.fml.common.registry.ForgeRegistries;

public class ModContainerRepair extends net.minecraft.inventory.ContainerRepair {
    private final World world;
    private final BlockPos pos;
    private AnvilSmithingRecipe currentRecipe;
    private boolean suppressingUpdate;

    public ModContainerRepair(InventoryPlayer p_i45806_1_, World p_i45806_2_, EntityPlayer p_i45806_3_) {
        super(p_i45806_1_, p_i45806_2_, p_i45806_3_);
        this.world = p_i45806_2_;
        this.pos = BlockPos.ORIGIN;
        replaceOutputSlot();
    }

    public ModContainerRepair(InventoryPlayer p_i45807_1_, World p_i45807_2_, BlockPos p_i45807_3_, EntityPlayer p_i45807_4_) {
        super(p_i45807_1_, p_i45807_2_, p_i45807_3_, p_i45807_4_);
        this.world = p_i45807_2_;
        this.pos = p_i45807_3_;
        replaceOutputSlot();
    }

    private void replaceOutputSlot() {
        IInventory output = getSlot(2).inventory;
        Slot customOutput = new Slot(output, 0, 134, 47) {
            @Override
            public boolean isItemValid(ItemStack stack) {
                return false;
            }

            @Override
            public boolean canTakeStack(EntityPlayer playerIn) {
                if (currentRecipe != null) {
                    return this.getHasStack() && (playerIn.capabilities.isCreativeMode
                            || currentRecipe.checkHammerDurability(createCraftInventory(), playerIn));
                }
                return (playerIn.capabilities.isCreativeMode || playerIn.experienceLevel >= maximumCost)
                        && maximumCost > 0 && this.getHasStack();
            }

            @Override
            public ItemStack onTake(EntityPlayer thePlayer, ItemStack stack) {
                if (currentRecipe != null) {
                    takeAnvilSmithingResult(thePlayer);
                    return stack;
                }
                return takeVanillaResult(thePlayer, stack);
            }
        };
        this.inventorySlots.set(2, customOutput);
        this.inventoryItemStacks.set(2, ItemStack.EMPTY);
    }

    private InventoryCrafting createCraftInventory() {
        InventoryCrafting inv = new InventoryCrafting(new Container() {
            @Override
            public boolean canInteractWith(EntityPlayer playerIn) {
                return true;
            }
        }, 2, 1);
        inv.setInventorySlotContents(0, getSlot(0).getStack());
        inv.setInventorySlotContents(1, getSlot(1).getStack());
        return inv;
    }

    @Override
    public void updateRepairOutput() {
        if (suppressingUpdate) {
            return;
        }
        if (tryAnvilSmithing()) {
            return;
        }
        currentRecipe = null;
        super.updateRepairOutput();
    }

    private boolean tryAnvilSmithing() {
        IBlockState state = world.getBlockState(pos);
        if (!(state.getBlock() instanceof EndAnvilBlock)) {
            return false;
        }
        int anvilLevel = ((EndAnvilBlock) state.getBlock()).getLevel();
        InventoryCrafting inv = createCraftInventory();
        for (IRecipe recipe : ForgeRegistries.RECIPES.getValuesCollection()) {
            if (recipe instanceof AnvilSmithingRecipe) {
                AnvilSmithingRecipe smithing = (AnvilSmithingRecipe) recipe;
                if (smithing.matchesAnvil(inv, world, anvilLevel)) {
                    currentRecipe = smithing;
                    maximumCost = 0;
                    materialCost = 0;
                    getSlot(2).putStack(smithing.getCraftingResult(inv));
                    return true;
                }
            }
        }
        return false;
    }

    private void takeAnvilSmithingResult(EntityPlayer thePlayer) {
        AnvilSmithingRecipe recipe = currentRecipe;
        currentRecipe = null;
        if (recipe == null) {
            return;
        }
        suppressingUpdate = true;
        try {
            InventoryCrafting inv = createCraftInventory();
            int hammerSlot = recipe.getHammerSlot(inv);
            if (hammerSlot >= 0 && !thePlayer.capabilities.isCreativeMode) {
                ItemStack hammer = getSlot(hammerSlot).getStack();
                hammer.damageItem(recipe.damage, thePlayer);
                getSlot(hammerSlot).putStack(hammer.isEmpty() ? ItemStack.EMPTY : hammer);
            }
            if (hammerSlot >= 0) {
                int materialSlot = 1 - hammerSlot;
                ItemStack material = getSlot(materialSlot).getStack();
                if (!material.isEmpty()) {
                    material.shrink(recipe.inputCount);
                    getSlot(materialSlot).putStack(material.isEmpty() ? ItemStack.EMPTY : material);
                }
            }
            getSlot(2).putStack(ItemStack.EMPTY);
            maximumCost = 0;
            materialCost = 0;
            if (!world.isRemote) {
                world.playEvent(1030, pos, 0);
            }
        } finally {
            suppressingUpdate = false;
        }
        updateRepairOutput();
    }

    private ItemStack takeVanillaResult(EntityPlayer thePlayer, ItemStack stack) {
        suppressingUpdate = true;
        try {
            if (!thePlayer.capabilities.isCreativeMode) {
                thePlayer.addExperienceLevel(-maximumCost);
            }
            ForgeHooks.onAnvilRepair(thePlayer, stack, getSlot(0).getStack(), getSlot(1).getStack());
            IInventory inputSlots = getSlot(0).inventory;
            inputSlots.setInventorySlotContents(0, ItemStack.EMPTY);
            if (materialCost > 0) {
                ItemStack material = inputSlots.getStackInSlot(1);
                if (!material.isEmpty() && material.getCount() > materialCost) {
                    material.shrink(materialCost);
                    inputSlots.setInventorySlotContents(1, material);
                } else {
                    inputSlots.setInventorySlotContents(1, ItemStack.EMPTY);
                }
            } else {
                inputSlots.setInventorySlotContents(1, ItemStack.EMPTY);
            }
            maximumCost = 0;
            materialCost = 0;
            if (!world.isRemote) {
                world.playEvent(1030, pos, 0);
            }
        } finally {
            suppressingUpdate = false;
        }
        updateRepairOutput();
        return stack;
    }

    @Override
    public boolean canInteractWith(EntityPlayer playerIn) {
        if (!(this.world.getBlockState(this.pos).getBlock() instanceof EndAnvilBlock)) {
            return false;
        } else {
            return playerIn.getDistanceSq((double) this.pos.getX() + 0.5D, (double) this.pos.getY() + 0.5D, (double) this.pos.getZ() + 0.5D) <= 64.0D;
        }
    }
}
