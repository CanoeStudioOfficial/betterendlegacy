package mod.beethoven92.betterendforge.common.world.structure.piece;

import java.util.Map;
import java.util.Random;
import java.util.concurrent.ConcurrentHashMap;

import mod.beethoven92.betterendforge.common.block.template.PlantBlock;
import mod.beethoven92.betterendforge.common.init.ModBiomes;
import mod.beethoven92.betterendforge.common.init.ModBlocks;
import mod.beethoven92.betterendforge.common.init.ModTags;
import mod.beethoven92.betterendforge.common.util.BlockHelper;
import mod.beethoven92.betterendforge.common.util.ModMathHelper;
import mod.beethoven92.betterendforge.common.world.feature.Mutable;
import mod.beethoven92.betterendforge.common.world.generator.OpenSimplexNoise;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.gen.structure.StructureBoundingBox;
import net.minecraft.world.gen.structure.StructureComponent;
import net.minecraft.world.gen.structure.template.TemplateManager;

public class LakePiece extends StructureComponent
{
	private static final IBlockState ENDSTONE = Blocks.END_STONE.getDefaultState();
	private static final IBlockState AIR = Blocks.AIR.getDefaultState();
	private static final IBlockState WATER = Blocks.WATER.getDefaultState();

	private static final int SHORE_WIDTH = 16;
	private static final double OUTER_WATER_WEIGHT_MIN = 0.1;
	private static final double OUTER_WATER_WEIGHT_MAX = 0.3;
	private static final int GROUND_SEARCH_DEPTH = 32;
	private static final int BRIDGE_DEPTH = 8;
	private static final int SHELL_DEPTH = 4;
	private static final int MAX_AIR_FILL = 4;
	private static final int NO_GROUND = Integer.MIN_VALUE;
	private static final int FLUID_BELOW = Integer.MIN_VALUE + 1;

	private final Map<Integer, Byte> heightmap = new ConcurrentHashMap<>();
	private OpenSimplexNoise noise;
	private BlockPos center = BlockPos.ORIGIN;
	private float radius;
	private float aspect;
	private float depth;
	private int seed;
	private int waterLevel;
	private ResourceLocation biomeID;
	private IBlockState lastSurfaceMaterial;
	private transient SurfaceSampler sampler;

	public LakePiece()
	{
		super(0);
	}

	public LakePiece(BlockPos center, float radius, float depth, Random random, Biome biome, int waterLevel)
	{
		super(random.nextInt());
		this.center = center;
		this.radius = radius;
		this.depth = depth;
		this.seed = random.nextInt();
		this.noise = new OpenSimplexNoise(this.seed);
		this.aspect = radius / depth;
		this.biomeID = ModBiomes.getBiomeID(biome);
		this.waterLevel = waterLevel;
		makeBoundingBox();
	}

	@Override
	protected void readStructureFromNBT(NBTTagCompound nbt, TemplateManager manager)
	{
		int cx = nbt.getInteger("centerX");
		int cy = nbt.getInteger("centerY");
		int cz = nbt.getInteger("centerZ");
		boolean hasCenter = nbt.hasKey("centerX");
		if (!hasCenter)
		{
			cx = nbt.getInteger("cx");
			cy = nbt.getInteger("cy");
			cz = nbt.getInteger("cz");
		}
		this.center = new BlockPos(cx, cy, cz);
		this.radius = nbt.getFloat("radius");
		this.depth = nbt.getFloat("depth");
		this.seed = nbt.getInteger("seed");
		this.noise = new OpenSimplexNoise(this.seed);
		this.aspect = radius / depth;
		this.biomeID = new ResourceLocation(nbt.getString("biomeid"));
		this.waterLevel = nbt.hasKey("water_level") ? nbt.getInteger("water_level") : this.center.getY();
		this.lastSurfaceMaterial = null;
		this.sampler = null;
		makeBoundingBox();
	}

	@Override
	protected void writeStructureToNBT(NBTTagCompound nbt)
	{
		nbt.setInteger("centerX", this.center.getX());
		nbt.setInteger("centerY", this.center.getY());
		nbt.setInteger("centerZ", this.center.getZ());
		nbt.setFloat("radius", this.radius);
		nbt.setFloat("depth", this.depth);
		nbt.setInteger("seed", seed);
		nbt.setString("biomeid", this.biomeID.toString());
		nbt.setInteger("water_level", this.waterLevel);
	}

