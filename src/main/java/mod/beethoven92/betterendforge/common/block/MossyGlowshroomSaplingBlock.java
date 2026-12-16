package mod.beethoven92.betterendforge.common.block;

import mod.beethoven92.betterendforge.common.block.template.EndSaplingBlock;
import mod.beethoven92.betterendforge.common.init.ModBlocks;
import mod.beethoven92.betterendforge.common.init.ModFeatures;
import mod.beethoven92.betterendforge.common.world.feature.MossyGlowshroomFeature;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraft.world.gen.feature.WorldGenerator;

import java.util.Random;

public class MossyGlowshroomSaplingBlock extends EndSaplingBlock {

	public MossyGlowshroomSaplingBlock() {
		super(Material.PLANTS);
	}

	@Override
	public boolean canBlockStay(World worldIn, BlockPos pos, IBlockState state) {
		return MossyGlowshroomFeature.isValidSoil(worldIn.getBlockState(pos.down()));
	}

	@Override
	protected WorldGenerator getFeature() {
		return new MossyGlowshroomFeature(true);
	}

	@Override
	protected boolean growTree(World worldIn, java.util.Random rand, BlockPos pos) {
		return new MossyGlowshroomFeature(true).growFromSapling(worldIn, rand, pos);
	}
}
