package mod.beethoven92.betterendforge.common.particles;

import net.minecraft.client.particle.Particle;
import net.minecraft.world.World;

/**
 * 对应 26.3 的 {@code InfusionParticle}。26.3 的 infusion.json 用的是原版 spell 帧，
 * 1.12 里对应索引 128 + (7 - age * 8 / maxAge)。
 */
public class InfusionParticle extends Particle
{
	public InfusionParticle(World world, double x, double y, double z, double velocityX, double velocityY,
			double velocityZ, float[] palette)
	{
		super(world, x, y, z, 0.0, 0.0, 0.0);
		this.setRBGColorF(palette[0], palette[1], palette[2]);
		this.particleAlpha = palette[3];
		this.motionX = velocityX * 0.1D;
		this.motionY = velocityY * 0.1D;
		this.motionZ = velocityZ * 0.1D;
		this.particleMaxAge = (int) (3.0F / (this.rand.nextFloat() * 0.9F + 0.1F));
		this.particleScale *= 0.9F;
	}

	@Override
	public void onUpdate()
	{
		this.prevPosX = this.posX;
		this.prevPosY = this.posY;
		this.prevPosZ = this.posZ;
		if (this.particleAge++ >= this.particleMaxAge)
		{
			this.setExpired();
		}
		else
		{
			this.setParticleTextureIndex(128 + (7 - this.particleAge * 8 / Math.max(1, this.particleMaxAge)));
			double velocityX = 2.0D * this.motionX * this.rand.nextDouble();
			double velocityY = 3.0D * this.motionY * this.rand.nextDouble();
			double velocityZ = 2.0D * this.motionZ * this.rand.nextDouble();
			this.move(velocityX, velocityY, velocityZ);
		}
	}
}
