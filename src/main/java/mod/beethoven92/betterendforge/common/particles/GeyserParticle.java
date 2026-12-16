package mod.beethoven92.betterendforge.common.particles;

import mod.beethoven92.betterendforge.common.util.ModMathHelper;
import net.minecraft.client.particle.Particle;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/**
 * 对应 26.3 的 {@code ParticleGeyser}。26.3 用的是原版 big_smoke 帧序列，
 * 1.12 的原版粒子图集里就是索引 7→0 的烟雾动画，所以走 FX layer 0。
 */
public class GeyserParticle extends Particle
{
	private final BlockPos.MutableBlockPos mut = new BlockPos.MutableBlockPos();
	private boolean changeDir;
	private boolean check = true;

	public GeyserParticle(World world, double x, double y, double z)
	{
		super(world, x, y, z);
		this.particleMaxAge = ModMathHelper.randRange(400, 800, rand);
		this.particleScale = ModMathHelper.randRange(0.5F, 1.0F, rand);
		this.canCollide = false;
		this.prevPosY = y - 0.125;
	}

	@Override
	public void onUpdate()
	{
		if (this.prevPosY == this.posY || this.particleAge > this.particleMaxAge)
		{
			this.setExpired();
		}
		else
		{
			if (this.particleAge >= this.particleMaxAge - 200)
			{
				this.particleAlpha = (this.particleMaxAge - this.particleAge) / 200F;
			}

			this.particleScale += 0.005F;
			this.motionY = 0.125;

			if (changeDir)
			{
				changeDir = false;
				check = false;
				this.motionX += ModMathHelper.randRange(-0.2, 0.2, rand);
				this.motionZ += ModMathHelper.randRange(-0.2, 0.2, rand);
			}
			else if (check)
			{
				changeDir = world.getBlockState(mut.setPos(posX, posY, posZ)).getMaterial().isLiquid();
				this.motionX = 0;
				this.motionZ = 0;
			}
		}
		this.setParticleTextureIndex(7 - this.particleAge * 8 / Math.max(1, this.particleMaxAge));
		super.onUpdate();
	}
}
