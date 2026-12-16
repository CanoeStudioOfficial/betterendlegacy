package mod.beethoven92.betterendforge.common.util;

import java.util.ArrayList;
import java.util.List;

import com.canoestudio.retrofuturecore.waterlog.Waterlogging;

import net.minecraft.block.state.IBlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/**
 * 对应 BetterEnd 26.3 的 GrowthPlacer：多格植物生长时先静默放置所有方块，
 * 全部放完后再统一通知邻居。避免放置到一半时触发 neighborChanged 校验，
 * 把还没长完的植物判定为非法而破坏，留下半成品。
 */
public final class GrowthPlacer {
	private final World world;
	private final List<BlockPos> placed = new ArrayList<>();

	public GrowthPlacer(World world) {
		this.world = world;
	}

	public void set(BlockPos pos, IBlockState state) {
		// 直接调用 RetroFutureCore 含水 API：放置方块时保留该位置原有的水（水下植物/种子生长）
		// flag 2: 同步客户端，但不触发邻接方块更新/物理校验
		Waterlogging.placeKeepingWater(world, pos, state, 2);
		placed.add(pos.toImmutable());
	}

	public void notifyNeighbours() {
		for (BlockPos pos : placed) {
			IBlockState state = world.getBlockState(pos);
			world.notifyNeighborsRespectDebug(pos, state.getBlock(), true);
		}
		placed.clear();
	}
}
