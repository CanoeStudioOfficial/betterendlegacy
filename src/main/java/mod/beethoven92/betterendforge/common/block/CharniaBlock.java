package mod.beethoven92.betterendforge.common.block;

import mod.beethoven92.betterendforge.common.block.template.UnderwaterPlantBlock;
import com.canoestudio.retrofuturecore.waterlog.Waterlogging;
import net.minecraft.block.Block;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import javax.annotation.Nullable;
import java.util.Random;

public class CharniaBlock extends UnderwaterPlantBlock {

	public CharniaBlock() {
		super(Material.PLANTS);
		this.setTickRandomly(true);
	}

	@Override
	protected boolean isTerrain(IBlockState state) {
		return state.getMaterial().isSolid();
	}

	@Override
	public boolean canBlockStay(World worldIn, BlockPos pos, IBlockState state) {
		return this.isTerrain(worldIn.getBlockState(pos.down()))
				&& Waterlogging.hasWater(worldIn, pos);
	}

	@Override
	public boolean canPlaceBlockAt(World worldIn, BlockPos pos) {
		return this.canBlockStay(worldIn, pos, worldIn.getBlockState(pos));
	}

	@Override
	public SoundType getSoundType(IBlockState state, World world, BlockPos pos, @Nullable Entity entity) {
		return SoundType.PLANT;
	}
}
