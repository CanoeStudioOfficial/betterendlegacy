package mod.beethoven92.betterendforge.common.world.feature;

import java.util.Random;

import mod.beethoven92.betterendforge.common.init.ModTags;
import mod.beethoven92.betterendforge.common.util.ModMathHelper;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.gen.feature.WorldGenerator;

public class StalactiteClusterFeature extends WorldGenerator
{
	private static final int SEARCH_RANGE = 32;
	private final int minRadius;
	private final int maxRadius;
	private final float density;
	private final float pairChance;
	private final WorldGenerator floorFeature;
	private final WorldGenerator ceilFeature;

	public StalactiteClusterFeature(int minRadius, int maxRadius, float density, float pairChance, WorldGenerator floorFeature, WorldGenerator ceilFeature)
	{
		this.minRadius = minRadius;
		this.maxRadius = maxRadius;
		this.density = density;
		this.pairChance = pairChance;
		this.floorFeature = floorFeature;
		this.ceilFeature = ceilFeature;
	}

	@Override
	public boolean generate(World world, Random random, BlockPos origin)
	{
		int r = Math.max(1, ModMathHelper.randRange(minRadius, maxRadius, random));
		int sx = (origin.getX() >> 4) << 4;
		int sz = (origin.getZ() >> 4) << 4;
		boolean placed = false;
		BlockPos.MutableBlockPos mut = new BlockPos.MutableBlockPos();
		for (int dx = -r; dx <= r; dx++)
		{
			for (int dz = -r; dz <= r; dz++)
			{
				int distSq = dx * dx + dz * dz;
				if (distSq > r * r)
				{
					continue;
				}
				int wx = origin.getX() + dx;
				int wz = origin.getZ() + dz;
				if (wx < sx || wx > sx + 15 || wz < sz || wz > sz + 15)
				{
					continue;
				}
				double dist = Math.sqrt(distSq);
				float falloff = (float) (1.0D - (dist / r) * (dist / r));
				if (random.nextFloat() >= density * falloff)
				{
					continue;
				}
				BlockPos floorPos = findFloor(world, wx, origin.getY(), wz, mut);
				BlockPos ceilPos = findCeiling(world, wx, origin.getY(), wz, mut);
				if (floorPos == null && ceilPos == null)
				{
					continue;
				}
				if (floorPos != null)
				{
					placed |= floorFeature.generate(world, random, floorPos);
				}
				if (ceilPos != null && random.nextFloat() < pairChance)
				{
					placed |= ceilFeature.generate(world, random, ceilPos);
				}
			}
		}
		return placed;
	}

	private BlockPos findFloor(World world, int wx, int startY, int wz, BlockPos.MutableBlockPos mut)
	{
		for (int i = 0; i <= SEARCH_RANGE; i++)
		{
			int y = startY - i;
			if (y <= 0)
			{
				return null;
			}
			mut.setPos(wx, y, wz);
			IBlockState state = world.getBlockState(mut);
			if (state.getBlock() != Blocks.AIR)
			{
				return isEndStone(state) ? new BlockPos(wx, y + 1, wz) : null;
			}
		}
		return null;
	}

	private BlockPos findCeiling(World world, int wx, int startY, int wz, BlockPos.MutableBlockPos mut)
	{
		for (int i = 0; i <= SEARCH_RANGE; i++)
		{
			int y = startY + i;
			if (y >= 255)
			{
				return null;
			}
			mut.setPos(wx, y, wz);
			IBlockState state = world.getBlockState(mut);
			if (state.getBlock() != Blocks.AIR)
			{
				return isEndStone(state) ? new BlockPos(wx, y - 1, wz) : null;
			}
		}
		return null;
	}

	private static boolean isEndStone(IBlockState state)
	{
		return state.getBlock() == Blocks.END_STONE || ModTags.GEN_TERRAIN.contains(state.getBlock());
	}
}
