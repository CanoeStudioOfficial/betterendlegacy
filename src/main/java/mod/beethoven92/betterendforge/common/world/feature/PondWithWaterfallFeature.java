package mod.beethoven92.betterendforge.common.world.feature;

import java.util.Random;

import mod.beethoven92.betterendforge.common.init.ModBlocks;
import mod.beethoven92.betterendforge.common.util.BlockHelper;
import mod.beethoven92.betterendforge.common.util.ModMathHelper;
import mod.beethoven92.betterendforge.common.world.generator.OpenSimplexNoise;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.BlockPos.MutableBlockPos;
import net.minecraft.world.World;
import net.minecraft.world.gen.feature.WorldGenerator;

/**
 * 对应 26.3 的 PondWithWaterfallFeature：在小岛平坦顶部挖出浅水潭，并让水从缺口溢流成瀑布。
 */
public class PondWithWaterfallFeature extends WorldGenerator
{
	private static final IBlockState END_STONE = Blocks.END_STONE.getDefaultState();
	private static final IBlockState END_MOSS = ModBlocks.END_MOSS.getDefaultState();
	private static final IBlockState WATER = Blocks.WATER.getDefaultState();
	private static final IBlockState AIR = Blocks.AIR.getDefaultState();
	private static final OpenSimplexNoise NOISE = new OpenSimplexNoise(6114);

	private static final int MIN_POND = 3;
	private static final int MAX_POND = 10;
	private static final int DRY_RIM = 3;
	private static final int MAX_PLATEAU_PROBE = 16;
	private static final int PLATEAU_FLAT_TOL = 2;
	private static final double JITTER = 1.5;
	private static final int MAX_FLATNESS_VARIANCE = 3;
	private static final int MIN_TERRAIN_ABOVE_FLOOR = 5;
	private static final int MIN_DEPTH = 4;
	private static final int MAX_DEPTH = 7;
	private static final int FALLBACK_DEPTH = 2;
	private static final int MIN_SUPPORT_BELOW_BOWL = 2;
	private static final int MAX_THICKNESS_PROBE = 24;

	@Override
	public boolean generate(World world, Random random, BlockPos origin)
	{
		int centerX = origin.getX() + 8;
		int centerZ = origin.getZ() + 8;

		int topY = world.getHeight(centerX, centerZ) - 1;
		if (topY <= MIN_TERRAIN_ABOVE_FLOOR)
		{
			return false;
		}

		int hMin = topY;
		int hMax = topY;
		int[][] offsets = {{4, 0}, {-4, 0}, {0, 4}, {0, -4}};
		for (int[] off : offsets)
		{
			int h = world.getHeight(centerX + off[0], centerZ + off[1]) - 1;
			hMin = Math.min(hMin, h);
			hMax = Math.max(hMax, h);
		}
		if (hMax - hMin > MAX_FLATNESS_VARIANCE)
		{
			return false;
		}

		int plateauR = probeFlatPlateau(world, centerX, centerZ, topY);
		int radius = Math.min(MAX_POND, plateauR - DRY_RIM);
		if (radius < MIN_POND)
		{
			return false;
		}

		int drawnDepth = ModMathHelper.randRange(MIN_DEPTH, MAX_DEPTH, random);
		int waterLevel = topY - 1;

		int solidThickness = probeSolidThickness(world, centerX, topY, centerZ);
		int maxDepthAllowed = solidThickness - (MIN_SUPPORT_BELOW_BOWL + 1);
		int depth;
		if (maxDepthAllowed >= drawnDepth)
		{
			depth = drawnDepth;
		}
		else if (maxDepthAllowed >= MIN_DEPTH)
		{
			depth = maxDepthAllowed;
		}
		else
		{
			depth = FALLBACK_DEPTH;
		}

		MutableBlockPos pos = new MutableBlockPos();

		for (int dx = -radius; dx <= radius; dx++)
		{
			int x = centerX + dx;
			for (int dz = -radius; dz <= radius; dz++)
			{
				int z = centerZ + dz;
				double dist = Math.sqrt(dx * dx + dz * dz);
				double jitteredR = radius + NOISE.eval(x * 0.2, z * 0.2) * JITTER;
				if (dist > jitteredR)
				{
					continue;
				}

				int colTop = world.getHeight(x, z) - 1;
				if (Math.abs(colTop - topY) > PLATEAU_FLAT_TOL)
				{
					continue;
				}

				int localDepth = (int) Math.round(depth * (jitteredR - dist) / jitteredR);
				if (localDepth < 1)
				{
					continue;
				}

				int floorY = topY - localDepth;

				pos.setPos(x, floorY, z);
				BlockHelper.setWithoutUpdate(world, pos, localDepth == 1 ? END_MOSS : END_STONE);
				pos.setPos(x, floorY - 1, z);
				BlockHelper.setWithoutUpdate(world, pos, END_STONE);

				for (int y = floorY + 1; y <= waterLevel; y++)
				{
					BlockPos wpos = new BlockPos(x, y, z);
					BlockHelper.setWithoutUpdate(world, wpos, WATER);
					world.scheduleUpdate(wpos, Blocks.WATER, 0);
				}
				for (int y = waterLevel + 1; y <= topY; y++)
				{
					pos.setPos(x, y, z);
					BlockHelper.setWithoutUpdate(world, pos, AIR);
				}
			}
		}

		EnumFacing[] dirs = shuffledHorizontals(random);
		int waterfalls = 1 + random.nextInt(2);
		int made = 0;
		for (int i = 0; i < dirs.length && made < waterfalls; i++)
		{
			if (spillWaterfall(world, dirs[i], centerX, centerZ, radius, waterLevel, topY))
			{
				made++;
			}
		}

		return true;
	}

