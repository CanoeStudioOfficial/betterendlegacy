package mod.beethoven92.betterendforge.common.world.feature;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;

import com.canoestudio.retrofuturecore.waterlog.Waterlogging;

import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import mod.beethoven92.betterendforge.common.block.template.FurBlock;
import mod.beethoven92.betterendforge.common.util.BlockHelper;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.BlockPos.MutableBlockPos;
import net.minecraft.world.World;

/**
 * 对应 26.3 的 EndTreeHelper：树生成后的收尾修正。
 * <ul>
 *     <li>{@link #pruneUnsupportedFur}：移除树冠里失去附着物的外叶/毛；</li>
 *     <li>{@link #waterlogSubmerged}：把被湖水淹没的树叶/毛通过 RetroFutureCore 重新含水，
 *     避免树冠把水面盖成干燥的“空气泡”。</li>
 * </ul>
 */
public final class EndTreeHelper
{
	private static final int SCAN_DOWN = 16;
	private static final int SCAN_UP = 8;
	private static final int GATE_DOWN = 3;
	private static final int GATE_UP = 2;
	private static final EnumFacing[] DIRECTIONS = EnumFacing.values();

	private EndTreeHelper()
	{
	}

	public static void pruneUnsupportedFur(World world, List<BlockPos> placed)
	{
		if (world.isRemote || placed.isEmpty())
		{
			return;
		}
		MutableBlockPos probe = new MutableBlockPos();
		boolean removedAny = true;
		while (removedAny)
		{
			removedAny = false;
			for (BlockPos pos : placed)
			{
				removedAny |= dropIfUnsupported(world, pos);
				for (EnumFacing dir : DIRECTIONS)
				{
					probe.setPos(pos.getX() + dir.getXOffset(), pos.getY() + dir.getYOffset(), pos.getZ() + dir.getZOffset());
					removedAny |= dropIfUnsupported(world, probe);
				}
			}
		}
	}

	private static boolean dropIfUnsupported(World world, BlockPos pos)
	{
		if (!world.isBlockLoaded(pos))
		{
			return false;
		}
		IBlockState state = world.getBlockState(pos);
		if (!(state.getBlock() instanceof FurBlock))
		{
			return false;
		}
		FurBlock fur = (FurBlock) state.getBlock();
		if (fur.canStay(world, pos, state))
		{
			return false;
		}
		BlockHelper.setWithoutUpdate(world, pos, Blocks.AIR.getDefaultState());
		return true;
	}

	public static void waterlogSubmerged(World world, BlockPos origin, int radiusXZ)
	{
		if (world.isRemote || !Waterlogging.isAvailable())
		{
			return;
		}
		// 与 26.3 WriteZone 一致：最多扫描树木所在区块及其相邻一圈（3x3 区块），
		// 避免世界生成期间跨区块读取触发未加载区块生成。
		final int cx0 = (origin.getX() >> 4) - 1;
		final int cz0 = (origin.getZ() >> 4) - 1;
		final int minX = Math.max(origin.getX() - radiusXZ, cx0 << 4);
		final int maxX = Math.min(origin.getX() + radiusXZ, ((cx0 + 3) << 4) - 1);
		final int minZ = Math.max(origin.getZ() - radiusXZ, cz0 << 4);
		final int maxZ = Math.min(origin.getZ() + radiusXZ, ((cz0 + 3) << 4) - 1);
		final MutableBlockPos p = new MutableBlockPos();

		if (!hasWater(world, p, minX, maxX, minZ, maxZ, origin.getY() - GATE_DOWN, origin.getY() + GATE_UP))
		{
			return;
		}

		final int minY = origin.getY() - SCAN_DOWN;
		final int maxY = origin.getY() + SCAN_UP;
		final Deque<BlockPos> queue = new ArrayDeque<>();
		final LongSet visited = new LongOpenHashSet();
		int waterSurfaceY = Integer.MIN_VALUE;

		for (int y = minY; y <= maxY; y++)
		{
			for (int x = minX; x <= maxX; x++)
			{
				for (int z = minZ; z <= maxZ; z++)
				{
					p.setPos(x, y, z);
					if (world.isBlockLoaded(p) && isLakeWater(world.getBlockState(p)))
					{
						long key = p.toLong();
						if (visited.add(key))
						{
							queue.add(p.toImmutable());
						}
						if (y > waterSurfaceY)
						{
							waterSurfaceY = y;
						}
					}
				}
			}
		}

		if (queue.isEmpty())
		{
			return;
		}

		while (!queue.isEmpty())
		{
			BlockPos cur = queue.poll();
			for (EnumFacing dir : DIRECTIONS)
			{
				int nx = cur.getX() + dir.getXOffset();
				int ny = cur.getY() + dir.getYOffset();
				int nz = cur.getZ() + dir.getZOffset();
				if (nx < minX || nx > maxX || ny < minY || ny > maxY || nz < minZ || nz > maxZ || ny > waterSurfaceY)
				{
					continue;
				}
				BlockPos n = new BlockPos(nx, ny, nz);
				if (!world.isBlockLoaded(n))
				{
					continue;
				}
				long key = n.toLong();
				if (visited.contains(key))
				{
					continue;
				}
				IBlockState state = world.getBlockState(n);
				boolean genuineWater = isLakeWater(state);
				// 直接询问 RetroFutureCore 该方块能否含水、当前是否已含水
				boolean floodable = !genuineWater && Waterlogging.canHoldWater(state, world, n)
						&& !Waterlogging.hasWater(world, n);
				if (!genuineWater && !floodable)
				{
					continue;
				}
				visited.add(key);
				if (floodable)
				{
					Waterlogging.setWater(world, n, true, 2);
				}
				queue.add(n);
			}
		}
	}

	private static boolean hasWater(World world, MutableBlockPos p, int minX, int maxX, int minZ, int maxZ, int minY, int maxY)
	{
		for (int y = minY; y <= maxY; y++)
		{
			for (int x = minX; x <= maxX; x++)
			{
				for (int z = minZ; z <= maxZ; z++)
				{
					p.setPos(x, y, z);
					if (world.isBlockLoaded(p) && isLakeWater(world.getBlockState(p)))
					{
						return true;
					}
				}
			}
		}
		return false;
	}

	private static boolean isLakeWater(IBlockState state)
	{
		return state.getBlock() == Blocks.WATER || state.getBlock() == Blocks.FLOWING_WATER;
	}
}
