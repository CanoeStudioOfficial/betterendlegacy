package mod.beethoven92.betterendforge.common.particles;

import mod.beethoven92.betterendforge.common.util.AdvMathHelper;
import mod.beethoven92.betterendforge.common.util.ModMathHelper;
import net.minecraft.world.World;

/** 对应 26.3 的 {@code FireflyParticle}。 */
public class FireflyParticle extends EndParticle
{
	private double preVX;
	private double preVY;
	private double preVZ;
	private double nextVX;
	private double nextVY;
	private double nextVZ;

	public FireflyParticle(World world, double x, double y, double z)
	{
		super(world, x, y, z, ParticleSprites.FIREFLY);
		this.particleMaxAge = ModMathHelper.randRange(150, 300, rand);
		this.particleScale = ModMathHelper.randRange(0.05F, 0.15F, rand);
		this.setFadeColor(15916745);
		this.particleAlpha = 0;

		preVX = rand.nextGaussian() * 0.02;
		preVY = rand.nextGaussian() * 0.02;
		preVZ = rand.nextGaussian() * 0.02;

		nextVX = rand.nextGaussian() * 0.02;
		nextVY = rand.nextGaussian() * 0.02;
		nextVZ = rand.nextGaussian() * 0.02;
	}

	@Override
	public void onUpdate()
	{
		int ticks = this.particleAge & 31;
		if (ticks == 0)
		{
			preVX = nextVX;
			preVY = nextVY;
			preVZ = nextVZ;
			nextVX = rand.nextGaussian() * 0.02;
			nextVY = rand.nextGaussian() * 0.02;
			nextVZ = rand.nextGaussian() * 0.02;
		}
		double delta = (double) ticks / 31.0;

		this.motionX = AdvMathHelper.lerp(delta, preVX, nextVX);
		this.motionY = AdvMathHelper.lerp(delta, preVY, nextVY);
		this.motionZ = AdvMathHelper.lerp(delta, preVZ, nextVZ);

		if (this.particleAge <= 60)
		{
			this.particleAlpha = this.particleAge / 60F;
		}
		else if (this.particleAge > this.particleMaxAge - 60)
		{
			this.particleAlpha = (this.particleMaxAge - this.particleAge) / 60F;
		}

		this.updateSprite();
		super.onUpdate();
	}
}
