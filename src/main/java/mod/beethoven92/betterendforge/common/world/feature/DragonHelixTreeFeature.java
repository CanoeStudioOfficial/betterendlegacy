package mod.beethoven92.betterendforge.common.world.feature;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import mod.beethoven92.betterendforge.common.block.BlockProperties.TripleShape;
import mod.beethoven92.betterendforge.common.block.template.EndVineBlock;
import mod.beethoven92.betterendforge.common.init.ModBlocks;
import mod.beethoven92.betterendforge.common.util.BlockHelper;
import mod.beethoven92.betterendforge.common.util.ModMathHelper;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.gen.feature.WorldGenerator;

/**
 * 对应 26.3 的 DragonHelixTreeFeature：瀑布水潭岛上的螺旋圣诞树。
 */
public class DragonHelixTreeFeature extends WorldGenerator
{
	private static final float LIGHT_CHANCE = 0.6F;
	private static final double HELIX_TURN = 1.15;
	private static final double HELIX_REACH = 1.8;

	@Override
	public boolean generate(World world, Random random, BlockPos pos)
	{
		IBlockState below = world.getBlockState(pos.down());
		if (!isGround(below))
		{
			return false;
		}

		IBlockState log = ModBlocks.DRAGON_TREE.log.getDefaultState();
		IBlockState leaf = ModBlocks.LUCERNIA_LEAVES.getDefaultState();

		int height = ModMathHelper.randRange(11, 17, random);
		int maxRadius = ModMathHelper.randRange(3, 4, random);
		int foliageStart = ModMathHelper.randRange(2, 3, random);
		int topY = pos.getY() + height;
		double helixPhase = random.nextDouble() * Math.PI * 2;
		BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();

		for (int i = 0; i <= height; i++)
		{
			p.setPos(pos.getX(), pos.getY() + i, pos.getZ());
			if (world.getBlockState(p).getMaterial().isReplaceable())
			{
				BlockHelper.setWithoutUpdate(world, p, log);
			}
		}

		List<BlockPos> skirt = new ArrayList<>();
		int lowestRingY = pos.getY() + foliageStart;
		for (int y = lowestRingY; y <= topY; y++)
		{
			int fromTop = topY - y;
			int radius = Math.min(maxRadius, (fromTop + 1) / 2);
			double helixAngle = helixPhase + (y - lowestRingY) * HELIX_TURN;
			placeLeafRing(world, pos, y, radius, helixAngle, leaf, y == lowestRingY ? skirt : null);
		}
		for (int t = 1; t <= 2; t++)
		{
			p.setPos(pos.getX(), topY + t, pos.getZ());
			if (world.getBlockState(p).getMaterial().isReplaceable())
			{
				BlockHelper.setWithoutUpdate(world, p, leaf);
			}
		}

		for (BlockPos leafPos : skirt)
		{
			if (random.nextFloat() < LIGHT_CHANCE && world.getBlockState(leafPos.down()).getMaterial().isReplaceable())
			{
				hangBulbVine(world, leafPos, ModMathHelper.randRange(1, 3, random));
			}
		}

		EndTreeHelper.waterlogSubmerged(world, pos, maxRadius + (int) Math.ceil(HELIX_REACH) + 1);
		return true;
	}

	private static boolean isGround(IBlockState state)
	{
		Block block = state.getBlock();
		return block == Blocks.END_STONE
				|| block == ModBlocks.END_MOSS
				|| block == ModBlocks.SANGNUM
				|| block == ModBlocks.PALLIDIUM_FULL
				|| block == ModBlocks.PALLIDIUM_HEAVY
				|| block == ModBlocks.PALLIDIUM_THIN
				|| block == ModBlocks.PALLIDIUM_TINY;
	}

	private void placeLeafRing(World world, BlockPos center, int y, int baseRadius, double helixAngle,
			IBlockState leaf, List<BlockPos> rimOut)
	{
		BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
		int scan = baseRadius + (int) Math.ceil(HELIX_REACH);
		for (int dx = -scan; dx <= scan; dx++)
		{
			for (int dz = -scan; dz <= scan; dz++)
			{
				if (dx == 0 && dz == 0)
				{
					continue;
				}
				int d2 = dx * dx + dz * dz;
				double align = Math.max(0, Math.cos(Math.atan2(dz, dx) - helixAngle));
				double effR = baseRadius + align * HELIX_REACH;
				if (d2 > effR * effR)
				{
					continue;
				}
				p.setPos(center.getX() + dx, y, center.getZ() + dz);
				if (world.getBlockState(p).getMaterial().isReplaceable())
				{
					BlockHelper.setWithoutUpdate(world, p, leaf);
				}
				if (rimOut != null && d2 >= (effR - 1) * (effR - 1))
				{
					rimOut.add(new BlockPos(center.getX() + dx, y, center.getZ() + dz));
				}
			}
		}
	}

	private void hangBulbVine(World world, BlockPos leafPos, int length)
	{
		BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
		for (int k = 1; k <= length; k++)
		{
			p.setPos(leafPos.getX(), leafPos.getY() - k, leafPos.getZ());
			if (!world.getBlockState(p).getMaterial().isReplaceable())
			{
				break;
			}
			TripleShape shape = (k == length) ? TripleShape.BOTTOM : (k == 1 ? TripleShape.TOP : TripleShape.MIDDLE);
			IBlockState state = ModBlocks.BULB_VINE.getDefaultState().withProperty(EndVineBlock.SHAPE, shape);
			BlockHelper.setWithoutUpdate(world, p, state);
		}
	}
}
