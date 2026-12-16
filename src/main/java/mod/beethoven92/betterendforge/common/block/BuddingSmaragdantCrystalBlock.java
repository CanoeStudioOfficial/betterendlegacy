package mod.beethoven92.betterendforge.common.block;

import java.util.Random;

import com.canoestudio.retrofuturecore.waterlog.Waterlogging;

import mod.beethoven92.betterendforge.common.block.template.AttachedBlock;
import mod.beethoven92.betterendforge.common.init.ModBlocks;
import mod.beethoven92.betterendforge.common.util.BlockHelper;
import net.minecraft.block.BlockRotatedPillar;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/**
 * 对应 26.3 的 {@code BuddingSmaragdantCrystalBlock}：像原版紫水晶母岩一样在随机面上长出晶簇，
 * 自己不掉落任何物品。
 */
public class BuddingSmaragdantCrystalBlock extends BlockRotatedPillar
{
	public BuddingSmaragdantCrystalBlock()
	{
		super(Material.ROCK);
		this.setTickRandomly(true);
	}

	@Override
	public void updateTick(World worldIn, BlockPos pos, IBlockState state, Random rand)
	{
		if (rand.nextInt(20) != 0)
		{
			return;
		}
		EnumFacing dir = BlockHelper.randomDirection(rand);
		BlockPos side = pos.offset(dir);
		if (!canShardGrowAt(worldIn, side))
		{
			return;
		}
		IBlockState shard = ModBlocks.SMARAGDANT_CRYSTAL_SHARD.getDefaultState()
				.withProperty(AttachedBlock.FACING, dir);
		Waterlogging.placeKeepingWater(worldIn, side, shard, 3);
	}

	/** 空气，或水源（和 26.3 的 {@code canShardGrowAtState} 一致）。 */
	public static boolean canShardGrowAt(World world, BlockPos pos)
	{
		IBlockState state = world.getBlockState(pos);
		if (state.getBlock() == Blocks.WATER)
		{
			return state.getValue(net.minecraft.block.BlockLiquid.LEVEL) == 0;
		}
		return state.getBlock().isAir(state, world, pos);
	}
}