	private void makeBoundingBox()
	{
		final int margin = 8 + SHORE_WIDTH + 10;
		int minX = MathHelper.floor(center.getX() - radius - margin);
		int minY = carveMinY() - BRIDGE_DEPTH - SHELL_DEPTH;
		int minZ = MathHelper.floor(center.getZ() - radius - margin);
		int maxX = MathHelper.floor(center.getX() + radius + margin);
		int maxY = MathHelper.floor(center.getY() + depth);
		int maxZ = MathHelper.floor(center.getZ() + radius + margin);
		this.boundingBox = new StructureBoundingBox(minX, minY, minZ, maxX, maxY, maxZ);
	}

	private int carveMinY()
	{
		return MathHelper.floor(center.getY() - depth - 8);
	}

	private static boolean isAir(IBlockState state)
	{
		return state.getBlock() == Blocks.AIR;
	}

	private static boolean isFluid(IBlockState state)
	{
		return state.getMaterial().isLiquid();
	}

	private static boolean replaceableOrPlant(IBlockState state)
	{
		return state.getMaterial().isReplaceable()
				|| state.getBlock() instanceof PlantBlock
				|| state.getMaterial() == Material.PLANTS
				|| state.getMaterial() == Material.VINE;
	}

	private IBlockState surfaceMaterial(World world, int wx, int wz)
	{
		if (lastSurfaceMaterial != null)
		{
			return lastSurfaceMaterial;
		}
		IBlockState top = world.getBiome(new BlockPos(wx, center.getY(), wz)).topBlock;
		return top != null ? top : ENDSTONE;
	}

	private IBlockState shorePatch(World world, int wx, int wz, double endstoneBias)
	{
		return noise.eval(wx * 0.1, wz * 0.1, 200) < endstoneBias
				? ENDSTONE
				: surfaceMaterial(world, wx, wz);
	}

	private static IBlockState[] rimPlants()
	{
		return new IBlockState[] {
				ModBlocks.JUNGLE_GRASS.getDefaultState(),
				ModBlocks.UMBRELLA_MOSS.getDefaultState(),
				ModBlocks.BLUE_VINE_FUR.getDefaultState(),
				ModBlocks.FILALUX_WINGS.getDefaultState()
		};
	}

