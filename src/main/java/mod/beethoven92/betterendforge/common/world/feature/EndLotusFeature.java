package mod.beethoven92.betterendforge.common.world.feature;

import java.util.Random;

import mod.beethoven92.betterendforge.common.block.EndLotusSeedBlock;
import mod.beethoven92.betterendforge.common.init.ModBlocks;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class EndLotusFeature extends UnderwaterPlantScatter
{
	public EndLotusFeature(int radius) 
	{
		super(radius);
	}
	
	@Override
	protected int getChance() 
	{
		return 15;
	}

	@Override
	public void generateInner(World world, Random random, BlockPos blockPos)
	{
		EndLotusSeedBlock seed = (EndLotusSeedBlock) ModBlocks.END_LOTUS_SEED;
		seed.generate(world, random, blockPos);
	}
}
