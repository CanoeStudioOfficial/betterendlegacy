package mod.beethoven92.betterendforge.common.particles;

import mod.beethoven92.betterendforge.common.util.AdvMathHelper;
import mod.beethoven92.betterendforge.common.util.ModMathHelper;
import net.minecraft.world.World;

/** 对应 26.3 的 {@code ParticleBlackSpore}（暗影草上方冒出的黑孢子）。 */
public class BlackSporeParticle extends EndParticle
{
	private double preVX;
	private double preVY;
	private double preVZ;
	private double nextVX;
	private double nextVY;
	private double nextVZ;

	public BlackSporeParticle(World world, double x, double y, double z)
	{
		super(world, x, y, z, ParticleSprites.BLACK_SPORE);
		this.particleMaxAge = ModMathHelper.randRange(30, 60, rand);
		this.particleScale = ModMathHelper.randRange(0.05F, 0.15F, rand);
		this.setRBGColorF(1, 1, 1);
		this.particleAlpha = 0;

		preVX = rand.nextGaussian() * 0.015;
		preVZ = rand.nextGaussian() * 0.015;

		nextVX = rand.nextGaussian() * 0.015;
		nextVY = rand.nextFloat() * 0.02 + 0.01;
		nextVZ = rand.nextGaussian() * 0.015;
	}

	@Override
	public void onUpdate()
	{
		int ticks = this.particleAge & 15;
		if (ticks == 0)
		{
			preVX = nextVX;
			preVY = nextVY;
			preVZ = nextVZ;
			nextVX = rand.nextGaussian() * 0.015;
			nextVY = rand.nextFloat() * 0.02 + 0.01;
			nextVZ = rand.nextGaussian() * 0.015;
		}
		double delta = (double) ticks / 15.0;

		if (this.particleAge <= 15)
		{
			this.particleAlpha = this.particleAge / 15F;
		}
		else if (this.particleAge >= this.particleMaxAge - 15)
		{
			this.particleAlpha = (this.particleMaxAge - this.particleAge) / 15F;
		}

		this.motionX = AdvMathHelper.lerp(delta, preVX, nextVX);
		this.motionY = AdvMathHelper.lerp(delta, preVY, nextVY);
		this.motionZ = AdvMathHelper.lerp(delta, preVZ, nextVZ);

		this.updateSprite();
		super.onUpdate();
	}
}