	@Override
	public boolean addComponentParts(World worldIn, Random random, StructureBoundingBox window)
	{
		final int x0 = Math.max(boundingBox.minX, window.minX);
		final int x1 = Math.min(boundingBox.maxX, window.maxX);
		final int z0 = Math.max(boundingBox.minZ, window.minZ);
		final int z1 = Math.min(boundingBox.maxZ, window.maxZ);
		if (x0 > x1 || z0 > z1)
		{
			return true;
		}
		if (sampler == null)
		{
			sampler = new SurfaceSampler(worldIn);
		}

		int minY = carveMinY();
		int maxY = boundingBox.maxY;
		Mutable mut = new Mutable();
		Chunk chunk = null;
		int lastChunkX = Integer.MIN_VALUE;
		int lastChunkZ = Integer.MIN_VALUE;

		for (int wx = x0; wx <= x1; wx++)
		{
			for (int wz = z0; wz <= z1; wz++)
			{
				int cx = wx >> 4;
				int cz = wz >> 4;
				if (chunk == null || cx != lastChunkX || cz != lastChunkZ)
				{
					chunk = worldIn.getChunk(cx, cz);
					lastChunkX = cx;
					lastChunkZ = cz;
				}
				final int lx = wx & 15;
				final int lz = wz & 15;

				float clamp = getHeightClamp(worldIn, 8, wx, wz);
				if (clamp < 0.01)
				{
					continue;
				}

				double nx = wx * 0.1;
				double nz = wz * 0.1;
				int x2 = wx - center.getX();
				int z2 = wz - center.getZ();
				double n = noise.eval(nx, nz) * 1.5 + 1.5;
				double x3 = ModMathHelper.sqr(x2 + noise.eval(nx, nz, 100) * 10);
				double z3 = ModMathHelper.sqr(z2 + noise.eval(nx, nz, -100) * 10);

				for (int y = maxY; y >= minY; y--)
				{
					int yy = (int) (y + n);
					if (yy < 0 || yy > 255)
					{
						continue;
					}
					mut.setPos(lx, yy, lz);
					double y2 = ModMathHelper.sqr((y - center.getY()) * aspect);
					double r2 = radius * clamp;
					double r3 = r2 + 8;
					r2 *= r2;
					r3 = r3 * r3 + 100;
					double dist = x3 + y2 + z3;
					if (dist < r2)
					{
						IBlockState state = chunk.getBlockState(mut);
						if (ModTags.GEN_TERRAIN.contains(state.getBlock())
								&& state.getBlock() != Blocks.END_STONE
								&& state.getBlock() != ModBlocks.ENDSTONE_DUST)
						{
							lastSurfaceMaterial = state;
						}
						if (ModTags.GEN_TERRAIN.contains(state.getBlock()) || isAir(state) || state.getBlock() instanceof PlantBlock)
						{
							if (state.getBlock() instanceof PlantBlock)
							{
								removePlant(chunk, lx, yy, lz);
							}
							state = yy < waterLevel ? WATER : AIR;
							chunk.setBlockState(mut, state);
						}
					}
					else if (dist <= r3 && yy < center.getY())
					{
						IBlockState state = chunk.getBlockState(mut);
						if (!state.isNormalCube() && !state.isOpaqueCube())
						{
							IBlockState above3 = chunk.getBlockState(mut.up(3));
							IBlockState stateAbove = chunk.getBlockState(mut.up());
							if (isAir(stateAbove) && isAir(above3))
							{
								state = shorePatch(worldIn, wx, wz, -0.55);
							}
							else if (isAir(stateAbove))
							{
								state = shorePatch(worldIn, wx, wz, 0.0);
							}
							else
							{
								state = !isFluid(above3) ? ENDSTONE : ModBlocks.ENDSTONE_DUST.getDefaultState();
							}
							double edgeT = (dist - r2) / (r3 - r2);
							double placeChance = edgeT > 0.85 ? 0.2 : edgeT > 0.6 ? 0.5 : 1.0;
							if (placeChance >= 1.0 || random.nextDouble() < placeChance)
							{
								chunk.setBlockState(mut, state);
								fillDownToGround(chunk, mut, yy - 1);
								if (isAir(stateAbove) && random.nextDouble() < 1.0 - 0.75 * edgeT)
								{
									placeRimPlant(worldIn, chunk, lx, yy + 1, lz, wx, wz, random);
								}
							}
						}
					}
				}

				double rc = radius * clamp;
				double ys = (waterLevel - 1 - n - center.getY()) * aspect;
				double edgeSq = rc * rc - ys * ys;
				if (edgeSq > 0)
				{
					double dOut = Math.sqrt(x3 + z3) - Math.sqrt(edgeSq);
					if (dOut <= SHORE_WIDTH + 1)
					{
						groundColumn(worldIn, chunk, mut, lx, lz, wx, wz, dOut);
					}
				}
			}
		}

		fixWater(worldIn, mut, random, x0, x1, z0, z1, minY, maxY);
		return true;
	}

	private void removePlant(Chunk chunk, int lx, int y, int lz)
	{
		int yy = y;
		while (yy < 256 && chunk.getBlockState(new BlockPos(lx, yy, lz)).getBlock() instanceof PlantBlock)
		{
			chunk.setBlockState(new BlockPos(lx, yy, lz), AIR);
			yy++;
		}
		yy = y - 1;
		while (yy >= 0 && chunk.getBlockState(new BlockPos(lx, yy, lz)).getBlock() instanceof PlantBlock)
		{
			chunk.setBlockState(new BlockPos(lx, yy, lz), AIR);
			yy--;
		}
	}

	private void placeRimPlant(World world, Chunk chunk, int lx, int plantY, int lz, int wx, int wz, Random random)
	{
		if (plantY < 0 || plantY > 255)
		{
			return;
		}
		final IBlockState[] plants = rimPlants();
		final int start = random.nextInt(plants.length);
		for (int i = 0; i < plants.length; i++)
		{
			IBlockState plant = plants[(start + i) % plants.length];
			BlockPos worldPos = new BlockPos(wx, plantY, wz);
			if (plant.getBlock().canPlaceBlockAt(world, worldPos))
			{
				chunk.setBlockState(new BlockPos(lx, plantY, lz), plant);
				return;
			}
		}
	}

