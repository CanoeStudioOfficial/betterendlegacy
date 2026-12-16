package mod.beethoven92.betterendforge.common.world.feature;

import mod.beethoven92.betterendforge.common.init.ModBlocks;
import mod.beethoven92.betterendforge.common.world.generator.OpenSimplexNoise;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.registry.ForgeRegistries;

public final class SulphurFloorMix
{
	private static final OpenSimplexNoise TYPE_NOISE = new OpenSimplexNoise(70021L);
	private static final OpenSimplexNoise CINNABAR_NOISE = new OpenSimplexNoise(70022L);
	public static final int MIN_DEPTH = 3;
	private static final double TYPE_SCALE = 0.11D;
	private static final double CINNABAR_SCALE = 0.14D;
	private static final double CINNABAR_THRESHOLD = 0.45D;
	private static final EnumFacing[] DIRECTIONS = EnumFacing.values();

	private SulphurFloorMix()
	{
	}

	private static Block sulfurBlock()
	{
		Block block = ForgeRegistries.BLOCKS.getValue(new net.minecraft.util.ResourceLocation("retrofuturegamedrops", "sulfur"));
		return block != null ? block : ModBlocks.SULPHURIC_ROCK.stone;
	}

	private static Block cinnabarBlock()
	{
		Block block = ForgeRegistries.BLOCKS.getValue(new net.minecraft.util.ResourceLocation("retrofuturegamedrops", "cinnabar"));
		return block != null ? block : ModBlocks.BRIMSTONE;
	}

	public static IBlockState pick(World world, BlockPos pos)
	{
		if (!isBuried(world, pos) || facesOpenSpace(world, pos))
		{
			return null;
		}
		IBlockState current = world.getBlockState(pos);
		if (current.getBlock() == Blocks.AIR || current.getBlock() == Blocks.FLOWING_WATER || current.getBlock() == Blocks.WATER)
		{
			return null;
		}
		return pickByNoise(pos.getX(), pos.getY(), pos.getZ());
	}

	public static IBlockState pickByNoise(int bx, int by, int bz)
	{
		double x = bx;
		double y = by;
		double z = bz;
		if (CINNABAR_NOISE.eval(x * CINNABAR_SCALE, y * CINNABAR_SCALE, z * CINNABAR_SCALE) > CINNABAR_THRESHOLD)
		{
			return cinnabarBlock().getDefaultState();
		}
		if (TYPE_NOISE.eval(x * TYPE_SCALE, y * TYPE_SCALE, z * TYPE_SCALE) > 0.0D)
		{
			return sulfurBlock().getDefaultState();
		}
		return null;
	}

	public static void apply(World world, BlockPos pos)
	{
		IBlockState state = pick(world, pos);
		if (state != null)
		{
			mod.beethoven92.betterendforge.common.util.BlockHelper.setWithoutUpdate(world, pos, state);
		}
	}

	public static boolean isBuried(World world, BlockPos pos)
	{
		BlockPos.MutableBlockPos above = new BlockPos.MutableBlockPos();
		for (int i = 1; i <= MIN_DEPTH; i++)
		{
			above.setPos(pos.getX(), pos.getY() + i, pos.getZ());
			if (world.getBlockState(above).getBlock() == Blocks.AIR)
			{
				return false;
			}
		}
		return true;
	}

	public static boolean isDepositBlock(IBlockState state)
	{
		Block block = state.getBlock();
		return block == sulfurBlock() || block == cinnabarBlock();
	}

	public static boolean facesOpenSpace(World world, BlockPos pos)
	{
		for (EnumFacing dir : DIRECTIONS)
		{
			BlockPos side = pos.offset(dir);
			if (world.getBlockState(side).getBlock() == Blocks.AIR)
			{
				return true;
			}
		}
		return false;
	}
}
