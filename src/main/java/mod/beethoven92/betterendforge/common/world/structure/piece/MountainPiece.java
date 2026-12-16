package mod.beethoven92.betterendforge.common.world.structure.piece;

import java.util.Map;
import java.util.Random;
import java.util.concurrent.ConcurrentHashMap;

import mod.beethoven92.betterendforge.common.init.ModBiomes;
import mod.beethoven92.betterendforge.common.init.ModBlocks;
import mod.beethoven92.betterendforge.common.init.ModTags;
import mod.beethoven92.betterendforge.common.util.ModMathHelper;
import mod.beethoven92.betterendforge.common.world.feature.Mutable;
import mod.beethoven92.betterendforge.common.world.generator.OpenSimplexNoise;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.gen.structure.StructureBoundingBox;
import net.minecraft.world.gen.structure.StructureComponent;
import net.minecraft.world.gen.structure.template.TemplateManager;

/**
 * 对应 26.3 的 CrystalMountainPiece：在山体范围内抬高地形并点缀极光水晶。
 */
public class MountainPiece extends StructureComponent
{
	private static final float CRYSTAL_END_STONE_CRYSTAL_CHANCE = 0.03F;
	private static final float CRYSTAL_MOSS_CRYSTAL_CHANCE = 0.02F;
	private static final int CRYSTAL_BIG_MAX_COUNT = 6;

	private static final OpenSimplexNoise SPLIT_NOISE = new OpenSimplexNoise(4141);

	private final Map<Integer, Integer> heightmap = new ConcurrentHashMap<>();
	private BlockPos center = BlockPos.ORIGIN;
	private float radius;
	private float height;
	private float r2;
	private OpenSimplexNoise noise1;
	private OpenSimplexNoise noise2;
	private IBlockState top;
	private int seed1;
	private int seed2;
	private ResourceLocation biomeID;
	private transient SurfaceSampler sampler;

	public MountainPiece()
	{
		super(0);
	}

	public MountainPiece(BlockPos center, float radius, float height, Random random, Biome biome)
	{
		super(random.nextInt());
		this.center = center;
		this.radius = radius;
		this.height = height;
		this.r2 = radius * radius;
		this.seed1 = random.nextInt();
		this.seed2 = random.nextInt();
		this.noise1 = new OpenSimplexNoise(this.seed1);
		this.noise2 = new OpenSimplexNoise(this.seed2);
		this.top = ModBlocks.CRYSTAL_MOSS.getDefaultState();
		this.biomeID = ModBiomes.getBiomeID(biome);
		makeBoundingBox();
	}

	@Override
	protected void readStructureFromNBT(NBTTagCompound nbt, TemplateManager manager)
	{
		this.center = new BlockPos(nbt.getInteger("centerX"), nbt.getInteger("centerY"), nbt.getInteger("centerZ"));
		this.radius = nbt.getFloat("radius");
		this.height = nbt.getFloat("height");
		this.biomeID = new ResourceLocation(nbt.getString("biomeid"));
		this.r2 = this.radius * this.radius;
		this.seed1 = nbt.getInteger("seed1");
		this.seed2 = nbt.getInteger("seed2");
		this.noise1 = new OpenSimplexNoise(this.seed1);
		this.noise2 = new OpenSimplexNoise(this.seed2);
		this.top = ModBlocks.CRYSTAL_MOSS.getDefaultState();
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
		nbt.setFloat("height", this.height);
		nbt.setInteger("seed1", this.seed1);
		nbt.setInteger("seed2", this.seed2);
		nbt.setString("biomeid", this.biomeID.toString());
	}

