package mod.beethoven92.betterendforge.common.world.structure.piece;

import java.util.Random;
import java.util.Set;

import com.google.common.collect.Sets;
import com.canoestudio.retrofuturegamedrops.sulfur.BlockSulfurSpike;
import com.canoestudio.retrofuturegamedrops.sulfur.Thickness;
import mod.beethoven92.betterendforge.common.block.BrimstoneBlock;
import mod.beethoven92.betterendforge.common.block.SulphurCrystalBlock;
import mod.beethoven92.betterendforge.common.block.template.UnderwaterWallPlantBlock;
import mod.beethoven92.betterendforge.common.init.ModBlocks;
import mod.beethoven92.betterendforge.common.init.ModTags;
import mod.beethoven92.betterendforge.common.util.BlockHelper;
import mod.beethoven92.betterendforge.common.util.ModMathHelper;
import mod.beethoven92.betterendforge.common.world.feature.Mutable;
import mod.beethoven92.betterendforge.common.world.feature.SulphurFloorMix;
import mod.beethoven92.betterendforge.common.world.generator.OpenSimplexNoise;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.registry.ForgeRegistries;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTUtil;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.gen.structure.StructureBoundingBox;
import net.minecraft.world.gen.structure.template.TemplateManager;

public class SulphuricCavePiece extends BasePiece
{
	private static final IBlockState CAVE_AIR = Blocks.AIR.getDefaultState();
	private static final IBlockState WATER = Blocks.WATER.getDefaultState();
	private static final EnumFacing[] HORIZONTAL = BlockHelper.makeHorizontal();

	private BlockPos center;
	private float radius;
	private int waterLevel;
	private int[] ventDX;
	private int[] ventDZ;

	public SulphuricCavePiece()
	{
		super(0);
	}

	public SulphuricCavePiece(BlockPos center, float radius, Random random)
	{
		super(random.nextInt());
		this.center = center;
		this.radius = radius;
		this.waterLevel = center.getY() + ModMathHelper.randRange(ModMathHelper.floor(radius * 0.8F), ModMathHelper.floor(radius), random);
		resolveVentColumns(random);
		makeBoundingBox();
	}

	private void resolveVentColumns(Random random)
	{
		if (random.nextInt(4) != 0)
		{
			ventDX = new int[0];
			ventDZ = new int[0];
			return;
		}
		int count = ModMathHelper.randRange(5, 20, random);
		ventDX = new int[count];
		ventDZ = new int[count];
		for (int i = 0; i < count; i++)
		{
			ventDX[i] = ModMathHelper.floor(random.nextGaussian() * 2 + 0.5);
			ventDZ[i] = ModMathHelper.floor(random.nextGaussian() * 2 + 0.5);
		}
	}

	@Override
	protected void readStructureFromNBT(NBTTagCompound tag, TemplateManager manager)
	{
		center = NBTUtil.getPosFromTag(tag.getCompoundTag("center"));
		radius = tag.getFloat("radius");
		waterLevel = tag.getInteger("water_level");
		ventDX = tag.getIntArray("vent_dx");
		ventDZ = tag.getIntArray("vent_dz");
		if (ventDX.length != ventDZ.length)
		{
			ventDX = new int[0];
			ventDZ = new int[0];
		}
		makeBoundingBox();
	}

	@Override
	protected void writeStructureToNBT(NBTTagCompound tag)
	{
		tag.setTag("center", NBTUtil.createPosTag(center));
		tag.setFloat("radius", radius);
		tag.setInteger("water_level", waterLevel);
		tag.setIntArray("vent_dx", ventDX);
		tag.setIntArray("vent_dz", ventDZ);
	}

	private void makeBoundingBox()
	{
		int reach = ModMathHelper.floor(radius) + 5;
		int minX = center.getX() - reach;
		int maxX = center.getX() + reach;
		int minZ = center.getZ() - reach;
		int maxZ = center.getZ() + reach;
		int minY = ModMathHelper.floor(center.getY() - reach / 1.6D) - 1;
		int maxY = ModMathHelper.floor(center.getY() + reach / 1.6D) + 1;
		this.boundingBox = new StructureBoundingBox(minX, minY, minZ, maxX, maxY, maxZ);
	}

