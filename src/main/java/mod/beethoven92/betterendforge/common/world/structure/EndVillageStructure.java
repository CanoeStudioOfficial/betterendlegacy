package mod.beethoven92.betterendforge.common.world.structure;

import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import git.jbredwards.nether_api.api.world.INetherAPIChunkGenerator;
import mod.beethoven92.betterendforge.BetterEnd;
import mod.beethoven92.betterendforge.common.init.ModBiomes;
import mod.beethoven92.betterendforge.common.util.ModMathHelper;
import mod.beethoven92.betterendforge.common.world.moderngen.decorator.Decoration;
import mod.beethoven92.betterendforge.common.world.structure.piece.EndVillagePiece;
import mod.beethoven92.betterendforge.common.world.structure.piece.SurfaceSampler;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.Rotation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.gen.structure.StructureBoundingBox;
import net.minecraft.world.gen.structure.StructureStart;

public class EndVillageStructure extends SepMapGenStructure
{
	private static final Rotation[] ROTATIONS = {Rotation.NONE, Rotation.CLOCKWISE_90, Rotation.CLOCKWISE_180, Rotation.COUNTERCLOCKWISE_90};
	private static final Map<String, TemplateMeta> TEMPLATES = new HashMap<>();
	private static final Map<String, List<PoolEntry>> POOLS = new HashMap<>();
	private static boolean loaded = false;

	public EndVillageStructure(INetherAPIChunkGenerator endProviderIn, int spacing, int separation, int salt)
	{
		super(endProviderIn, spacing, separation, salt);
		loadMetadata();
	}

	public Decoration getDecorationStage()
	{
		return Decoration.SURFACE_STRUCTURES;
	}

	@Override
	public String getStructureName()
	{
		return BetterEnd.MOD_ID + ":end_village_structure";
	}

	@Override
	protected boolean canSpawnStructureAtCoords(int chunkX, int chunkZ)
	{
		return isGridChunk(chunkX, chunkZ)
				&& (isBiomeAt(chunkX, chunkZ, ModBiomes.DUST_WASTELANDS.getBiome()) || isBiomeAt(chunkX, chunkZ, ModBiomes.GLOWING_GRASSLANDS.getBiome()));
	}

	@Override
	protected StructureStart getStructureStart(int chunkX, int chunkZ)
	{
		return new Start(this, this.world, this.rand, chunkX, chunkZ);
	}

	public static class TemplateMeta
	{
		public int[] size;
		public List<Connector> connectors = new ArrayList<>();
	}

	public static class Connector
	{
		public int[] pos;
		public String front;
		public String top;
		public String name;
		public String target;
		public String pool;
	}

	public static class PoolEntry
	{
		public String template;
		public int weight;

		public PoolEntry(String template, int weight)
		{
			this.template = template;
			this.weight = weight;
		}
	}

	public static TemplateMeta getTemplateMeta(String key)
	{
		loadMetadata();
		return TEMPLATES.get(key);
	}

