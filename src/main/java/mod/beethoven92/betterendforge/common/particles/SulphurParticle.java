package mod.beethoven92.betterendforge.common.particles;

import mod.beethoven92.betterendforge.common.util.AdvMathHelper;
import mod.beethoven92.betterendforge.common.util.ModMathHelper;
import net.minecraft.world.World;

/** 对应 26.3 的 {@code ParticleSulphur}。 */
public class SulphurParticle extends EndParticle
{
	private int ticks;
	private double preVX;
	private double preVY;
	private double preVZ;
	private double nextVX;
	private double nextVY;
	private double nextVZ;

	public SulphurParticle(World world, double x, double y, double z)
	{
		super(world, x, y, z, ParticleSprites.SULPHUR);
		this.particleMaxAge = ModMathHelper.randRange(150, 300, rand);
		this.particleScale = ModMathHelper.randRange(0.05F, 0.15F, rand);
		this.setRBGColorF(1, 1, 1);
		this.particleAlpha = 0;

		preVX = rand.nextGaussian() * 0.015;
		preVY = rand.nextGaussian() * 0.015;
		preVZ = rand.nextGaussian() * 0.015;

		nextVX = rand.nextGaussian() * 0.015;
		nextVY = rand.nextGaussian() * 0.015;
		nextVZ = rand.nextGaussian() * 0.015;
	}

	@Override
	public void onUpdate()
	{
		ticks++;
		if (ticks > 200)
		{
			preVX = nextVX;
			preVY = nextVY;
			preVZ = nextVZ;
			nextVX = rand.nextGaussian() * 0.015;
			nextVY = rand.nextGaussian() * 0.015;
			nextVZ = rand.nextGaussian() * 0.015;
			if (rand.nextInt(4) == 0)
			{
				nextVY = Math.abs(nextVY);
			}
			ticks = 0;
		}
		double delta = (double) ticks / 200.0;

		if (this.particleAge <= 40)
		{
			this.particleAlpha = this.particleAge / 40F;
		}
		else if (this.particleAge >= this.particleMaxAge - 40)
		{
			this.particleAlpha = (this.particleMaxAge - this.particleAge) / 40F;
		}

		this.motionX = AdvMathHelper.lerp(delta, preVX, nextVX);
		this.motionY = AdvMathHelper.lerp(delta, preVY, nextVY);
		this.motionZ = AdvMathHelper.lerp(delta, preVZ, nextVZ);

		this.updateSprite();
		super.onUpdate();
	}
}
