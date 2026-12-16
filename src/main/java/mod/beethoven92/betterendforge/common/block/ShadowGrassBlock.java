package mod.beethoven92.betterendforge.common.block;

import java.util.Random;

import mod.beethoven92.betterendforge.common.particles.EndParticleType;
import mod.beethoven92.betterendforge.common.particles.EndParticles;
import net.minecraft.block.Block;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class ShadowGrassBlock extends Block {
	public ShadowGrassBlock() {
		super(Material.GRASS);
		this.setTickRandomly(true);
		setSoundType(SoundType.GROUND);
	}

	@Override
	public void randomDisplayTick(IBlockState stateIn, World worldIn, BlockPos pos, Random rand) {
		if (rand.nextInt(32) == 0) {
			EndParticles.spawn(EndParticleType.BLACK_SPORE, worldIn,
					(double) pos.getX() + rand.nextDouble(), (double) pos.getY() + 1.1D, (double) pos.getZ() + rand.nextDouble());
		}
	}
}