	private static synchronized void loadMetadata()
	{
		if (loaded)
		{
			return;
		}
		loaded = true;
		try
		{
			Reader reader = new InputStreamReader(EndVillageStructure.class.getResourceAsStream(
					"/data/betterendforge/structures/end_village/templates.json"), StandardCharsets.UTF_8);
			try
			{
				JsonObject root = new JsonParser().parse(reader).getAsJsonObject();
				JsonObject templates = root.getAsJsonObject("templates");
				for (Map.Entry<String, JsonElement> e : templates.entrySet())
				{
					TemplateMeta meta = new TemplateMeta();
					JsonObject obj = e.getValue().getAsJsonObject();
					JsonArray sz = obj.getAsJsonArray("size");
					meta.size = new int[]{sz.get(0).getAsInt(), sz.get(1).getAsInt(), sz.get(2).getAsInt()};
					if (obj.has("connectors"))
					{
						for (JsonElement ce : obj.getAsJsonArray("connectors"))
						{
							JsonObject co = ce.getAsJsonObject();
							Connector c = new Connector();
							JsonArray cp = co.getAsJsonArray("pos");
							c.pos = new int[]{cp.get(0).getAsInt(), cp.get(1).getAsInt(), cp.get(2).getAsInt()};
							c.front = co.get("front").getAsString();
							c.top = co.get("top").getAsString();
							c.name = co.get("name").getAsString();
							c.target = co.get("target").getAsString();
							c.pool = co.get("pool").getAsString();
							meta.connectors.add(c);
						}
					}
					TEMPLATES.put(e.getKey(), meta);
				}
				JsonObject pools = root.getAsJsonObject("pools");
				for (Map.Entry<String, JsonElement> e : pools.entrySet())
				{
					List<PoolEntry> list = new ArrayList<>();
					for (JsonElement pe : e.getValue().getAsJsonArray())
					{
						JsonArray arr = pe.getAsJsonArray();
						list.add(new PoolEntry(arr.get(0).getAsString(), arr.get(1).getAsInt()));
					}
					POOLS.put(e.getKey(), list);
				}
			}
			finally
			{
				reader.close();
			}
		}
		catch (Exception e)
		{
			BetterEnd.LOGGER.error("Failed to load end village metadata", e);
		}
	}

	private static EnumFacing dirFrom(String s)
	{
		switch (s)
		{
			case "north": return EnumFacing.NORTH;
			case "east": return EnumFacing.EAST;
			case "south": return EnumFacing.SOUTH;
			case "west": return EnumFacing.WEST;
			case "up": return EnumFacing.UP;
			case "down": return EnumFacing.DOWN;
			default: return EnumFacing.NORTH;
		}
	}

	private static EnumFacing rotateDir(EnumFacing dir, Rotation rot)
	{
		switch (rot)
		{
			case CLOCKWISE_90:
				switch (dir)
				{
					case NORTH: return EnumFacing.EAST;
					case EAST: return EnumFacing.SOUTH;
					case SOUTH: return EnumFacing.WEST;
					case WEST: return EnumFacing.NORTH;
					default: return dir;
				}
			case CLOCKWISE_180:
				return dir.getOpposite();
			case COUNTERCLOCKWISE_90:
				switch (dir)
				{
					case NORTH: return EnumFacing.WEST;
					case WEST: return EnumFacing.SOUTH;
					case SOUTH: return EnumFacing.EAST;
					case EAST: return EnumFacing.NORTH;
					default: return dir;
				}
			default:
				return dir;
		}
	}

	public static int[] rotPos(int x, int y, int z, Rotation rot)
	{
		switch (rot)
		{
			case CLOCKWISE_90: return new int[]{-z, y, x};
			case CLOCKWISE_180: return new int[]{-x, y, -z};
			case COUNTERCLOCKWISE_90: return new int[]{z, y, -x};
			default: return new int[]{x, y, z};
		}
	}

	public static StructureBoundingBox computeBounds(BlockPos origin, int[] size, Rotation rot)
	{
		int sx = Math.max(0, size[0] - 1);
		int sy = Math.max(0, size[1] - 1);
		int sz = Math.max(0, size[2] - 1);
		int minX = Integer.MAX_VALUE, minY = Integer.MAX_VALUE, minZ = Integer.MAX_VALUE;
		int maxX = Integer.MIN_VALUE, maxY = Integer.MIN_VALUE, maxZ = Integer.MIN_VALUE;
		int[] xs = {0, sx};
		int[] ys = {0, sy};
		int[] zs = {0, sz};
		for (int x : xs)
		{
			for (int y : ys)
			{
				for (int z : zs)
				{
					int[] rp = rotPos(x, y, z, rot);
					int wx = origin.getX() + rp[0];
					int wy = origin.getY() + rp[1];
					int wz = origin.getZ() + rp[2];
					minX = Math.min(minX, wx);
					minY = Math.min(minY, wy);
					minZ = Math.min(minZ, wz);
					maxX = Math.max(maxX, wx);
					maxY = Math.max(maxY, wy);
					maxZ = Math.max(maxZ, wz);
				}
			}
		}
		return new StructureBoundingBox(minX, minY, minZ, maxX, maxY, maxZ);
	}