	@Override
	public boolean addComponentParts(World world, Random random, StructureBoundingBox window)
	{
		final int x0 = Math.max(boundingBox.minX, window.minX);
		final int x1 = Math.min(boundingBox.maxX, window.maxX);
		final int z0 = Math.max(boundingBox.minZ, window.minZ);
		final int z1 = Math.min(boundingBox.maxZ, window.maxZ);
		final int y1 = Math.max(boundingBox.minY, 0);
		final int y2 = Math.min(boundingBox.maxY, 255);
		if (x0 > x1 || z0 > z1 || y1 > y2)
		{
			return true;
		}

		final int cx = center.getX();
		final int cy = center.getY();
		final int cz = center.getZ();
		final OpenSimplexNoise noise = new OpenSimplexNoise(ModMathHelper.getSeed(534, cx, cz));
		final double hr = radius * 0.75D;
		final double nr = radius * 0.25D;
		final IBlockState rock = ModBlocks.SULPHURIC_ROCK.stone.getDefaultState();
		final Set<BlockPos> brimstone = Sets.newHashSet();
		Mutable mut = new Mutable();

		for (int wx = x0; wx <= x1; wx++)
		{
			int xsq = wx - cx;
			xsq *= xsq;
			int lx = wx & 15;
			mut.setX(lx);
			Chunk chunk = null;
			int lastCz = Integer.MIN_VALUE;
			for (int wz = z0; wz <= z1; wz++)
			{
				int cz2 = wz >> 4;
				if (chunk == null || cz2 != lastCz)
				{
					chunk = world.getChunk(wx >> 4, cz2);
					lastCz = cz2;
				}
				int zsq = wz - cz;
				zsq *= zsq;
				mut.setZ(wz & 15);
				for (int y = y1; y <= y2; y++)
				{
					int ysq = y - cy;
					ysq *= 1.6D;
					ysq *= ysq;
					double r = noise.eval(wx * 0.1D, y * 0.1D, wz * 0.1D) * nr + hr;
					double r2 = r + 5;
					double dist = xsq + ysq + zsq;
					if (dist < r * r)
					{
						mut.setY(y);
						IBlockState state = chunk.getBlockState(mut);
						if (isReplaceable(state))
						{
							chunk.setBlockState(mut, y < waterLevel ? WATER : CAVE_AIR);
						}
					}
					else if (dist < r2 * r2)
					{
						mut.setY(y);
						IBlockState state = chunk.getBlockState(mut);
						if (ModTags.GEN_TERRAIN.contains(state.getBlock()) || state.getBlock() == Blocks.AIR)
						{
							double v = noise.eval(wx * 0.1D, y * 0.1D, wz * 0.1D)
									+ noise.eval(wx * 0.03D, y * 0.03D, wz * 0.03D) * 0.5D;
							if (v > 0.4D)
							{
								brimstone.add(new BlockPos(wx, y, wz));
							}
							else
							{
								chunk.setBlockState(mut, rock);
							}
						}
					}
				}
			}
		}

		for (BlockPos pos : brimstone)
		{
			placeBrimstone(world, pos, random);
		}

		placeSulfurSpikeClusters(world, random, x0, x1, z0, z1, y1, y2);

		for (int i = 0; i < ventDX.length; i++)
		{
			int wx = cx + ventDX[i];
			int wz = cz + ventDZ[i];
			if (wx < x0 || wx > x1 || wz < z0 || wz > z1)
			{
				continue;
			}
			placeVentColumn(world, random, wx, wz, y1, y2);
		}
		return true;
	}

	private static Block sulfurSpikeBlock()
	{
		return ForgeRegistries.BLOCKS.getValue(new ResourceLocation("retrofuturegamedrops", "sulfur_spike"));
	}

