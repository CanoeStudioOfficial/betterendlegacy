package mod.beethoven92.betterendforge.common.block.template;

import com.canoestudio.retrofuturecore.waterlog.Waterloggable;
import com.canoestudio.retrofuturecore.waterlog.Waterlogging;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class UnderwaterWallPlantBlock extends WallPlantBlock implements Waterloggable
{
	private static final ThreadLocal<Boolean> PLACING_IN_WATER = ThreadLocal.withInitial(() -> Boolean.FALSE);

	public UnderwaterWallPlantBlock()
	{
		super();
	}

	@Override
	public IBlockState getStateForPlacement(World worldIn, BlockPos pos, EnumFacing facing, float hitX, float hitY, float hitZ, int meta, EntityLivingBase placer, EnumHand hand)
	{
		PLACING_IN_WATER.set(worldIn.getBlockState(pos).getMaterial() == Material.WATER);
		return super.getStateForPlacement(worldIn, pos, facing, hitX, hitY, hitZ, meta, placer, hand);
	}

	@Override
	public void onBlockPlacedBy(World worldIn, BlockPos pos, IBlockState state, EntityLivingBase placer, ItemStack stack)
	{
		if (Boolean.TRUE.equals(PLACING_IN_WATER.get()))
		{
			PLACING_IN_WATER.set(false);
			if (!worldIn.isRemote && !Waterlogging.hasWater(worldIn, pos))
			{
				// 放进流动/下落水时补回含水，避免放置时消耗水并随后因 hasWater 校验被移除
				Waterlogging.setWater(worldIn, pos, true, 2);
			}
		}
	}

	public boolean isValidPosition(IBlockState state, World worldIn, BlockPos pos)
	{
		return Waterlogging.hasWater(worldIn, pos) && super.isValidPosition(state, worldIn, pos);
	}

	@Override
	public boolean canPlaceBlockAt(World worldIn, BlockPos pos)
	{
		return Waterlogging.hasWater(worldIn, pos) && super.canPlaceBlockAt(worldIn, pos);
	}

	@Override
	public IBlockState getStateFromMeta(int meta)
	{
		return this.getDefaultState()
				.withProperty(FACING, EnumFacing.byHorizontalIndex(meta & 3));
	}

	@Override
	public int getMetaFromState(IBlockState state)
	{
		return state.getValue(FACING).getHorizontalIndex();
	}

	@Override
	protected BlockStateContainer createBlockState()
	{
		return new BlockStateContainer(this, FACING);
	}

	@Override
	public void neighborChanged(IBlockState state, World worldIn, BlockPos pos, Block blockIn, BlockPos fromPos)
	{
		if (!this.isValidPosition(state, worldIn, pos))
		{
			worldIn.setBlockToAir(pos);
		}
	}
}
