package mod.beethoven92.betterendforge.common.block.template;

import mod.beethoven92.betterendforge.BetterEnd;
import net.minecraft.block.BlockAnvil;
import net.minecraft.block.properties.PropertyInteger;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class EndAnvilBlock extends BlockAnvil {

	protected final int level;

	public EndAnvilBlock(int level) {
		super();
		this.level = level;
	}

	public int getLevel() {
		return level;
	}

	@Override
	public boolean onBlockActivated(World worldIn, BlockPos pos, IBlockState state, EntityPlayer player, EnumHand hand, EnumFacing facing, float hitX, float hitY, float hitZ) {
        if (!worldIn.isRemote) {
            player.openGui(BetterEnd.instance, 1, worldIn, pos.getX(), pos.getY(), pos.getZ());
        }
        return true;
    }

	@Override
	public void onEndFalling(World worldIn, BlockPos pos, IBlockState fallingState, IBlockState hitState) {
		PropertyInteger destruction = BlockAnvil.DAMAGE;
		int destructionLevel = fallingState.getValue(destruction);
		try {
			IBlockState state = fallingState.withProperty(destruction, destructionLevel + 1);
			worldIn.setBlockState(pos, state);
		} catch (Exception ex) {
			worldIn.setBlockState(pos, Blocks.END_STONE.getDefaultState());
		}
	}
}
