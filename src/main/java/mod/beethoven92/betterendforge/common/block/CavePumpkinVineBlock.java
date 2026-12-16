package mod.beethoven92.betterendforge.common.block;

import java.util.Random;

import mod.beethoven92.betterendforge.common.block.template.PlantBlockWithAge;
import mod.beethoven92.betterendforge.common.init.ModBlocks;
import mod.beethoven92.betterendforge.common.util.BlockHelper;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

public class CavePumpkinVineBlock extends PlantBlockWithAge
{
	private static final AxisAlignedBB SHAPE = new AxisAlignedBB(4D / 16D, 0D, 4D / 16D, 12D / 16D, 1D, 12D / 16D);

	public CavePumpkinVineBlock()
	{
		super(Material.PLANTS);
	}

	@Override
	public AxisAlignedBB getBoundingBox(IBlockState state, IBlockAccess source, BlockPos pos)
	{
		return SHAPE;
	}

	@Override
	public EnumOffsetType getOffsetType()
	{
		return EnumOffsetType.NONE;
	}

	// 26.3 用 BlocksHelper.isDecorationSupport(上方方块, DOWN) 判断能否吊在天花板下，
	// 1.12 用 isSideSolid(DOWN)（或树叶）等价实现。
	@Override
	public boolean canPlaceBlockAt(World worldIn, BlockPos pos)
	{
		BlockPos above = pos.up();
		IBlockState state = worldIn.getBlockState(above);
		return state.isSideSolid(worldIn, above, EnumFacing.DOWN) || state.getBlock().isLeaves(state, worldIn, above);
	}

	@Override
	public boolean canGrow(World worldIn, BlockPos pos, IBlockState state, boolean isClient)
	{
		return state.getValue(AGE) < 3;
	}

	@Override
	public boolean canUseBonemeal(World worldIn, Random rand, BlockPos pos, IBlockState state)
	{
		return state.getValue(AGE) < 3;
	}

	// 26.3 的 performBonemeal：下方可替换（或还是小南瓜）时推进阶段，
	// age 2 生成小南瓜、age 3 长成完整南瓜。1.12 的 IGrowable#grow 就是它的等价入口。
	@Override
	public void grow(World worldIn, Random rand, BlockPos pos, IBlockState state)
	{
		int age = state.getValue(AGE);
		IBlockState down = worldIn.getBlockState(pos.down());
		boolean downReplaceable = down.getMaterial().isReplaceable();
		boolean downSmallPumpkin = down.getBlock() == ModBlocks.CAVE_PUMPKIN && down.getValue(CavePumpkinBlock.SMALL);
		if (!downReplaceable && !downSmallPumpkin)
		{
			return;
		}
		if (age < 3)
		{
			BlockHelper.setWithUpdate(worldIn, pos, state.withProperty(AGE, age + 1));
		}
		if (age == 2)
		{
			BlockHelper.setWithoutUpdate(worldIn, pos.down(), ModBlocks.CAVE_PUMPKIN.getDefaultState().withProperty(CavePumpkinBlock.SMALL, true));
		}
		else if (age == 3)
		{
			BlockHelper.setWithoutUpdate(worldIn, pos.down(), ModBlocks.CAVE_PUMPKIN.getDefaultState());
		}
	}

	// 26.3 的随机刻逻辑封装在 bclib 的 BasePlantWithAgeBlock 里，这里用每次随机刻调用上面的生长逻辑等价实现
	@Override
	public void updateTick(World worldIn, BlockPos pos, IBlockState state, Random rand)
	{
		if (!worldIn.isAreaLoaded(pos, 1))
		{
			return;
		}
		if (rand.nextInt(4) == 0)
		{
			grow(worldIn, rand, pos, state);
		}
	}

	// 26.3 的 updateShape：下方不再是洞穴南瓜时，茎回退到 age 1；失去天花板支撑则直接掉落
	@Override
	public void neighborChanged(IBlockState state, World worldIn, BlockPos pos, Block blockIn, BlockPos fromPos)
	{
		super.neighborChanged(state, worldIn, pos, blockIn, fromPos);
		if (worldIn.getBlockState(pos).getBlock() != this)
		{
			return;
		}
		if (state.getValue(AGE) > 1 && worldIn.getBlockState(pos.down()).getBlock() != ModBlocks.CAVE_PUMPKIN)
		{
			BlockHelper.setWithoutUpdate(worldIn, pos, state.withProperty(AGE, 1));
		}
	}

	// 26.3 中 growAdult 为空实现，生长全部发生在上述阶段推进里
	@Override
	public void growAdult(World world, Random random, BlockPos pos)
	{
	}
}