	private void makeBoundingBox()
	{
		int minX = MathHelper.floor(center.getX() - radius);
		int minY = Math.max(0, MathHelper.floor(center.getY() - radius));
		int minZ = MathHelper.floor(center.getZ() - radius);
		int maxX = MathHelper.floor(center.getX() + radius + 1);
		int maxY = Math.min(255, MathHelper.floor(center.getY() + radius + 1));
		int maxZ = MathHelper.floor(center.getZ() + radius + 1);
		this.boundingBox = new StructureBoundingBox(minX, minY, minZ, maxX, maxY, maxZ);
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

		Mutable pos = new Mutable();
		Chunk chunk = null;
		int lastChunkX = Integer.MIN_VALUE;
		int lastChunkZ = Integer.MIN_VALUE;
		final Map<Long, Integer> columnTops = new java.util.HashMap<>();

		// 山体
		for (int wx = x0; wx <= x1; wx++)
		{
			int px2 = wx - center.getX();
			px2 *= px2;
			for (int wz = z0; wz <= z1; wz++)
			{
				int pz2 = wz - center.getZ();
				pz2 *= pz2;
				float dist = px2 + pz2;
				if (dist >= r2)
				{
					continue;
				}
				dist = 1 - (float) Math.pow(dist / r2, 0.3);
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
				int minY = chunk.getHeightValue(lx, lz);
				int finalTop = minY;
				if (minY < 10)
				{
					columnTops.put(columnKey(wx, wz), finalTop);
					continue;
				}
				pos.setPos(lx, minY, lz);
				while (!ModTags.GEN_TERRAIN.contains(chunk.getBlockState(pos).getBlock())
						&& pos.getY() > 56
						&& chunk.getBlockState(pos.down()).getBlock() == Blocks.AIR)
				{
					pos.setY(pos.getY() - 1);
				}
				minY = pos.getY();
				minY = Math.max(minY, sampler.getHeight(wx, wz));
				if (minY > center.getY() - 8)
				{
					float maxY = dist * height * getHeightClamp(worldIn, 12, wx, wz);
					if (maxY > 0)
					{
						maxY *= (float) noise1.eval(wx * 0.05, wz * 0.05) * 0.3F + 0.7F;
						maxY *= (float) noise1.eval(wx * 0.1, wz * 0.1) * 0.1F + 0.8F;
						maxY += center.getY();
						int maxYI = (int) maxY;
						int cover = maxYI - 1;
						boolean needCover = splitNoise(wx, wz) > -0.5;
						for (int y = minY - 1; y < maxYI; y++)
						{
							if (y < 0 || y > 255)
							{
								continue;
							}
							pos.setPos(lx, y, lz);
							chunk.setBlockState(pos, needCover && y == cover ? top : Blocks.END_STONE.getDefaultState());
						}
						if (maxYI > finalTop)
						{
							finalTop = maxYI;
						}
					}
				}
				columnTops.put(columnKey(wx, wz), finalTop);
			}
		}

		// 小水晶
		for (int wx = x0; wx <= x1; wx++)
		{
			int px2 = wx - center.getX();
			px2 *= px2;
			for (int wz = z0; wz <= z1; wz++)
			{
				int pz2 = wz - center.getZ();
				pz2 *= pz2;
				if (px2 + pz2 >= r2)
				{
					continue;
				}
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
				Integer topVal = columnTops.get(columnKey(wx, wz));
				int y = topVal != null ? topVal : chunk.getHeightValue(lx, lz);
				if (y <= 55)
				{
					continue;
				}
				IBlockState below = chunk.getBlockState(new BlockPos(lx, y - 1, lz));
				boolean endStone = below.getBlock() == Blocks.END_STONE;
				boolean moss = below.getBlock() == ModBlocks.CRYSTAL_MOSS;
				if (!endStone && !moss)
				{
					continue;
				}
				float chance = moss ? CRYSTAL_MOSS_CRYSTAL_CHANCE : CRYSTAL_END_STONE_CRYSTAL_CHANCE;
				if (random.nextFloat() >= chance)
				{
					continue;
				}
				int radius = 1;
				float fill = random.nextBoolean() ? 0 : 1;
				int crystalHeight = crystalHeight(radius, y, random);
				crystal(chunk, lx, lz, y, radius, crystalHeight, fill, random);
			}
		}

		// 大水晶（每个窗口一次，按高度预算）
		{
			int sx = Math.min(x1, x0 + 8);
			int sz = Math.min(z1, z0 + 8);
			Integer centerTopVal = columnTops.get(columnKey(sx, sz));
			int centerTop = centerTopVal != null ? centerTopVal : 0;
			int bigCount = MathHelper.clamp((centerTop - (center.getY() + 24)) / 5, 0, CRYSTAL_BIG_MAX_COUNT);
			for (int i = 0; i < bigCount; i++)
			{
				int cr = ModMathHelper.randRange(2, 3, random);
				int ox = ModMathHelper.randRange(cr, 15 - cr, random);
				int oz = ModMathHelper.randRange(cr, 15 - cr, random);
				int wx = x0 + ox;
				int wz = z0 + oz;
				if (wx > x1 || wz > z1)
				{
					continue;
				}
				int px2 = wx - center.getX();
				px2 *= px2;
				int pz2 = wz - center.getZ();
				pz2 *= pz2;
				if (px2 + pz2 >= r2)
				{
					continue;
				}
				int cx = wx >> 4;
				int cz = wz >> 4;
				Chunk c = worldIn.getChunk(cx, cz);
				int lx = wx & 15;
				int lz = wz & 15;
				Integer topVal = columnTops.get(columnKey(wx, wz));
				int y = topVal != null ? topVal : c.getHeightValue(lx, lz);
				if (y <= 60)
				{
					continue;
				}
				IBlockState below = c.getBlockState(new BlockPos(lx, y - 1, lz));
				if (below.getBlock() != Blocks.END_STONE && below.getBlock() != ModBlocks.CRYSTAL_MOSS)
				{
					continue;
				}
				float fill = ModMathHelper.randRange(0F, 1F, random);
				int crystalHeight = crystalHeight(cr, y, random);
				crystal(c, lx, lz, y, cr, crystalHeight, fill, random);
			}
		}

		return true;
	}

