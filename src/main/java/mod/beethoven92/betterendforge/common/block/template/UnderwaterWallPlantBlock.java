package mod.beethoven92.betterendforge.common.block.template;

import com.canoestudio.retrofuturecore.waterlog.Waterloggable;
import com.canoestudio.retrofuturecore.waterlog.Waterlogging;

import net.minecraft.block.Block;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class UnderwaterWallPlantBlock extends WallPlantBlock implements Waterloggable
{
	public UnderwaterWallPlantBlock()
	{
		super();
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
