package mod.beethoven92.betterendforge.common.particles;

import mod.beethoven92.betterendforge.common.util.ModMathHelper;
import net.minecraft.world.World;

/** 对应 26.3 的 {@code ParticleJungleSpore}。 */
public class JungleSporeParticle extends EndParticle
{
	public JungleSporeParticle(World world, double x, double y, double z)
	{
		super(world, x, y, z, ParticleSprites.JUNGLE_SPORE);
		this.particleMaxAge = ModMathHelper.randRange(150, 300, rand);
		this.particleScale = ModMathHelper.randRange(0.05F, 0.15F, rand);
		this.setFadeColor(15916745);
		this.particleAlpha = 0;
	}

	@Override
	public void onUpdate()
	{
		super.onUpdate();

		int ticks = this.particleAge % 30;
		if (ticks == 0)
		{
			this.motionX = rand.nextGaussian() * 0.02;
			this.motionY = rand.nextFloat() * 0.02 + 0.02;
			this.motionZ = rand.nextGaussian() * 0.02;
		}

		if (this.particleAge <= 30)
		{
			this.particleAlpha = ticks / 30F;
		}
		else if (this.particleAge >= this.particleMaxAge)
		{
			this.particleAlpha = 0;
		}
		else if (this.particleAge >= this.particleMaxAge - 30)
		{
			this.particleAlpha = (this.particleMaxAge - this.particleAge) / 30F;
		}
		else
		{
			this.particleAlpha = 1;
		}

		this.motionY -= 0.001F;
		this.motionX *= 0.99F;
		this.motionZ *= 0.99F;

		this.updateSprite();
	}
}
