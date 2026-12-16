package mod.beethoven92.betterendforge.common.world.feature;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

import com.canoestudio.retrofuturecore.waterlog.Waterlogging;

import mod.beethoven92.betterendforge.common.block.CrystalMossCoverBlock;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.gen.feature.WorldGenerator;

/**
 * 对应 26.3 的 {@code MultifaceGrowthFeature} 配置：
 * {@code MultifaceGrowthFeature(CRYSTAL_MOSS_COVER, 8, true, true, true, 0.75f, CRYSTAL_MOSS, END_STONE)}。
 * <ul>
 *   <li>searchRange=8：以随机原点为中心的 17x17x17 立方体里找空气/水作为候选放置点；</li>
 *   <li>canPlaceOnFloor/Ceiling/Walls=true：六个方向都可附着；</li>
 *   <li>spreadChance=0.75：放下一块后按 75% 概率立刻从它再扩散一次；</li>
 *   <li>支撑方块只能是 crystal_moss 或 end_stone，且该面要是实心面。</li>
 * </ul>
 * 1.12 的 DecoratedFeature 传进来的 pos 只有 x/z 是随机的，y 固定为 0，所以这里自己挑随机高度作为原点，
 * 和 26.3 的 onEveryLayer 一样让覆盖层能出现在山体表面/悬崖/洞穴等各个高度。
 */
public class CrystalMossCoverFeature extends WorldGenerator
{
	private static final int MAX_PLACEMENTS = 3;

	private final CrystalMossCoverBlock cover;
	private final int searchRange;
	private final boolean canPlaceOnFloor;
	private final boolean canPlaceOnCeiling;
	private final boolean canPlaceOnWalls;
	private final float spreadChance;
	private final List<Block> supportBlocks = new ArrayList<>();

	public CrystalMossCoverFeature(Block cover, int searchRange, boolean canPlaceOnFloor, boolean canPlaceOnCeiling, boolean canPlaceOnWalls, float spreadChance, Block... supportBlocks)
	{
		this.cover = (CrystalMossCoverBlock) cover;
		this.searchRange = searchRange;
		this.canPlaceOnFloor = canPlaceOnFloor;
		this.canPlaceOnCeiling = canPlaceOnCeiling;
		this.canPlaceOnWalls = canPlaceOnWalls;
		this.spreadChance = spreadChance;
		for (Block block : supportBlocks)
		{
			this.supportBlocks.add(block);
		}
	}

	private boolean isDirectionAllowed(EnumFacing face)
	{
		if (face == EnumFacing.DOWN)
		{
			return canPlaceOnFloor;
		}
		if (face == EnumFacing.UP)
		{
			return canPlaceOnCeiling;
		}
		return canPlaceOnWalls;
	}

	private boolean canAttach(World world, BlockPos pos, EnumFacing face)
	{
		if (!isDirectionAllowed(face))
		{
			return false;
		}
		BlockPos supportPos = pos.offset(face);
		IBlockState support = world.getBlockState(supportPos);
		return supportBlocks.contains(support.getBlock()) && support.isSideSolid(world, supportPos, face.getOpposite());
	}

	private EnumFacing pickFace(World world, BlockPos pos, Random random)
	{
		List<EnumFacing> faces = new ArrayList<>();
		for (EnumFacing face : EnumFacing.values())
		{
			if (canAttach(world, pos, face))
			{
				faces.add(face);
			}
		}
		if (faces.isEmpty())
		{
			return null;
		}
		return faces.get(random.nextInt(faces.size()));
	}

	@Override
	public boolean generate(World world, Random random, BlockPos pos)
	{
		int maxY = world.getActualHeight();
		BlockPos origin = new BlockPos(pos.getX(), random.nextInt(Math.max(1, maxY)), pos.getZ());
		if (!CrystalMossCoverBlock.isAirOrWater(world.getBlockState(origin)))
		{
			return false;
		}
		List<BlockPos> candidates = new ArrayList<>();
		int minY = Math.max(0, origin.getY() - searchRange);
		int maxScanY = Math.min(maxY - 1, origin.getY() + searchRange);
		for (int x = origin.getX() - searchRange; x <= origin.getX() + searchRange; x++)
		{
			for (int y = minY; y <= maxScanY; y++)
			{
				for (int z = origin.getZ() - searchRange; z <= origin.getZ() + searchRange; z++)
				{
					BlockPos candidate = new BlockPos(x, y, z);
					if (!world.isBlockLoaded(candidate) || !CrystalMossCoverBlock.isAirOrWater(world.getBlockState(candidate)))
					{
						continue;
					}
					if (pickFace(world, candidate, random) != null)
					{
						candidates.add(candidate);
					}
				}
			}
		}
		if (candidates.isEmpty())
		{
			return false;
		}
		Collections.shuffle(candidates, random);
		int placed = 0;
		for (BlockPos candidate : candidates)
		{
			if (placed >= MAX_PLACEMENTS)
			{
				break;
			}
			if (!CrystalMossCoverBlock.isAirOrWater(world.getBlockState(candidate)))
			{
				continue;
			}
			EnumFacing face = pickFace(world, candidate, random);
			if (face == null)
			{
				continue;
			}
			IBlockState state = cover.getDefaultState().withProperty(CrystalMossCoverBlock.getFaceProperty(face), true);
			Waterlogging.placeKeepingWater(world, candidate, state, 3);
			placed++;
			if (random.nextFloat() < spreadChance)
			{
				cover.spreadOnce(world, candidate, state, random);
			}
		}
		return placed > 0;
	}
}
