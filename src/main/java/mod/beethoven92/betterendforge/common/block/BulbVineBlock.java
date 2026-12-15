package mod.beethoven92.betterendforge.common.block;

import mod.beethoven92.betterendforge.common.block.BlockProperties.TripleShape;
import mod.beethoven92.betterendforge.common.block.template.EndVineBlock;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class BulbVineBlock extends EndVineBlock
{
	public BulbVineBlock()
	{
		super(Material.PLANTS);
	}

	/**
	 * 只有最下面一节可以只靠上方的支撑存在，其余各节必须挂在另一节 bulb_vine 下面。
	 * 对应 26.3 的 canSurvive；这段逻辑原来被注释掉，导致藤蔓可以悬空。
	 * 放置时该位置还是空气（getBlock() != this），按上方支撑判定，避免所有非底部藤蔓都放不下来。
	 */
	@Override
	public boolean canPlaceBlockAt(World worldIn, BlockPos pos)
	{
		boolean canPlace = super.canPlaceBlockAt(worldIn, pos);
		IBlockState state = worldIn.getBlockState(pos);
		if (state.getBlock() != this)
		{
			return canPlace;
		}
		return state.getValue(SHAPE) == TripleShape.BOTTOM ? canPlace : canPlace && worldIn.getBlockState(pos.down()).getBlock() == this;
	}

}