	private static PoolEntry weightedPick(List<PoolEntry> entries, Random rand)
	{
		int total = 0;
		for (PoolEntry e : entries)
		{
			total += Math.max(1, e.weight);
		}
		int r = rand.nextInt(Math.max(1, total));
		for (PoolEntry e : entries)
		{
			r -= Math.max(1, e.weight);
			if (r < 0)
			{
				return e;
			}
		}
		return entries.get(entries.size() - 1);
	}

	private static int poolLimit(String pool)
	{
		if ("betterend:village/streets".equals(pool)) return 4;
		if ("betterend:village/houses".equals(pool)) return 4;
		if ("betterend:village/street_decorations".equals(pool)) return 8;
		if ("betterend:village/terminators".equals(pool)) return 4;
		if ("betterend:village/center_piece".equals(pool)) return 1;
		return 4;
	}

	private static class Placement
	{
		String template;
		TemplateMeta meta;
		BlockPos origin;
		Rotation rotation;
		StructureBoundingBox bounds;

		Placement(String template, TemplateMeta meta, BlockPos origin, Rotation rotation, StructureBoundingBox bounds)
		{
			this.template = template;
			this.meta = meta;
			this.origin = origin;
			this.rotation = rotation;
			this.bounds = bounds;
		}
	}

	private static class Pending
	{
		BlockPos pos;
		EnumFacing dir;
		EnumFacing top;
		String target;
		String pool;
		int depth;

		Pending(BlockPos pos, EnumFacing dir, EnumFacing top, String target, String pool, int depth)
		{
			this.pos = pos;
			this.dir = dir;
			this.top = top;
			this.target = target;
			this.pool = pool;
			this.depth = depth;
		}
	}

	private static boolean overlapsTooMuch(StructureBoundingBox a, StructureBoundingBox b)
	{
		int ox = Math.min(a.maxX, b.maxX) - Math.max(a.minX, b.minX) + 1;
		int oz = Math.min(a.maxZ, b.maxZ) - Math.max(a.minZ, b.minZ) + 1;
		int oy = Math.min(a.maxY, b.maxY) - Math.max(a.minY, b.minY) + 1;
		return ox > 2 && oz > 2 && oy > 1;
	}

	public static class Start extends StructureStart
	{
		SepMapGenStructure structure;

		public Start()
		{
		}

		public Start(EndVillageStructure structure, World worldIn, Random random, int chunkX, int chunkZ)
		{
			super(chunkX, chunkZ);
			this.structure = structure;
			create(structure, worldIn, random, chunkX, chunkZ);
			this.updateBoundingBox();
		}

