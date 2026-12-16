package mod.beethoven92.betterendforge.common.world.structure.piece;

import java.util.Map;
import java.util.Random;
import java.util.concurrent.ConcurrentHashMap;

import mod.beethoven92.betterendforge.common.init.ModBiomes;
import mod.beethoven92.betterendforge.common.util.ModMathHelper;
import mod.beethoven92.betterendforge.common.world.feature.Mutable;
import mod.beethoven92.betterendforge.common.world.generator.OpenSimplexNoise;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.nbt.NBTUtil;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.gen.structure.StructureBoundingBox;
import net.minecraft.world.gen.structure.StructureComponent;
import net.minecraft.world.gen.structure.template.TemplateManager;

public class PaintedMountainPiece extends StructureComponent
{
	private final Map<Integer, Integer> heightmap = new ConcurrentHashMap<>();
	private OpenSimplexNoise noise1;
	private OpenSimplexNoise noise2;
	private BlockPos center = BlockPos.ORIGIN;
	private float radius;
	private float height;
	private float r2;
	private ResourceLocation biomeID;
	private IBlockState[] slises;
	private int seed1;
	private int seed2;
	private transient SurfaceSampler sampler;

	public PaintedMountainPiece()
	{
		super(0);
	}

	public PaintedMountainPiece(BlockPos center, float radius, float height, Random random, Biome biome, IBlockState[] slises)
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
		this.biomeID = ModBiomes.getBiomeID(biome);
		this.slises = slises;
		makeBoundingBox();
	}

	@Override
	protected void readStructureFromNBT(NBTTagCompound nbt, TemplateManager manager)
	{
		center = new BlockPos(nbt.getInteger("centerX"), nbt.getInteger("centerY"), nbt.getInteger("centerZ"));
		radius = nbt.getFloat("radius");
		height = nbt.getFloat("height");
		biomeID = new ResourceLocation(nbt.getString("biome"));
		r2 = radius * radius;
		seed1 = nbt.getInteger("seed1");
		seed2 = nbt.getInteger("seed2");
		noise1 = new OpenSimplexNoise(seed1);
		noise2 = new OpenSimplexNoise(seed2);
		NBTTagList slise = nbt.getTagList("slises", 10);
		slises = new IBlockState[slise.tagCount()];
		for (int i = 0; i < slises.length; i++)
		{
			slises[i] = NBTUtil.readBlockState(slise.getCompoundTagAt(i));
		}
		sampler = null;
		makeBoundingBox();
	}

	@Override
	protected void writeStructureToNBT(NBTTagCompound nbt)
	{
		nbt.setInteger("centerX", this.center.getX());
		nbt.setInteger("centerY", this.center.getY());
		nbt.setInteger("centerZ", this.center.getZ());
		nbt.setFloat("radius", radius);
		nbt.setFloat("height", height);
		nbt.setString("biome", biomeID.toString());
		nbt.setInteger("seed1", seed1);
		nbt.setInteger("seed2", seed2);
		NBTTagList slise = new NBTTagList();
		for (IBlockState state : slises)
		{
			slise.appendTag(NBTUtil.writeBlockState(new NBTTagCompound(), state));
		}
		nbt.setTag("slises", slise);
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
		if (x0 > x1 || z0 > z1 || slises == null || slises.length == 0)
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
				dist = 1 - dist / r2;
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
				pos.setPos(lx, minY - 1, lz);
				while (chunk.getBlockState(pos).getBlock() == Blocks.AIR && pos.getY() > 50)
				{
					pos.setY(pos.getY() - 1);
				}
				minY = pos.getY();
				minY = Math.max(minY, sampler.getHeight(wx, wz));
				if (minY > center.getY() - 8)
				{
					float maxY = dist * height * getHeightClamp(worldIn, 10, wx, wz);
					if (maxY > 0)
					{
						maxY *= (float) noise1.eval(wx * 0.05, wz * 0.05) * 0.3F + 0.7F;
						maxY *= (float) noise1.eval(wx * 0.1, wz * 0.1) * 0.1F + 0.9F;
						maxY += center.getY();
						float offset = (float) (noise1.eval(wx * 0.07, wz * 0.07) * 5 + noise1.eval(wx * 0.2, wz * 0.2) * 2 + 7);
						for (int y = minY - 1; y < maxY; y++)
						{
							if (y < 0 || y > 255)
							{
								continue;
							}
							pos.setPos(lx, y, lz);
							int index = MathHelper.floor((y + offset) * 0.65F) % slises.length;
							if (index < 0)
							{
								index += slises.length;
							}
							chunk.setBlockState(pos, slises[index]);
						}
					}
				}
			}
		}
		return true;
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
			heightmap.put(p, -4);
			return -4;
		}
		h = sampler.getHeight(wx, wz);
		if (h < 57)
		{
			heightmap.put(p, -4);
			return -4;
		}
		h = MathHelper.floor(noise2.eval(wx * 0.005, wz * 0.005) * noise2.eval(wx * 0.001, wz * 0.001) * 8 + 8);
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