	private static double splitNoise(int wx, int wz)
	{
		Random r = new Random((long) wx * 341873128712L ^ (long) wz * 132897987541L);
		return SPLIT_NOISE.eval(wx * 0.1, wz * 0.1) + (r.nextDouble() * 0.4 - 0.2);
	}

	private static long columnKey(int x, int z)
	{
		return ((long) x << 32) ^ (z & 0xFFFFFFFFL);
	}

	private int crystalHeight(int radius, int y, Random random)
	{
		float altitudeFactor = (radius - 1) * 0.9F;
		return MathHelper.floor(radius * ModMathHelper.randRange(1.5F, 3F, random) + (y - 80) * 0.3F * altitudeFactor);
	}

	private void crystal(Chunk chunk, int lx, int lz, int posY, int radius, int height, float fill, Random random)
	{
		Mutable mut = new Mutable();
		int max = MathHelper.floor(fill * radius + radius + 0.5F);
		int topY = height + posY;
		int embedBonus = Math.max(0, 3 - radius);
		int base = posY - ModMathHelper.randRange(3 + embedBonus, 7 + embedBonus, random);
		if (posY - base > 8)
		{
			base = posY - 8;
		}
		int span = topY - base;
		if (span <= 0)
		{
			return;
		}
		float angle = ModMathHelper.randRange(0F, (float) (Math.PI * 2), random);
		float dirX = MathHelper.sin(angle);
		float dirZ = MathHelper.cos(angle);
		int leanBlocks = Math.min(ModMathHelper.randRange(radius, radius * 2, random), Math.max(1, span / 2));
		int slantBlocks = Math.min(ModMathHelper.randRange(radius, radius * 2, random), Math.max(1, span / 2));
		int maxTop = topY + slantBlocks + 1;
		for (int y = Math.max(0, base); y < Math.min(256, maxTop); y++)
		{
			float t = (float) (y - base) / span;
			int cx = lx + Math.round(dirX * leanBlocks * t);
			int cz = lz + Math.round(dirZ * leanBlocks * t);
			for (int x = -radius; x <= radius; x++)
			{
				int wx = cx + x;
				if (wx < 0 || wx >= 16)
				{
					continue;
				}
				int ax = Math.abs(x);
				for (int z = -radius; z <= radius; z++)
				{
					int wz = cz + z;
					if (wz < 0 || wz >= 16)
					{
						continue;
					}
					int az = Math.abs(z);
					if (ax + az >= max)
					{
						continue;
					}
					int localTop = topY + Math.round((dirX * x + dirZ * z) / (float) radius * slantBlocks);
					if (y < localTop)
					{
						mut.setPos(wx, y, wz);
						chunk.setBlockState(mut, ModBlocks.AURORA_CRYSTAL.getDefaultState());
					}
				}
			}
		}
	}

	private int getHeight(World world, int wx, int wz)
	{
		int p = ((wx & 2047) << 11) | (wz & 2047);
		Integer h = heightmap.get(p);
		if (h != null)
		{
			return h;
		}
		if (biomeID != null && !ModBiomes.getBiomeID(world.getBiome(new BlockPos(wx, center.getY(), wz))).equals(biomeID))
		{
			heightmap.put(p, -10);
			return -10;
		}
		h = sampler.getHeight(wx, wz);
		h = MathHelper.abs(h - center.getY());
		if (h > 4)
		{
			h = 4 - h;
			heightmap.put(p, h);
			return h;
		}
		h = MathHelper.floor(noise2.eval(wx * 0.01, wz * 0.01) * noise2.eval(wx * 0.002, wz * 0.002) * 8 + 8);
		if (h < 0)
		{
			heightmap.put(p, 0);
			return 0;
		}
		heightmap.put(p, h);
		return h;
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
				float mult = 1 - (float) Math.sqrt(x2 + z2) / radius;
				if (mult > 0)
				{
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
		return MathHelper.clamp(height / radius, 0, 1);
	}
}