	private void placeSulfurSpikeClusters(World world, Random random, int x0, int x1, int z0, int z1, int y1, int y2)
	{
		Block spike = sulfurSpikeBlock();
		if (!(spike instanceof BlockSulfurSpike))
		{
			return;
		}
		int attempts = (x1 - x0 + 1) * (z1 - z0 + 1) / 24;
		for (int i = 0; i < attempts; i++)
		{
			int x = ModMathHelper.randRange(x0, x1, random);
			int z = ModMathHelper.randRange(z0, z1, random);
			boolean fromCeiling = random.nextBoolean();
			int surfaceY = Integer.MIN_VALUE;
			int found = 0;
			for (int y = y1 + 1; y <= y2 - 1; y++)
			{
				if (getState(world, x, y, z).getBlock() != Blocks.AIR)
				{
					continue;
				}
				if (!isSpikeAnchor(getState(world, x, fromCeiling ? y + 1 : y - 1, z)))
				{
					continue;
				}
				found++;
				if (random.nextInt(found) == 0)
				{
					surfaceY = y;
				}
			}
			if (surfaceY == Integer.MIN_VALUE)
			{
				continue;
			}
			int cluster = 1 + random.nextInt(4);
			for (int c = 0; c < cluster; c++)
			{
				int sx = x + ModMathHelper.randRange(-2, 2, random);
				int sz = z + ModMathHelper.randRange(-2, 2, random);
				if (sx < x0 || sx > x1 || sz < z0 || sz > z1)
				{
					continue;
				}
				placeSpike(world, random, spike, sx, surfaceY, sz, fromCeiling, y1, y2);
			}
		}
	}

	private static boolean isSpikeAnchor(IBlockState state)
	{
		return state.getBlock() == ModBlocks.BRIMSTONE
				|| state.getBlock() == ModBlocks.SULPHURIC_ROCK.stone
				|| SulphurFloorMix.isDepositBlock(state);
	}

	private void placeSpike(World world, Random random, Block spike, int x, int openY, int z, boolean fromCeiling, int y1, int y2)
	{
		EnumFacing tipDir = fromCeiling ? EnumFacing.DOWN : EnumFacing.UP;
		int grow = fromCeiling ? -1 : 1;
		if (!isSpikeAnchor(getState(world, x, openY - grow, z)))
		{
			return;
		}
		int length = 1 + random.nextInt(3);
		for (int n = 0; n < length; n++)
		{
			int y = openY + grow * n;
			if (y < y1 || y > y2 || getState(world, x, y, z).getBlock() != Blocks.AIR)
			{
				return;
			}
			Thickness thickness;
			if (n == length - 1)
			{
				thickness = Thickness.TIP;
			}
			else if (n == 0)
			{
				thickness = Thickness.BASE;
			}
			else
			{
				thickness = Thickness.MIDDLE;
			}
			IBlockState state = spike.getDefaultState()
					.withProperty(BlockSulfurSpike.VERTICAL_DIRECTION, tipDir)
					.withProperty(BlockSulfurSpike.THICKNESS, thickness);
			setState(world, x, y, z, state);
		}
	}

	private void placeVentColumn(World world, Random random, int wx, int wz, int minY, int maxY)
	{
		int dist = ModMathHelper.floor(3 - ModMathHelper.length(wx - center.getX(), wz - center.getZ())) + random.nextInt(2);
		if (dist <= 0)
		{
			return;
		}
		int y = center.getY();
		IBlockState state = getState(world, wx, y, wz);
		while ((state.getMaterial().isLiquid() || state.getMaterial() == Material.PLANTS || state.getMaterial() == Material.WATER) && y > minY)
		{
			y--;
			state = getState(world, wx, y, wz);
		}
		if (!ModTags.GEN_TERRAIN.contains(state.getBlock()) || getState(world, wx, y + 1, wz).getBlock() == ModBlocks.HYDROTHERMAL_VENT)
		{
			return;
		}
		Mutable mut = new Mutable();
		EnumFacing[] horizontal = HORIZONTAL.clone();
		for (int j = 0; j <= dist; j++)
		{
			if (y < minY || y > maxY)
			{
				return;
			}
			setState(world, wx, y, wz, ModBlocks.SULPHURIC_ROCK.stone.getDefaultState());
			ModMathHelper.shuffle(horizontal, random);
			for (EnumFacing dir : horizontal)
			{
				int pxx = wx + dir.getXOffset();
				int pzz = wz + dir.getZOffset();
				if (random.nextBoolean() && getState(world, pxx, y, pzz).getBlock() == Blocks.WATER)
				{
					setState(world, pxx, y, pzz, ModBlocks.TUBE_WORM.getDefaultState().withProperty(UnderwaterWallPlantBlock.FACING, dir));
				}
			}
			y++;
		}
		if (y < minY || y > maxY)
		{
			return;
		}
		setState(world, wx, y, wz, ModBlocks.HYDROTHERMAL_VENT.getDefaultState());
		y++;
		state = getState(world, wx, y, wz);
		while (state.getBlock() == Blocks.WATER && y <= maxY)
		{
			setState(world, wx, y, wz, ModBlocks.VENT_BUBBLE_COLUMN.getDefaultState());
			world.scheduleUpdate(new BlockPos(wx, y, wz), ModBlocks.VENT_BUBBLE_COLUMN, ModMathHelper.randRange(8, 32, random));
			y++;
			state = getState(world, wx, y, wz);
		}
	}