	private void groundColumn(World world, Chunk chunk, Mutable mut, int lx, int lz, int wx, int wz, double dOut)
	{
		final int surfaceY = waterLevel - 1;
		if (surfaceY < 0 || surfaceY > 255)
		{
			return;
		}
		mut.setPos(lx, surfaceY, lz);
		if (isFluid(chunk.getBlockState(mut)))
		{
			int bottom = surfaceY;
			while (bottom - 1 > 0)
			{
				mut.setY(bottom - 1);
				if (!isFluid(chunk.getBlockState(mut)))
				{
					break;
				}
				bottom--;
			}
			fillBelow(chunk, mut, lx, lz, bottom - 1);
			return;
		}

		final int groundTop = findGroundBelow(chunk, mut, lx, lz, surfaceY);
		if (groundTop == FLUID_BELOW || groundTop >= surfaceY)
		{
			return;
		}
		if (groundTop == NO_GROUND)
		{
			return;
		}

		final double t = Math.min(1.0, dOut / SHORE_WIDTH);
		final double minW = 1.0 - t * (1.0 - OUTER_WATER_WEIGHT_MIN);
		final double maxW = 1.0 - t * (1.0 - OUTER_WATER_WEIGHT_MAX);
		final double noise01 = noise.eval(wx * 0.1, wz * 0.1, 300) * 0.5 + 0.5;
		final double waterWeight = minW + noise01 * (maxW - minW);
		final int target = (int) Math.round(waterWeight * surfaceY + (1.0 - waterWeight) * groundTop);
		if (target <= groundTop || target < 0 || target > 255)
		{
			return;
		}

		mut.setPos(lx, target, lz);
		final IBlockState state = chunk.getBlockState(mut);
		if (isFluid(state))
		{
			return;
		}
		if (!isAir(state) && !replaceableOrPlant(state))
		{
			return;
		}
		chunk.setBlockState(mut, shorePatch(world, wx, wz, -0.55));
		fillDownToGround(chunk, mut, target - 1);
	}

	private int findGroundBelow(Chunk chunk, Mutable mut, int lx, int lz, int from)
	{
		final int floor = Math.max(from - GROUND_SEARCH_DEPTH, 0);
		for (int y = from; y > floor; y--)
		{
			if (y > 255)
			{
				continue;
			}
			mut.setPos(lx, y, lz);
			final IBlockState state = chunk.getBlockState(mut);
			if (isFluid(state))
			{
				return FLUID_BELOW;
			}
			if (!isAir(state) && !replaceableOrPlant(state))
			{
				return y;
			}
		}
		return NO_GROUND;
	}

	private void fillBelow(Chunk chunk, Mutable mut, int lx, int lz, int from)
	{
		if (from > 255)
		{
			from = 255;
		}
		final int groundTop = findGroundBelow(chunk, mut, lx, lz, from);
		final int stopAt;
		if (groundTop != NO_GROUND && groundTop != FLUID_BELOW && from - groundTop <= BRIDGE_DEPTH)
		{
			stopAt = groundTop;
		}
		else
		{
			stopAt = from - SHELL_DEPTH;
		}
		for (int y = from; y > stopAt && y >= 0; y--)
		{
			mut.setPos(lx, y, lz);
			final IBlockState state = chunk.getBlockState(mut);
			if (isFluid(state))
			{
				break;
			}
			if (!isAir(state) && !replaceableOrPlant(state))
			{
				break;
			}
			chunk.setBlockState(mut, ENDSTONE);
		}
	}

	private void fillDownToGround(Chunk chunk, Mutable mut, int from)
	{
		final int lx = mut.getX();
		final int lz = mut.getZ();
		final int origY = mut.getY();
		int groundY = Integer.MIN_VALUE;
		final int floor = Math.max(from - MAX_AIR_FILL, 0);
		for (int y = from; y >= floor; y--)
		{
			if (y > 255)
			{
				continue;
			}
			mut.setY(y);
			final IBlockState state = chunk.getBlockState(mut);
			if (isFluid(state))
			{
				mut.setY(origY);
				return;
			}
			if (!isAir(state) && !replaceableOrPlant(state))
			{
				groundY = y;
				break;
			}
		}
		if (groundY == Integer.MIN_VALUE)
		{
			mut.setY(origY);
			return;
		}
		for (int y = from; y >= groundY; y--)
		{
			if (y < 0 || y > 255)
			{
				continue;
			}
			mut.setY(y);
			chunk.setBlockState(mut, ENDSTONE);
		}
		mut.setY(origY);
	}

