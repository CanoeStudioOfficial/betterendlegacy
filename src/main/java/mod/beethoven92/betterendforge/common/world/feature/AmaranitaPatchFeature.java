package mod.beethoven92.betterendforge.common.world.feature;

import java.util.Random;

import mod.beethoven92.betterendforge.common.block.template.AttachedBlock;
import mod.beethoven92.betterendforge.common.init.ModBlocks;
import mod.beethoven92.betterendforge.common.util.BlockHelper;
import mod.beethoven92.betterendforge.common.util.FeatureHelper;
import mod.beethoven92.betterendforge.common.util.ModMathHelper;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.gen.feature.WorldGenerator;

/**
 * 对应 26.3 的 AmaranitaPatchFeature：花岛上的小型紫晶菇群落。
 */
public class AmaranitaPatchFeature extends WorldGenerator
{
	private static final int MIN_COUNT = 4;
	private static final int MAX_COUNT = 8;
	private static final int PATCH_RADIUS = 4;

	@Override
	public boolean generate(World world, Random random, BlockPos origin)
	{
		BlockPos surfaceOrigin = FeatureHelper.getPosOnSurfaceWG(world, origin);
		if (surfaceOrigin.getY() < 5)
		{
			return false;
		}
		if (!isGround(world.getBlockState(surfaceOrigin.down())))
		{
			return false;
		}

		int count = ModMathHelper.randRange(MIN_COUNT, MAX_COUNT, random);
		boolean placedAny = false;
		for (int i = 0; i < count; i++)
		{
			int ox = ModMathHelper.randRange(-PATCH_RADIUS, PATCH_RADIUS, random);
			int oz = ModMathHelper.randRange(-PATCH_RADIUS, PATCH_RADIUS, random);
			if (ox * ox + oz * oz > PATCH_RADIUS * PATCH_RADIUS)
			{
				continue;
			}

			BlockPos surface = FeatureHelper.getPosOnSurfaceWG(world, origin.add(ox, 0, oz));
			if (surface.getY() < 5 || !isGround(world.getBlockState(surface.down())))
			{
				continue;
			}
			if (!world.getBlockState(surface).getMaterial().isReplaceable())
			{
				continue;
			}

			int height = ModMathHelper.randRange(2, 6, random);
			if (growMushroom(world, surface, height, random))
			{
				placedAny = true;
			}
		}
		return placedAny;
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

	private static boolean growMushroom(World world, BlockPos base, int height, Random random)
	{
		BlockPos.MutableBlockPos mut = new BlockPos.MutableBlockPos();

		// 茎柱必须全部可替换，避免留下半截蘑菇。
		for (int y = 0; y < height + 1; y++)
		{
			mut.setPos(base.getX(), base.getY() + y, base.getZ());
			if (!world.getBlockState(mut).getMaterial().isReplaceable())
			{
				return false;
			}
		}

		for (int y = 0; y < height; y++)
		{
			mut.setPos(base.getX(), base.getY() + y, base.getZ());
			IBlockState stem = (y == 0 || y == height - 1)
					? ModBlocks.AMARANITA_HYPHAE.getDefaultState()
					: ModBlocks.AMARANITA_STEM.getDefaultState();
			BlockHelper.setWithoutUpdate(world, mut, stem);
		}

		BlockPos cap = base.up(height);

		boolean glowing = random.nextInt(3) == 0;
		EnumFacing lanternSide = BlockHelper.HORIZONTAL_DIRECTIONS[random.nextInt(4)];
		for (EnumFacing dir : BlockHelper.HORIZONTAL_DIRECTIONS)
		{
			mut.setPos(cap.getX() + dir.getXOffset(), cap.getY() - 1, cap.getZ() + dir.getZOffset());
			if (!world.getBlockState(mut).getMaterial().isReplaceable())
			{
				continue;
			}
			if (glowing && dir == lanternSide)
			{
				BlockHelper.setWithoutUpdate(world, mut, ModBlocks.AMARANITA_LANTERN.getDefaultState());
				mut.setY(mut.getY() - 1);
				if (world.getBlockState(mut).getMaterial().isReplaceable())
				{
					BlockHelper.setWithoutUpdate(world, mut,
							ModBlocks.AMARANITA_FUR.getDefaultState().withProperty(AttachedBlock.FACING, EnumFacing.DOWN));
				}
			}
			else
			{
				BlockHelper.setWithoutUpdate(world, mut, ModBlocks.AMARANITA_HYMENOPHORE.getDefaultState());
			}
		}

		for (int dx = -1; dx <= 1; dx++)
		{
			for (int dz = -1; dz <= 1; dz++)
			{
				mut.setPos(cap.getX() + dx, cap.getY(), cap.getZ() + dz);
				if (world.getBlockState(mut).getMaterial().isReplaceable())
				{
					BlockHelper.setWithoutUpdate(world, mut, ModBlocks.AMARANITA_CAP.getDefaultState());
				}
			}
		}
		for (EnumFacing dir : BlockHelper.HORIZONTAL_DIRECTIONS)
		{
			mut.setPos(cap.getX() + dir.getXOffset(), cap.getY() + 1, cap.getZ() + dir.getZOffset());
			if (world.getBlockState(mut).getMaterial().isReplaceable())
			{
				BlockHelper.setWithoutUpdate(world, mut, ModBlocks.AMARANITA_CAP.getDefaultState());
			}
		}
		mut.setPos(cap.getX(), cap.getY() + 1, cap.getZ());
		if (world.getBlockState(mut).getMaterial().isReplaceable())
		{
			BlockHelper.setWithoutUpdate(world, mut, ModBlocks.AMARANITA_CAP.getDefaultState());
		}

		return true;
	}
}