	private static IBlockState getState(World world, int x, int y, int z)
	{
		if (y < 0 || y > 255)
		{
			return Blocks.AIR.getDefaultState();
		}
		Chunk chunk = world.getChunk(x >> 4, z >> 4);
		return chunk.getBlockState(new BlockPos(x & 15, y, z & 15));
	}

	private static void setState(World world, int x, int y, int z, IBlockState state)
	{
		if (y < 0 || y > 255)
		{
			return;
		}
		Chunk chunk = world.getChunk(x >> 4, z >> 4);
		chunk.setBlockState(new BlockPos(x & 15, y, z & 15), state);
	}

	private static boolean isReplaceable(IBlockState state)
	{
		return ModTags.GEN_TERRAIN.contains(state.getBlock())
				|| SulphurFloorMix.isDepositBlock(state)
				|| state.getBlock() == ModBlocks.HYDROTHERMAL_VENT
				|| state.getBlock() == ModBlocks.VENT_BUBBLE_COLUMN
				|| state.getBlock() == ModBlocks.SULPHUR_CRYSTAL
				|| state.getMaterial().isReplaceable()
				|| state.getMaterial() == Material.PLANTS
				|| state.getMaterial() == Material.LEAVES;
	}

	private void placeBrimstone(World world, BlockPos pos, Random random)
	{
		IBlockState state = getBrimstone(world, pos);
		if (!state.getValue(BrimstoneBlock.ACTIVATED))
		{
			IBlockState mixed = SulphurFloorMix.pick(world, pos);
			if (mixed != null)
			{
				setState(world, pos.getX(), pos.getY(), pos.getZ(), mixed);
				return;
			}
		}
		setState(world, pos.getX(), pos.getY(), pos.getZ(), state);
		if (state.getValue(BrimstoneBlock.ACTIVATED))
		{
			makeShards(world, pos, random);
		}
	}

	private IBlockState getBrimstone(World world, BlockPos pos)
	{
		for (EnumFacing dir : BlockHelper.DIRECTIONS)
		{
			BlockPos side = pos.offset(dir);
			if (getState(world, side.getX(), side.getY(), side.getZ()).getBlock() == Blocks.WATER)
			{
				return ModBlocks.BRIMSTONE.getDefaultState().withProperty(BrimstoneBlock.ACTIVATED, true);
			}
		}
		return ModBlocks.BRIMSTONE.getDefaultState();
	}

	private void makeShards(World world, BlockPos pos, Random random)
	{
		for (EnumFacing dir : BlockHelper.DIRECTIONS)
		{
			BlockPos side = pos.offset(dir);
			if (random.nextInt(16) == 0 && getState(world, side.getX(), side.getY(), side.getZ()).getBlock() == Blocks.WATER)
			{
				IBlockState state = ModBlocks.SULPHUR_CRYSTAL.getDefaultState()
						.withProperty(SulphurCrystalBlock.FACING, dir)
						.withProperty(SulphurCrystalBlock.AGE, random.nextInt(3));
				setState(world, side.getX(), side.getY(), side.getZ(), state);
			}
		}
	}
}
