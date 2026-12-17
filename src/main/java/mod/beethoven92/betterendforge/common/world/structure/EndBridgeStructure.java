package mod.beethoven92.betterendforge.common.world.structure;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

import git.jbredwards.nether_api.api.world.INetherAPIChunkGenerator;
import mod.beethoven92.betterendforge.BetterEnd;
import mod.beethoven92.betterendforge.common.init.ModBiomes;
import mod.beethoven92.betterendforge.common.world.moderngen.decorator.Decoration;
import mod.beethoven92.betterendforge.common.world.structure.piece.EndBridgePiece;
import mod.beethoven92.betterendforge.common.world.structure.piece.SurfaceSampler;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.chunk.ChunkPrimer;
import net.minecraft.world.gen.structure.MapGenStructure;
import net.minecraft.world.gen.structure.StructureBoundingBox;
import net.minecraft.world.gen.structure.StructureStart;

/**
 * 对应 26.3 的 EndBridgeStructure：从原点向 16 个方向扫描最近的小岛/陆地边缘，
 * 选出一对满足距离与高度约束的端点生成废弃末地石砖桥。
 */
public class EndBridgeStructure extends SepMapGenStructure
{
	private static final int SCAN_DIRECTIONS = 16;
	private static final int SCAN_MIN_RADIUS = 16;
	private static final int SCAN_MAX_RADIUS = 96;
	private static final int SCAN_RADIUS_STEP = 8;
	private static final int TERRAIN_MIN_Y = 30;
	private static final int TERRAIN_MAX_Y = 90;
	private static final int VOID_MARGIN = 5;
	private static final int MIN_SPAN = 24;
	private static final int MAX_SPAN = 96;
	private static final int MAX_HEIGHT_DELTA = 12;
	private static final double MIN_DIRECTION_SEPARATION = Math.PI / 2.0;

	public EndBridgeStructure(INetherAPIChunkGenerator endProviderIn, int spacing, int separation, int salt)
	{
		super(endProviderIn, spacing, separation, salt);
	}

	public Decoration getDecorationStage()
	{
		return Decoration.SURFACE_STRUCTURES;
	}

	@Override
	public String getStructureName()
	{
		return BetterEnd.MOD_ID + ":end_bridge_structure";
	}

	@Override
	protected boolean canSpawnStructureAtCoords(int chunkX, int chunkZ)
	{
		int k = Math.floorDiv(chunkX, spacing);
		int l = Math.floorDiv(chunkZ, spacing);
		Random random = this.world.setRandomSeed(k, l, salt);
		int gx = k * spacing + (random.nextInt(spacing - separation) + random.nextInt(spacing - separation)) / 2;
		int gz = l * spacing + (random.nextInt(spacing - separation) + random.nextInt(spacing - separation)) / 2;
		if (chunkX != gx || chunkZ != gz)
		{
			return false;
		}
		Biome biome = this.world.getBiome(new BlockPos(chunkX * 16 + 8, 64, chunkZ * 16 + 8));
		return biome == ModBiomes.FLOWER_ISLETS.getBiome() || biome == ModBiomes.WATERFALL_PONDS.getBiome();
	}

	@Override
	protected StructureStart getStructureStart(int chunkX, int chunkZ)
	{
		return new Start(this, this.world, this.rand, chunkX, chunkZ);
	}

	private static boolean isSmallIsland(Biome biome)
	{
		return biome == ModBiomes.FLOWER_ISLETS.getBiome()
				|| biome == ModBiomes.WATERFALL_PONDS.getBiome()
				|| biome == ModBiomes.ICE_STARFIELD.getBiome();
	}

	private static boolean isLand(Biome biome)
	{
		return biome == ModBiomes.CHORUS_FOREST.getBiome()
				|| biome == ModBiomes.DUST_WASTELANDS.getBiome();
	}

	private static boolean hasTerrain(int baseHeight, int minY)
	{
		return baseHeight > minY + VOID_MARGIN
				&& baseHeight >= TERRAIN_MIN_Y
				&& baseHeight <= TERRAIN_MAX_Y;
	}

	private static double angularSeparation(double a, double b)
	{
		double diff = Math.abs(a - b) % (2.0 * Math.PI);
		if (diff > Math.PI)
		{
			diff = 2.0 * Math.PI - diff;
		}
		return diff;
	}

	private static final class Anchor
	{
		final int x;
		final int y;
		final int z;
		final double angle;
		final boolean island;

		Anchor(int x, int y, int z, double angle, boolean island)
		{
			this.x = x;
			this.y = y;
			this.z = z;
			this.angle = angle;
			this.island = island;
		}

