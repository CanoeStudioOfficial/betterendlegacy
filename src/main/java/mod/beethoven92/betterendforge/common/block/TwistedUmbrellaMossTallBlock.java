package mod.beethoven92.betterendforge.common.block;

import mod.beethoven92.betterendforge.common.block.template.DoublePlantBlock;
import mod.beethoven92.betterendforge.common.init.ModBlocks;
import net.minecraft.block.Block;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import javax.annotation.Nullable;
import java.util.Random;

public class TwistedUmbrellaMossTallBlock extends DoublePlantBlock {

	public TwistedUmbrellaMossTallBlock() {
		super(Material.PLANTS);
		this.setSoundType(SoundType.PLANT);
		this.setHardness(0.0F);
		this.setResistance(0.0F);
	}

	@Override
	protected boolean isTerrain(IBlockState state) {
		Block block = state.getBlock();
		return block == ModBlocks.END_MOSS
				|| block == ModBlocks.END_MYCELIUM
				|| block == ModBlocks.JUNGLE_MOSS
				|| block == ModBlocks.SANGNUM
				|| block == ModBlocks.PALLIDIUM_FULL
				|| block == ModBlocks.PALLIDIUM_HEAVY
				|| block == ModBlocks.PALLIDIUM_THIN
				|| block == ModBlocks.PALLIDIUM_TINY;
	}

	@Override
	protected boolean canSustainBush(IBlockState state) {
		return isTerrain(state);
	}

	/**
	 * 与 26.3 的战利品表一致：直接掉落 2 个扭曲高伞苔。
	 */
	@Override
	public int quantityDropped(Random random)
	{
		return 2;
	}
}
