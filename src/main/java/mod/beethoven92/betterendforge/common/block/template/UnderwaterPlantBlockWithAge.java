package mod.beethoven92.betterendforge.common.block.template;

import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.block.properties.PropertyInteger;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.IBlockAccess;

public abstract class UnderwaterPlantBlockWithAge extends UnderwaterPlantBlock
{
	public static final PropertyInteger AGE = PropertyInteger.create("age", 0, 3);

	public UnderwaterPlantBlockWithAge()
	{
		super(Material.PLANTS);
		this.setDefaultState(this.blockState.getBaseState().withProperty(AGE, 0));
	}

	public abstract void doGrow(World world, Random random, BlockPos pos);

	protected void advance(World worldIn, Random rand, BlockPos pos, IBlockState state)
	{
		int age = state.getValue(AGE);
		if (age < 3)
		{
			worldIn.setBlockState(pos, state.withProperty(AGE, age + 1), 3);
		}
		else
		{
			doGrow(worldIn, rand, pos);
		}
	}

	@Override
	public void updateTick(World worldIn, BlockPos pos, IBlockState state, Random rand)
	{
		if (!validateSurvival(worldIn, pos, state))
		{
			return;
		}
		if (rand.nextInt(4) == 0)
		{
			advance(worldIn, rand, pos, state);
		}
	}

	@Override
	public boolean canGrow(World worldIn, BlockPos pos, IBlockState state, boolean isClient)
	{
		return true;
	}

	@Override
	public boolean canUseBonemeal(World worldIn, Random rand, BlockPos pos, IBlockState state)
	{
		return true;
	}

	/**
	 * 骨粉：每次都推进一个阶段（age 0 -> 1 -> 2 -> 3），age == 3 时调用 doGrow 长出茎/成熟植株，
	 * 与 26.3 的 HydraluxSaplingBlock#grow 一致（主动骨粉不再受随机刻的 1/4 概率影响，
	 * 否则玩家点击骨粉时绝大多数次数看不到任何“茎生长”）。
	 */
	@Override
	public void grow(World worldIn, Random rand, BlockPos pos, IBlockState state)
	{
		if (!worldIn.isAreaLoaded(pos, 1))
		{
			return;
		}
		advance(worldIn, rand, pos, state);
	}

	@Override
	protected BlockStateContainer createBlockState()
	{
		return new BlockStateContainer(this, AGE);
	}

	@Override
	public IBlockState getStateFromMeta(int meta)
	{
		return this.getDefaultState().withProperty(AGE, net.minecraft.util.math.MathHelper.clamp(meta, 0, 3));
	}

	@Override
	public int getMetaFromState(IBlockState state)
	{
		return state.getValue(AGE);
	}
}
