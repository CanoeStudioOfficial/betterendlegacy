package mod.beethoven92.betterendforge.common.integration;

import com.canoestudio.retrofuturecore.waterlog.Waterlogging;

import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;

/**
 * 含水方块统一走 RetroFutureCore（它是本模组的硬依赖）。装不装 Fluidlogged API 由它自己切换后端，
 * 这里只负责"这个位置有没有水"的查询。
 * <p>
 * 因为水不再一定以原版水方块的形式留在原地，Better End 自己的方块不能再用
 * {@code world.getBlockState(pos).getMaterial() == Material.WATER} 判断"我这里有没有水"。
 */
public final class WaterlogCompat
{
	private WaterlogCompat()
	{
	}

	public static boolean hasWater(IBlockAccess world, BlockPos pos)
	{
		return Waterlogging.hasWater(world, pos);
	}

	/** 水源（而不是流动的水），对应 26.3 的 {@code getFluidState(...).isSource()}。 */
	public static boolean hasWaterSource(IBlockAccess world, BlockPos pos)
	{
		return Waterlogging.hasWaterSource(world, pos);
	}
}
