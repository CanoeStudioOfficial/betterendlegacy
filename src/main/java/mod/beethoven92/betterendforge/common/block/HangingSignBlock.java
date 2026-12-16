package mod.beethoven92.betterendforge.common.block;

import java.util.Random;

import mod.beethoven92.betterendforge.common.tileentity.EndHangingSignTileEntity;
import net.minecraft.block.Block;
import net.minecraft.block.BlockSign;
import net.minecraft.block.properties.PropertyBool;
import net.minecraft.block.properties.PropertyInteger;
import net.minecraft.block.state.BlockFaceShape;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.BlockRenderLayer;
import net.minecraft.util.EnumBlockRenderType;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.Mirror;
import net.minecraft.util.Rotation;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

public class HangingSignBlock extends BlockSign
{
	public static final PropertyInteger ROTATION = PropertyInteger.create("rotation", 0, 15);
	public static final PropertyBool ATTACHED = PropertyBool.create("attached");

	private static final AxisAlignedBB ANY = box(3, 0, 3, 13, 16, 13);
	private static final AxisAlignedBB ALONG_X = box(1, 0, 7, 15, 10, 9);
	private static final AxisAlignedBB ALONG_Z = box(7, 0, 1, 9, 10, 15);

	public Item item;

	private static AxisAlignedBB box(double x1, double y1, double z1, double x2, double y2, double z2)
	{
		return new AxisAlignedBB(x1 / 16.0D, y1 / 16.0D, z1 / 16.0D, x2 / 16.0D, y2 / 16.0D, z2 / 16.0D);
	}

	public HangingSignBlock()
	{
		this.disableStats();
		this.setDefaultState(this.blockState.getBaseState().withProperty(ROTATION, 0).withProperty(ATTACHED, Boolean.FALSE));
	}

	@Override
	public EnumBlockRenderType getRenderType(IBlockState state)
	{
		return EnumBlockRenderType.MODEL;
	}

	@Override
	@SideOnly(Side.CLIENT)
	public BlockRenderLayer getRenderLayer()
	{
		return BlockRenderLayer.CUTOUT;
	}

	@Override
	public TileEntity createNewTileEntity(World worldIn, int meta)
	{
		return new EndHangingSignTileEntity();
	}

	@Override
	public Item getItemDropped(IBlockState state, Random rand, int fortune)
	{
		return this.item;
	}

	@Override
	public ItemStack getItem(World worldIn, BlockPos pos, IBlockState state)
	{
		return new ItemStack(this.item);
	}

	@Override
	public BlockFaceShape getBlockFaceShape(IBlockAccess worldIn, IBlockState state, BlockPos pos, EnumFacing face)
	{
		return BlockFaceShape.UNDEFINED;
	}

	@Override
	public void neighborChanged(IBlockState state, World world, BlockPos pos, Block blockIn, BlockPos fromPos)
	{
		if (!canStay(world, pos, state))
		{
			dropBlockAsItem(world, pos, state, 0);
			world.setBlockToAir(pos);
		}
	}

	@Override
	public boolean canPlaceBlockAt(World worldIn, BlockPos pos)
	{
		return worldIn.getBlockState(pos).getBlock().isReplaceable(worldIn, pos);
	}

	public boolean canStay(World world, BlockPos pos, IBlockState state)
	{
		return holdsCenter(world, pos.up());
	}

	public static boolean holdsCenter(World world, BlockPos above)
	{
		IBlockState state = world.getBlockState(above);
		if (state.isSideSolid(world, above, EnumFacing.DOWN))
		{
			return true;
		}
		if (state.getBlock() instanceof HangingSignBlock)
		{
			return false;
		}
		AxisAlignedBB box = state.getCollisionBoundingBox(world, above);
		if (box == null || box == Block.NULL_AABB)
		{
			return false;
		}
		return box.minY <= 0.0D && box.minX <= 7.0D / 16.0D && box.maxX >= 9.0D / 16.0D
				&& box.minZ <= 7.0D / 16.0D && box.maxZ >= 9.0D / 16.0D;
	}

	public static boolean fullBelow(World world, BlockPos above)
	{
		return world.getBlockState(above).getBlockFaceShape(world, above, EnumFacing.DOWN) == BlockFaceShape.SOLID;
	}

	@Override
	protected BlockStateContainer createBlockState()
	{
		return new BlockStateContainer(this, ROTATION, ATTACHED);
	}

	@Override
	public IBlockState getStateFromMeta(int meta)
	{
		return this.getDefaultState().withProperty(ROTATION, meta & 15);
	}

	@Override
	public int getMetaFromState(IBlockState state)
	{
		return state.getValue(ROTATION);
	}

	@Override
	public IBlockState getActualState(IBlockState state, IBlockAccess worldIn, BlockPos pos)
	{
		TileEntity tile = worldIn.getTileEntity(pos);
		return state.withProperty(ATTACHED, tile instanceof EndHangingSignTileEntity && ((EndHangingSignTileEntity) tile).isAttached());
	}

	@Override
	public AxisAlignedBB getBoundingBox(IBlockState state, IBlockAccess source, BlockPos pos)
	{
		int rotation = state.getValue(ROTATION);
		return rotation == 0 || rotation == 8 ? ALONG_X : rotation == 4 || rotation == 12 ? ALONG_Z : ANY;
	}

	@Override
	public IBlockState withRotation(IBlockState state, Rotation rot)
	{
		return state.withProperty(ROTATION, rot.rotate(state.getValue(ROTATION), 16));
	}

	@Override
	public IBlockState withMirror(IBlockState state, Mirror mirrorIn)
	{
		return state.withProperty(ROTATION, mirrorIn.mirrorRotation(state.getValue(ROTATION), 16));
	}
}