	private int probeFlatPlateau(World world, int cx, int cz, int topY)
	{
		int[][] dirs = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}, {1, 1}, {1, -1}, {-1, 1}, {-1, -1}};
		for (int r = 1; r <= MAX_PLATEAU_PROBE; r++)
		{
			for (int[] d : dirs)
			{
				int x = cx + d[0] * r;
				int z = cz + d[1] * r;
				int h = world.getHeight(x, z) - 1;
				if (Math.abs(h - topY) > PLATEAU_FLAT_TOL)
				{
					return r - 1;
				}
			}
		}
		return MAX_PLATEAU_PROBE;
	}

	private int probeSolidThickness(World world, int x, int topY, int z)
	{
		MutableBlockPos p = new MutableBlockPos();
		int count = 0;
		for (int k = 0; k < MAX_THICKNESS_PROBE; k++)
		{
			int y = topY - k;
			if (y <= 0)
			{
				break;
			}
			p.setPos(x, y, z);
			IBlockState state = world.getBlockState(p);
			if (state.getMaterial() == Material.AIR || state.getMaterial().isLiquid())
			{
				break;
			}
			count++;
		}
		return count;
	}

	private boolean spillWaterfall(World world, EnumFacing dir, int centerX, int centerZ, int radius,
			int waterLevel, int topY)
	{
		MutableBlockPos pos = new MutableBlockPos();
		int notchBottom = waterLevel - 1;
		int notchTop = topY + 1;
		int rStart = Math.max(1, radius - 2);
		int rEnd = radius + DRY_RIM + 3;
		boolean carvedAny = false;
		for (int r = rStart; r <= rEnd; r++)
		{
			int x = centerX + dir.getXOffset() * r;
			int z = centerZ + dir.getZOffset() * r;
			for (int y = notchBottom; y <= notchTop; y++)
			{
				pos.setPos(x, y, z);
				IBlockState state = world.getBlockState(pos);
				if (state.getMaterial() == Material.AIR || state.getMaterial().isLiquid())
				{
					continue;
				}
				BlockHelper.setWithoutUpdate(world, pos, AIR);
				carvedAny = true;
			}
		}
		return carvedAny;
	}

	private static EnumFacing[] shuffledHorizontals(Random random)
	{
		EnumFacing[] dirs = {EnumFacing.NORTH, EnumFacing.SOUTH, EnumFacing.EAST, EnumFacing.WEST};
		for (int i = dirs.length - 1; i > 0; i--)
		{
			int j = random.nextInt(i + 1);
			EnumFacing tmp = dirs[i];
			dirs[i] = dirs[j];
			dirs[j] = tmp;
		}
		return dirs;
	}
}
