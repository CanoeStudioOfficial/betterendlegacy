package mod.beethoven92.betterendforge.common.world.structure.piece;

import java.util.HashMap;
import java.util.Map;

import git.jbredwards.nether_api.api.world.INetherAPIChunkGenerator;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;
import net.minecraft.world.chunk.ChunkPrimer;
import net.minecraft.world.gen.ChunkProviderServer;
import net.minecraft.world.gen.IChunkGenerator;

/**
 * 采样未修改的世界生成地形高度，避免结构自身写入方块后影响后续高度计算。
 */
public final class SurfaceSampler
{
	private final INetherAPIChunkGenerator provider;
	private final World world;
	private final Map<Long, int[]> cache = new HashMap<>();

	public SurfaceSampler(World world)
	{
		this(resolveProvider(world), world);
	}

	public SurfaceSampler(INetherAPIChunkGenerator provider)
	{
		this(provider, null);
	}

	private SurfaceSampler(INetherAPIChunkGenerator provider, World world)
	{
		this.provider = provider;
		this.world = world;
	}

	private static INetherAPIChunkGenerator resolveProvider(World world)
	{
		if (world == null || world.getChunkProvider() == null)
		{
			return null;
		}
		if (!(world.getChunkProvider() instanceof ChunkProviderServer))
		{
			return null;
		}
		IChunkGenerator generator = ((ChunkProviderServer) world.getChunkProvider()).chunkGenerator;
		return generator instanceof INetherAPIChunkGenerator ? (INetherAPIChunkGenerator) generator : null;
	}

	public int getHeight(int x, int z)
	{
		if (provider == null)
		{
			if (world != null)
			{
				return world.getHeight(x, z);
			}
			return 64;
		}
		int cx = x >> 4;
		int cz = z >> 4;
		long key = ((long) cx << 32) ^ (cz & 0xFFFFFFFFL);
		int[] heights = cache.get(key);
		if (heights == null)
		{
			ChunkPrimer primer = new ChunkPrimer();
			provider.setBlocksInPrimer(cx, cz, primer);
			heights = new int[256];
			for (int lx = 0; lx < 16; lx++)
			{
				for (int lz = 0; lz < 16; lz++)
				{
					heights[lx | (lz << 4)] = getGroundHeight(primer, lx, lz);
				}
			}
			cache.put(key, heights);
		}
		return heights[(x & 15) | ((z & 15) << 4)];
	}

	/**
	 * 从世界顶部向下扫描指定列的最高非空气方块。
	 * 不使用 ChunkPrimer.findGroundBlockIdx：它对 (15, 15) 会越界，且实际采样的是偏移列。
	 */
	public static int getGroundHeight(ChunkPrimer primer, int x, int z)
	{
		IBlockState air = Blocks.AIR.getDefaultState();
		for (int y = 255; y >= 0; y--)
		{
			if (primer.getBlockState(x, y, z) != air)
			{
				return y;
			}
		}
		return 0;
	}
}
