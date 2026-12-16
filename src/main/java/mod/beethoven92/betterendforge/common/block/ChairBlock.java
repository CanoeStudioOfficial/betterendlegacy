package mod.beethoven92.betterendforge.common.block;

import mod.beethoven92.betterendforge.common.entity.EntityChair;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyBool;
import net.minecraft.block.properties.PropertyDirection;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.Mirror;
import net.minecraft.util.NonNullList;
import net.minecraft.util.Rotation;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

public class ChairBlock extends Block
{
	public static final PropertyDirection FACING = PropertyDirection.create("facing", EnumFacing.Plane.HORIZONTAL);
	public static final PropertyBool TOP = PropertyBool.create("top");
	private static final AxisAlignedBB SHAPE_BOTTOM = new AxisAlignedBB(3.0D / 16.0D, 0.0D, 3.0D / 16.0D, 13.0D / 16.0D, 1.0D, 13.0D / 16.0D);
	private static final AxisAlignedBB SHAPE_TOP = new AxisAlignedBB(3.0D / 16.0D, 0.0D, 3.0D / 16.0D, 13.0D / 16.0D, 6.0D / 16.0D, 13.0D / 16.0D);
	private static final AxisAlignedBB COLLIDER = new AxisAlignedBB(3.0D / 16.0D, 0.0D, 3.0D / 16.0D, 13.0D / 16.0D, 10.0D / 16.0D, 13.0D / 16.0D);
	private static final double SEAT_HEIGHT = 7.0D / 16.0D;

	public ChairBlock()
	{
		super(Material.WOOD);
		this.setDefaultState(this.blockState.getBaseState().withProperty(FACING, EnumFacing.NORTH).withProperty(TOP, Boolean.FALSE));
	}

	@Override
	public IBlockState getStateForPlacement(World world, BlockPos pos, EnumFacing facing, float hitX, float hitY, float hitZ, int meta, EntityLivingBase placer, EnumHand hand)
	{
		return this.getDefaultState().withProperty(FACING, placer.getHorizontalFacing().getOpposite());
	}

	@Override
	public boolean canPlaceBlockAt(World worldIn, BlockPos pos)
	{
		return super.canPlaceBlockAt(worldIn, pos) && worldIn.getBlockState(pos.up()).getBlock().isReplaceable(worldIn, pos.up());
	}

	@Override
	public void onBlockPlacedBy(World world, BlockPos pos, IBlockState state, EntityLivingBase placer, ItemStack stack)
	{
		if (!world.isRemote)
		{
			world.setBlockState(pos.up(), state.withProperty(TOP, Boolean.TRUE), 3);
		}
	}

	@Override
	public void neighborChanged(IBlockState state, World world, BlockPos pos, Block blockIn, BlockPos fromPos)
	{
		if (!world.isRemote)
		{
			if (state.getValue(TOP))
			{
				if (world.getBlockState(pos.down()).getBlock() != this)
				{
					world.setBlockToAir(pos);
				}
			}
			else if (world.getBlockState(pos.up()).getBlock() != this)
			{
				world.setBlockToAir(pos);
				dropBlockAsItem(world, pos, state, 0);
			}
		}
	}

	@Override
	public IBlockState withRotation(IBlockState state, Rotation rot)
	{
		return state.withProperty(FACING, rot.rotate(state.getValue(FACING)));
	}

	@Override
	public IBlockState withMirror(IBlockState state, Mirror mirrorIn)
	{
		return state.withRotation(mirrorIn.toRotation(state.getValue(FACING)));
	}

	@Override
	public boolean isOpaqueCube(IBlockState state)
	{
		return false;
	}

	@Override
	public boolean isFullCube(IBlockState state)
	{
		return false;
	}

	@Override
	public AxisAlignedBB getBoundingBox(IBlockState state, IBlockAccess source, BlockPos pos)
	{
		return state.getValue(TOP) ? SHAPE_TOP : SHAPE_BOTTOM;
	}

	@Override
	public AxisAlignedBB getCollisionBoundingBox(IBlockState blockState, IBlockAccess worldIn, BlockPos pos)
	{
		return blockState.getValue(TOP) ? NULL_AABB : COLLIDER;
	}

	@Override
	public void getDrops(NonNullList<ItemStack> drops, IBlockAccess world, BlockPos pos, IBlockState state, int fortune)
	{
		if (!state.getValue(TOP))
		{
			drops.add(new ItemStack(this));
		}
	}

	@Override
	public boolean onBlockActivated(World world, BlockPos pos, IBlockState state, EntityPlayer player, EnumHand hand, EnumFacing facing, float hitX, float hitY, float hitZ)
	{
		if (state.getValue(TOP))
		{
			pos = pos.down();
			state = world.getBlockState(pos);
		}
		if (player.isSneaking() || player.isSpectator())
		{
			return false;
		}
		if (world.isRemote)
		{
			return true;
		}
		return EntityChair.sit(world, pos, state.getValue(FACING).getOpposite().getHorizontalAngle(), SEAT_HEIGHT, player);
	}

	@Override
	public IBlockState getStateFromMeta(int meta)
	{
		return this.getDefaultState()
				.withProperty(FACING, EnumFacing.byHorizontalIndex(meta & 3))
				.withProperty(TOP, (meta & 4) != 0);
	}

	@Override
	public int getMetaFromState(IBlockState state)
	{
		int meta = state.getValue(FACING).getHorizontalIndex();
		if (state.getValue(TOP))
		{
			meta |= 4;
		}
		return meta;
	}

	@Override
	protected BlockStateContainer createBlockState()
	{
		return new BlockStateContainer(this, FACING, TOP);
	}
}
