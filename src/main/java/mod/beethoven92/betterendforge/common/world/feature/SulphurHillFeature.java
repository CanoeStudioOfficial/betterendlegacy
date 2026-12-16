package mod.beethoven92.betterendforge.common.world.feature;

import java.util.Random;

import mod.beethoven92.betterendforge.common.block.BrimstoneBlock;
import mod.beethoven92.betterendforge.common.init.ModBlocks;
import mod.beethoven92.betterendforge.common.util.BlockHelper;
import mod.beethoven92.betterendforge.common.util.FeatureHelper;
import mod.beethoven92.betterendforge.common.util.ModMathHelper;
import mod.beethoven92.betterendforge.common.world.generator.OpenSimplexNoise;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.gen.feature.WorldGenerator;

public class SulphurHillFeature extends WorldGenerator
{
	@Override
	public boolean generate(World world, Random random, BlockPos pos)
	{
		pos = FeatureHelper.getPosOnSurfaceWG(world, pos);
		if (pos.getY() < 57 || pos.getY() > 70)
		{
			return false;
		}
		int count = ModMathHelper.randRange(5, 13, random);
		OpenSimplexNoise noise = new OpenSimplexNoise(random.nextLong());
		boolean placed = false;
		for (int i = 0; i < count; i++)
		{
			int dist = count - i;
			int px = pos.getX() + ModMathHelper.floor(random.nextGaussian() * dist * 0.6D + 0.5D);
			int pz = pos.getZ() + ModMathHelper.floor(random.nextGaussian() * dist * 0.6D + 0.5D);
			int py = FeatureHelper.getYOnSurface(world, px, pz);
			if (py > 56 && py - pos.getY() <= count)
			{
				makeCircle(world, new BlockPos(px, py, pz), noise, random);
				placed = true;
			}
		}
		return placed;
	}

	private void makeCircle(World world, BlockPos pos, OpenSimplexNoise noise, Random random)
	{
		int radius = ModMathHelper.randRange(5, 9, random);
		int min = -radius - 3;
		int max = radius + 4;
		BlockPos.MutableBlockPos mut = new BlockPos.MutableBlockPos();
		IBlockState rock = ModBlocks.SULPHURIC_ROCK.stone.getDefaultState();
		IBlockState brimstone = ModBlocks.BRIMSTONE.getDefaultState().withProperty(BrimstoneBlock.ACTIVATED, true);
		for (int x = min; x < max; x++)
		{
			int x2 = x * x;
			int px = pos.getX() + x;
			for (int z = min; z < max; z++)
			{
				int z2 = z * z;
				int pz = pos.getZ() + z;
				double r1 = radius * (noise.eval(px * 0.1D, pz * 0.1D) * 0.2D + 0.8D);
				double r2 = r1 - 1.5D;
				double r3 = r1 - 3.0D;
				int d = x2 + z2;
				mut.setPos(px, pos.getY(), pz);
				IBlockState state = world.getBlockState(mut);
				if (isReplaceable(world, mut, state) || state.getBlock() == ModBlocks.HYDROTHERMAL_VENT)
				{
					if (d < r2 * r2)
					{
						BlockHelper.setWithoutUpdate(world, mut, Blocks.WATER.getDefaultState());
						mut.setPos(px, mut.getY() - 1, pz);
						if (d < r3 * r3)
						{
							BlockHelper.setWithoutUpdate(world, mut, Blocks.WATER.getDefaultState());
							mut.setPos(px, mut.getY() - 1, pz);
						}
						BlockHelper.setWithoutUpdate(world, mut, brimstone);
						mut.setPos(px, mut.getY() - 1, pz);
						state = world.getBlockState(mut);
						int maxIt = ModMathHelper.floor(10 - Math.sqrt(d)) + random.nextInt(1);
						for (int i = 0; i < maxIt && isReplaceable(world, mut, state); i++)
						{
							BlockHelper.setWithoutUpdate(world, mut, rock);
							mut.setPos(px, mut.getY() - 1, pz);
							state = world.getBlockState(mut);
						}
					}
					else if (d < r1 * r1)
					{
						BlockHelper.setWithoutUpdate(world, mut, brimstone);
						mut.setPos(px, mut.getY() - 1, pz);
						state = world.getBlockState(mut);
						int maxIt = ModMathHelper.floor(10 - Math.sqrt(d)) + random.nextInt(1);
						for (int i = 0; i < maxIt && isReplaceable(world, mut, state); i++)
						{
							BlockHelper.setWithoutUpdate(world, mut, rock);
							mut.setPos(px, mut.getY() - 1, pz);
							state = world.getBlockState(mut);
						}
					}
				}
			}
		}
	}

	private static boolean isReplaceable(World world, BlockPos pos, IBlockState state)
	{
		return state.getBlock().isReplaceable(world, pos) || state.getMaterial().isReplaceable();
	}
}