		private void create(EndVillageStructure structure, World worldIn, Random rand, int chunkX, int chunkZ)
		{
			loadMetadata();
			List<PoolEntry> centerPool = POOLS.get("betterend:village/center_piece");
			if (centerPool == null || centerPool.isEmpty())
			{
				return;
			}
			int x = (chunkX << 4) + ModMathHelper.randRange(4, 12, rand);
			int z = (chunkZ << 4) + ModMathHelper.randRange(4, 12, rand);
			SurfaceSampler sampler = structure.endProvider != null ? new SurfaceSampler(structure.endProvider) : new SurfaceSampler(worldIn);
			int y = sampler.getHeight(x, z) + 1;
			if (y < 10)
			{
				return;
			}

			PoolEntry centerEntry = weightedPick(centerPool, rand);
			TemplateMeta centerMeta = TEMPLATES.get(centerEntry.template);
			if (centerMeta == null)
			{
				return;
			}
			BlockPos centerOrigin = new BlockPos(x - centerMeta.size[0] / 2, y, z - centerMeta.size[2] / 2);
			Rotation centerRot = ROTATIONS[rand.nextInt(ROTATIONS.length)];
			StructureBoundingBox centerBounds = computeBounds(centerOrigin, centerMeta.size, centerRot);
			List<Placement> placements = new ArrayList<>();
			placements.add(new Placement(centerEntry.template, centerMeta, centerOrigin, centerRot, centerBounds));

			Deque<Pending> queue = new ArrayDeque<>();
			addConnectors(queue, centerMeta, centerOrigin, centerRot, null, 0);

			Map<String, Integer> used = new HashMap<>();
			int maxPieces = 22;
			while (!queue.isEmpty() && placements.size() < maxPieces)
			{
				Pending p = queue.poll();
				if (p.pool == null || p.pool.isEmpty() || "minecraft:empty".equals(p.pool))
				{
					continue;
				}
				if (p.depth >= 5)
				{
					continue;
				}
				int usedCount = used.getOrDefault(p.pool, 0);
				if (usedCount >= poolLimit(p.pool))
				{
					continue;
				}
				List<PoolEntry> entries = POOLS.get(p.pool);
				if (entries == null || entries.isEmpty())
				{
					continue;
				}
				boolean placed = false;
				for (int attempt = 0; attempt < 14 && !placed; attempt++)
				{
					PoolEntry entry = weightedPick(entries, rand);
					TemplateMeta meta = TEMPLATES.get(entry.template);
					if (meta == null)
					{
						continue;
					}
					for (Connector c : meta.connectors)
					{
						if (!c.name.equals(p.target))
						{
							continue;
						}
						EnumFacing cFront = dirFrom(c.front);
						EnumFacing cTop = dirFrom(c.top);
						Rotation bestRot = null;
						for (Rotation r : ROTATIONS)
						{
							if (rotateDir(cFront, r) == p.dir.getOpposite())
							{
								if (bestRot == null)
								{
									bestRot = r;
								}
								if (rotateDir(cTop, r) == p.top)
								{
									bestRot = r;
									break;
								}
							}
						}
						if (bestRot == null)
						{
							continue;
						}
						int[] rel = rotPos(c.pos[0], c.pos[1], c.pos[2], bestRot);
						BlockPos childOrigin = p.pos.add(-rel[0], -rel[1], -rel[2]);
						StructureBoundingBox bounds = computeBounds(childOrigin, meta.size, bestRot);
						boolean overlap = false;
						for (Placement existing : placements)
						{
							if (overlapsTooMuch(bounds, existing.bounds))
							{
								overlap = true;
								break;
							}
						}
						if (overlap)
						{
							continue;
						}
						placements.add(new Placement(entry.template, meta, childOrigin, bestRot, bounds));
						used.merge(p.pool, 1, Integer::sum);
						addConnectors(queue, meta, childOrigin, bestRot, c, p.depth + 1);
						placed = true;
						break;
					}
				}
			}

			for (Placement pl : placements)
			{
				ResourceLocation res = new ResourceLocation(BetterEnd.MOD_ID, "end_village/" + pl.template);
				this.components.add(new EndVillagePiece(res, pl.origin, pl.rotation, pl.bounds));
			}
		}

		private static void addConnectors(Deque<Pending> queue, TemplateMeta meta, BlockPos origin, Rotation rot, Connector skip, int depth)
		{
			for (Connector c : meta.connectors)
			{
				if (skip != null && c == skip)
				{
					continue;
				}
				if (c.pool == null || c.pool.isEmpty() || "minecraft:empty".equals(c.pool))
				{
					continue;
				}
				int[] wp = rotPos(c.pos[0], c.pos[1], c.pos[2], rot);
				BlockPos worldPos = origin.add(wp[0], wp[1], wp[2]);
				EnumFacing dir = rotateDir(dirFrom(c.front), rot);
				EnumFacing top = rotateDir(dirFrom(c.top), rot);
				queue.add(new Pending(worldPos, dir, top, c.target, c.pool, depth));
			}
		}

		@Override
		public boolean isSizeableStructure()
		{
			return !this.components.isEmpty();
		}
	}
}
