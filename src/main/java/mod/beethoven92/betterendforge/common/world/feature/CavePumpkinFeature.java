package mod.beethoven92.betterendforge.common.world.feature;

import java.util.Random;

import mod.beethoven92.betterendforge.common.block.CavePumpkinBlock;
import mod.beethoven92.betterendforge.common.block.template.PlantBlockWithAge;
import mod.beethoven92.betterendforge.common.init.ModBlocks;
import mod.beethoven92.betterendforge.common.init.ModTags;
import mod.beethoven92.betterendforge.common.util.BlockHelper;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.gen.feature.WorldGenerator;

public class CavePumpkinFeature extends WorldGenerator
{
	@Override
	public boolean generate(World world, Random rand, BlockPos pos)
	{
		// 26.3 用 CommonBlockTags.END_STONES 判断天花板上方方块，1.12 用 ModTags.END_GROUND 等价
		if (!ModTags.END_GROUND.contains(world.getBlockState(pos.up()).getBlock()) || !world.isAirBlock(pos) || !world.isAirBlock(pos.down()))
		{
			return false;
		}

		int age = rand.nextInt(4);
		BlockHelper.setWithoutUpdate(world, pos, ModBlocks.CAVE_PUMPKIN_SEED.getDefaultState().withProperty(PlantBlockWithAge.AGE, age));
		if (age > 1)
		{
			BlockHelper.setWithoutUpdate(world, pos.down(), ModBlocks.CAVE_PUMPKIN.getDefaultState().withProperty(CavePumpkinBlock.SMALL, age < 3));
		}

		return true;
	}
}
