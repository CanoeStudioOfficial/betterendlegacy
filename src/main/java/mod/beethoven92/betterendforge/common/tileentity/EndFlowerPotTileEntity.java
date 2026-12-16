package mod.beethoven92.betterendforge.common.tileentity;

import mod.beethoven92.betterendforge.common.block.EndFlowerPotBlock;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.play.server.SPacketUpdateTileEntity;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.registry.ForgeRegistries;

public class EndFlowerPotTileEntity extends TileEntity
{
	private Block soil;
	private Block plant;

	public Block getSoil()
	{
		return soil;
	}

	public Block getPlant()
	{
		return plant;
	}

	public void setSoil(Block soil)
	{
		this.soil = soil;
		onChange();
	}

	public void setPlant(Block plant)
	{
		this.plant = plant;
		onChange();
	}

	private void onChange()
	{
		if (world != null && !world.isRemote)
		{
			IBlockState state = world.getBlockState(pos);
			if (state.getBlock() instanceof EndFlowerPotBlock)
			{
				int light = plant == null ? 0 : Math.min(3, plant.getLightValue(plant.getDefaultState()) / 5);
				IBlockState newState = state.withProperty(EndFlowerPotBlock.POT_LIGHT, light);
				if (newState != state)
				{
					world.setBlockState(pos, newState, 2);
				}
				world.notifyBlockUpdate(pos, state, newState, 3);
			}
		}
		markDirty();
	}

	@Override
	public void readFromNBT(NBTTagCompound compound)
	{
		super.readFromNBT(compound);
		soil = blockFromString(compound.getString("soil"));
		plant = blockFromString(compound.getString("plant"));
	}

	@Override
	public NBTTagCompound writeToNBT(NBTTagCompound compound)
	{
		super.writeToNBT(compound);
		if (soil != null && soil.getRegistryName() != null)
		{
			compound.setString("soil", soil.getRegistryName().toString());
		}
		if (plant != null && plant.getRegistryName() != null)
		{
			compound.setString("plant", plant.getRegistryName().toString());
		}
		return compound;
	}

	private static Block blockFromString(String value)
	{
		if (value == null || value.isEmpty())
		{
			return null;
		}
		Block block = ForgeRegistries.BLOCKS.getValue(new ResourceLocation(value));
		return block != null && block.getRegistryName() != null ? block : null;
	}

	@Override
	public NBTTagCompound getUpdateTag()
	{
		return writeToNBT(new NBTTagCompound());
	}

	@Override
	public SPacketUpdateTileEntity getUpdatePacket()
	{
		return new SPacketUpdateTileEntity(pos, 1, getUpdateTag());
	}

	@Override
	public void onDataPacket(NetworkManager net, SPacketUpdateTileEntity pkt)
	{
		readFromNBT(pkt.getNbtCompound());
	}

	@Override
	public void handleUpdateTag(NBTTagCompound tag)
	{
		readFromNBT(tag);
	}
}