	private void fixWater(World world, Mutable mut, Random random, int x0, int x1, int z0, int z1, int minY, int maxY)
	{
		Chunk chunk = null;
		int lastChunkX = Integer.MIN_VALUE;
		int lastChunkZ = Integer.MIN_VALUE;
		for (int wx = x0; wx <= x1; wx++)
		{
			for (int wz = z0; wz <= z1; wz++)
			{
				int cx = wx >> 4;
				int cz = wz >> 4;
				if (chunk == null || cx != lastChunkX || cz != lastChunkZ)
				{
					chunk = world.getChunk(cx, cz);
					lastChunkX = cx;
					lastChunkZ = cz;
				}
				final int lx = wx & 15;
				final int lz = wz & 15;
				for (int y = Math.max(0, minY); y <= Math.min(255, maxY); y++)
				{
					mut.setPos(lx, y, lz);
					IBlockState state = chunk.getBlockState(mut);
					if (isFluid(state))
					{
						if (y - 1 >= 0)
						{
							mut.setY(y - 1);
							if (isAir(chunk.getBlockState(mut)))
							{
								mut.setY(y + 1 <= 255 ? y + 1 : y);
								IBlockState bState = chunk.getBlockState(mut);
								if (y + 1 > 255 || isAir(bState))
								{
									bState = shorePatch(world, wx, wz, 0.0);
								}
								else
								{
									bState = !isFluid(bState) ? ENDSTONE : ModBlocks.ENDSTONE_DUST.getDefaultState();
								}
								mut.setY(y);
								makeEndstonePillar(chunk, mut, bState, lx, lz);
								continue;
							}
						}
						if (lx > 1 && lx < 15 && lz > 1 && lz < 15)
						{
							mut.setY(y);
							for (EnumFacing dir : BlockHelper.HORIZONTAL_DIRECTIONS)
							{
								int nlx = lx + dir.getXOffset();
								int nlz = lz + dir.getZOffset();
								if (isAir(chunk.getBlockState(new BlockPos(nlx, y, nlz))))
								{
									if (y + 1 > 255)
									{
										break;
									}
									mut.setY(y + 1);
									IBlockState bState = chunk.getBlockState(mut);
									if (isAir(bState))
									{
										bState = shorePatch(world, wx, wz, 0.0);
									}
									else
									{
										bState = !isFluid(bState) ? ENDSTONE : ModBlocks.ENDSTONE_DUST.getDefaultState();
									}
									mut.setY(y);
									makeEndstonePillar(chunk, mut, bState, lx, lz);
									break;
								}
							}
						}
					}
				}
			}
		}
	}

	private void makeEndstonePillar(Chunk chunk, Mutable mut, IBlockState terrain, int lx, int lz)
	{
		chunk.setBlockState(mut, terrain);
		int y = mut.getY() - 1;
		while (y >= 0)
		{
			mut.setPos(lx, y, lz);
			if (!isFluid(chunk.getBlockState(mut)))
			{
				break;
			}
			chunk.setBlockState(mut, ENDSTONE);
			y--;
		}
	}

	private int getHeight(World world, int wx, int wz)
	{
		int p = ((wx & 2047) << 11) | (wz & 2047);
		Byte h = heightmap.get(p);
		if (h != null)
		{
			return h;
		}
		if (biomeID != null && !ModBiomes.getBiomeID(world.getBiome(new BlockPos(wx, center.getY(), wz))).equals(biomeID))
		{
			heightmap.put(p, (byte) 0);
			return 0;
		}
		int y = sampler.getHeight(wx, wz);
		y = MathHelper.abs(y - center.getY());
		byte val = (byte) (y < 8 ? 1 : 0);
		heightmap.put(p, val);
		return val;
	}

	private float getHeightClamp(World world, int radius, int posX, int posZ)
	{
		Mutable mut = new Mutable();
		int r2 = radius * radius;
		float height = 0;
		float max = 0;
		for (int x = -radius; x <= radius; x++)
		{
			mut.setX(posX + x);
			int x2 = x * x;
			for (int z = -radius; z <= radius; z++)
			{
				mut.setZ(posZ + z);
				int z2 = z * z;
				if (x2 + z2 < r2)
				{
					float mult = 1 - (float) Math.sqrt(x2 + z2) / radius;
					max += mult;
					height += getHeight(world, mut.getX(), mut.getZ()) * mult;
				}
			}
		}
		if (max <= 0)
		{
			return 0;
		}
		height /= max;
		return MathHelper.clamp(height, 0, 1);
	}
}