		int distSqTo(Anchor o)
		{
			int dx = x - o.x;
			int dz = z - o.z;
			return dx * dx + dz * dz;
		}
	}

	/** 基于 ChunkPrimer 的附近区块高度采样器（只读取生成阶段地形，不触碰真实区块）。 */
	private static final class TerrainSampler
	{
		private final INetherAPIChunkGenerator generator;
		private final Map<Long, int[]> cache = new HashMap<>();

		TerrainSampler(INetherAPIChunkGenerator generator)
		{
			this.generator = generator;
		}

		int getGroundY(int x, int z)
		{
			int cx = x >> 4;
			int cz = z >> 4;
			long key = ((long) cx << 32) ^ (cz & 0xFFFFFFFFL);
			int[] heights = cache.get(key);
			if (heights == null)
			{
				ChunkPrimer primer = new ChunkPrimer();
				generator.setBlocksInPrimer(cx, cz, primer);
				heights = new int[256];
				for (int lx = 0; lx < 16; lx++)
				{
					for (int lz = 0; lz < 16; lz++)
					{
						heights[lx | (lz << 4)] = SurfaceSampler.getGroundHeight(primer, lx, lz);
					}
				}
				cache.put(key, heights);
			}
			return heights[(x & 15) | ((z & 15) << 4)];
		}
	}

	public static class Start extends StructureStart
	{
		MapGenStructure structure;

		public Start()
		{
		}

		public Start(EndBridgeStructure structure, World worldIn, Random random, int chunkX, int chunkZ)
		{
			super(chunkX, chunkZ);
			this.structure = structure;
			this.create(structure, worldIn, random, chunkX, chunkZ);
		}

		private void create(EndBridgeStructure structure, World worldIn, Random random, int chunkX, int chunkZ)
		{
			final int ox = chunkX * 16 + 8;
			final int oz = chunkZ * 16 + 8;
			final TerrainSampler sampler = new TerrainSampler(structure.endProvider);
			final List<Anchor> candidates = new ArrayList<>();

			for (int d = 0; d < SCAN_DIRECTIONS; d++)
			{
				final double angle = (2.0 * Math.PI * d) / SCAN_DIRECTIONS;
				final double dx = Math.cos(angle);
				final double dz = Math.sin(angle);
				for (int r = SCAN_MIN_RADIUS; r <= SCAN_MAX_RADIUS; r += SCAN_RADIUS_STEP)
				{
					final int x = ox + (int) Math.round(dx * r);
					final int z = oz + (int) Math.round(dz * r);
					final Biome biome = worldIn.getBiome(new BlockPos(x, 64, z));
					final boolean island = isSmallIsland(biome);
					final boolean land = isLand(biome);
					if (!island && !land)
					{
						continue;
					}
					final int groundY = sampler.getGroundY(x, z);
					final int y = groundY + 1;
					if (!hasTerrain(y, 0))
					{
						continue;
					}
					candidates.add(new Anchor(x, y, z, angle, island));
					break;
				}
			}

			if (candidates.size() < 2)
			{
				this.boundingBox = new StructureBoundingBox(ox, 0, oz, ox, 255, oz);
				return;
			}

			candidates.sort((a, b) -> Integer.compare(
					(a.x - ox) * (a.x - ox) + (a.z - oz) * (a.z - oz),
					(b.x - ox) * (b.x - ox) + (b.z - oz) * (b.z - oz)
			));

			Anchor a = candidates.get(0);
			Anchor b = null;
			for (int i = 1; i < candidates.size(); i++)
			{
				final Anchor cand = candidates.get(i);
				if (!a.island && !cand.island) continue;
				if (Math.abs(a.y - cand.y) > MAX_HEIGHT_DELTA) continue;
				final double sep = angularSeparation(a.angle, cand.angle);
				if (sep < MIN_DIRECTION_SEPARATION) continue;
				final double span = Math.sqrt(a.distSqTo(cand));
				if (span < MIN_SPAN || span > MAX_SPAN) continue;
				b = cand;
				break;
			}

			if (b == null)
			{
				this.boundingBox = new StructureBoundingBox(ox, 0, oz, ox, 255, oz);
				return;
			}

			this.components.add(new EndBridgePiece(
					new BlockPos(a.x, a.y, a.z),
					new BlockPos(b.x, b.y, b.z),
					random.nextLong()
			));
			this.updateBoundingBox();
		}

		@Override
		public boolean isSizeableStructure()
		{
			return !this.components.isEmpty();
		}
	}
}
