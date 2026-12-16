package mod.beethoven92.betterendforge.common.tileentity;

import mod.beethoven92.betterendforge.common.block.EndComposterBlock;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.inventory.ISidedInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextComponentString;

public class EndComposterTileEntity extends TileEntity implements ISidedInventory
{
	public static final int SLOT_INPUT = 0;
	public static final int SLOT_OUTPUT = 1;

	private static final int[] TOP_SLOTS = {SLOT_INPUT};
	private static final int[] BOTTOM_SLOTS = {SLOT_OUTPUT};
	private static final int[] NO_SLOTS = {};

	private int level()
	{
		IBlockState state = this.world.getBlockState(this.pos);
		return state.getBlock() instanceof EndComposterBlock ? state.getValue(EndComposterBlock.LEVEL) : 0;
	}

	private boolean isReady()
	{
		return level() >= EndComposterBlock.READY;
	}

	@Override
	public int getSizeInventory()
	{
		return 2;
	}

	@Override
	public boolean isEmpty()
	{
		return !isReady();
	}

	@Override
	public ItemStack getStackInSlot(int index)
	{
		return index == SLOT_OUTPUT && isReady() ? new ItemStack(Items.DYE, 1, 15) : ItemStack.EMPTY;
	}

	@Override
	public ItemStack decrStackSize(int index, int count)
	{
		if (index != SLOT_OUTPUT || !isReady() || count <= 0)
		{
			return ItemStack.EMPTY;
		}
		EndComposterBlock.empty(this.world, this.pos);
		return new ItemStack(Items.DYE, 1, 15);
	}

	@Override
	public ItemStack removeStackFromSlot(int index)
	{
		return decrStackSize(index, 1);
	}

	@Override
	public void setInventorySlotContents(int index, ItemStack stack)
	{
		if (index == SLOT_INPUT && !stack.isEmpty())
		{
			EndComposterBlock.compostFromHopper(this.world, this.pos, stack);
		}
	}

	@Override
	public int getInventoryStackLimit()
	{
		return 1;
	}

	@Override
	public boolean isUsableByPlayer(EntityPlayer player)
	{
		return false;
	}

	@Override
	public void openInventory(EntityPlayer player)
	{
	}

	@Override
	public void closeInventory(EntityPlayer player)
	{
	}

	@Override
	public boolean isItemValidForSlot(int index, ItemStack stack)
	{
		return index == SLOT_INPUT && level() < EndComposterBlock.FULL && EndComposterBlock.chanceFor(stack) > 0.0F;
	}

	@Override
	public int[] getSlotsForFace(EnumFacing side)
	{
		if (side == EnumFacing.UP)
		{
			return TOP_SLOTS;
		}
		return side == EnumFacing.DOWN ? BOTTOM_SLOTS : NO_SLOTS;
	}

	@Override
	public boolean canInsertItem(int index, ItemStack itemStackIn, EnumFacing direction)
	{
		return direction == EnumFacing.UP && isItemValidForSlot(index, itemStackIn);
	}

	@Override
	public boolean canExtractItem(int index, ItemStack stack, EnumFacing direction)
	{
		return direction == EnumFacing.DOWN && index == SLOT_OUTPUT && isReady();
	}

	@Override
	public int getField(int id)
	{
		return 0;
	}

	@Override
	public void setField(int id, int value)
	{
	}

	@Override
	public int getFieldCount()
	{
		return 0;
	}

	@Override
	public void clear()
	{
	}

	@Override
	public String getName()
	{
		return "container.betterendforge.composter";
	}

	@Override
	public boolean hasCustomName()
	{
		return false;
	}

	@Override
	public ITextComponent getDisplayName()
	{
		return new TextComponentString("Composter");
	}
}
