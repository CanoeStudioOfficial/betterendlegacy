package mod.beethoven92.betterendforge.common.block.template;

import java.util.Random;

import mod.beethoven92.betterendforge.common.init.ModBlocks;
import mod.beethoven92.betterendforge.common.tileentity.EndFurnaceTileEntity;
import mod.beethoven92.betterendforge.core.duck.BlockFurnaceAccessor;
import net.minecraft.block.BlockFurnace;
import net.minecraft.block.properties.IProperty;
import net.minecraft.block.properties.PropertyBool;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.init.SoundEvents;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

public class EndFurnaceBlock extends BlockFurnace {
	public EndFurnaceBlock(boolean lit) {
		super(lit);
	}

	@Override
	public TileEntity createTileEntity(World world, IBlockState state) {
		return new EndFurnaceTileEntity();
	}

	@Override
	public Item getItemDropped(IBlockState state, Random rand, int fortune) {
		Item item = Item.getItemFromBlock(this);
		return item == net.minecraft.init.Items.AIR ? Item.getItemFromBlock(ModBlocks.END_STONE_FURNACE) : item;
	}

	@Override
	public ItemStack getItem(World worldIn, BlockPos pos, IBlockState state) {
		Item item = getItemDropped(state, worldIn.rand, 0);
		return new ItemStack(item);
	}

	public static void setState(boolean lit, World world, BlockPos pos) {
		IBlockState state = world.getBlockState(pos);
		TileEntity tileentity = world.getTileEntity(pos);
		BlockFurnaceAccessor.setKeepInventory(true);
		if (state.getBlock() instanceof Lit) {
			IBlockState newState = state.withProperty(Lit.LIT, lit);
			world.setBlockState(pos, newState, 3);
			world.setBlockState(pos, newState, 3);
		}
		BlockFurnaceAccessor.setKeepInventory(false);
		if (tileentity != null) {
			tileentity.validate();
			world.setTileEntity(pos, tileentity);
		}
	}

	/**
	 * Single-block furnace with a {@code lit} blockstate property, matching the 26.3 blockstates
	 * (used by the seven stone furnaces).
	 */
	public static class Lit extends EndFurnaceBlock {
		public static final PropertyBool LIT = PropertyBool.create("lit");

		public Lit() {
			super(false);
		}

		@Override
		protected BlockStateContainer createBlockState() {
			return new BlockStateContainer(this, new IProperty[] { FACING, LIT });
		}

		@Override
		public IBlockState getStateFromMeta(int meta) {
			EnumFacing facing = EnumFacing.byIndex(meta & 7);
			if (facing.getAxis() == EnumFacing.Axis.Y) {
				facing = EnumFacing.NORTH;
			}
			return this.getDefaultState().withProperty(FACING, facing).withProperty(LIT, (meta & 8) != 0);
		}

		@Override
		public int getMetaFromState(IBlockState state) {
			int meta = state.getValue(FACING).getIndex();
			if (state.getValue(LIT)) {
				meta |= 8;
			}
			return meta;
		}

		@Override
		public int getLightValue(IBlockState state) {
			return state.getValue(LIT) ? 13 : 0;
		}

		@Override
		@SideOnly(Side.CLIENT)
		@SuppressWarnings("incomplete-switch")
		public void randomDisplayTick(IBlockState stateIn, World worldIn, BlockPos pos, Random rand) {
			if (!stateIn.getValue(LIT)) {
				return;
			}
			EnumFacing enumfacing = stateIn.getValue(FACING);
			double d0 = (double) pos.getX() + 0.5D;
			double d1 = (double) pos.getY() + rand.nextDouble() * 6.0D / 16.0D;
			double d2 = (double) pos.getZ() + 0.5D;
			double d3 = 0.52D;
			double d4 = rand.nextDouble() * 0.6D - 0.3D;

			if (rand.nextDouble() < 0.1D) {
				worldIn.playSound((double) pos.getX() + 0.5D, (double) pos.getY(), (double) pos.getZ() + 0.5D,
						SoundEvents.BLOCK_FURNACE_FIRE_CRACKLE, SoundCategory.BLOCKS, 1.0F, 1.0F, false);
			}

			switch (enumfacing) {
				case WEST:
					worldIn.spawnParticle(EnumParticleTypes.SMOKE_NORMAL, d0 - d3, d1, d2 + d4, 0.0D, 0.0D, 0.0D);
					worldIn.spawnParticle(EnumParticleTypes.FLAME, d0 - d3, d1, d2 + d4, 0.0D, 0.0D, 0.0D);
					break;
				case EAST:
					worldIn.spawnParticle(EnumParticleTypes.SMOKE_NORMAL, d0 + d3, d1, d2 + d4, 0.0D, 0.0D, 0.0D);
					worldIn.spawnParticle(EnumParticleTypes.FLAME, d0 + d3, d1, d2 + d4, 0.0D, 0.0D, 0.0D);
					break;
				case NORTH:
					worldIn.spawnParticle(EnumParticleTypes.SMOKE_NORMAL, d0 + d4, d1, d2 - d3, 0.0D, 0.0D, 0.0D);
					worldIn.spawnParticle(EnumParticleTypes.FLAME, d0 + d4, d1, d2 - d3, 0.0D, 0.0D, 0.0D);
					break;
				case SOUTH:
					worldIn.spawnParticle(EnumParticleTypes.SMOKE_NORMAL, d0 + d4, d1, d2 + d3, 0.0D, 0.0D, 0.0D);
					worldIn.spawnParticle(EnumParticleTypes.FLAME, d0 + d4, d1, d2 + d3, 0.0D, 0.0D, 0.0D);
					break;
			}
		}
	}
}
