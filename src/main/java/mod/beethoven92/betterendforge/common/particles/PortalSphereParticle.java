package mod.beethoven92.betterendforge.common.particles;

import mod.beethoven92.betterendforge.common.util.AdvMathHelper;
import mod.beethoven92.betterendforge.common.util.ModMathHelper;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;

/** 对应 26.3 的 {@code PaticlePortalSphere}。 */
public class PortalSphereParticle extends EndParticle
{
	private int ticks;
	private double preVX;
	private double preVY;
	private double preVZ;
	private double nextVX;
	private double nextVY;
	private double nextVZ;

	public PortalSphereParticle(World world, double x, double y, double z)
	{
		super(world, x, y, z, ParticleSprites.PORTAL_SPHERE);
		this.particleMaxAge = ModMathHelper.randRange(20, 80, rand);
		this.particleScale = ModMathHelper.randRange(0.05F, 0.15F, rand);
		this.setRBGColorF(0xFE / 255F, 0xBB / 255F, 0xD5 / 255F);
		this.setFadeColor(0xBBFEE4);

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
		ticks++;
		if (ticks > 30)
		{
			preVX = nextVX;
			preVY = nextVY;
			preVZ = nextVZ;
			nextVX = rand.nextGaussian() * 0.02;
			nextVY = rand.nextGaussian() * 0.02;
			nextVZ = rand.nextGaussian() * 0.02;
			ticks = 0;
		}
		double delta = (double) ticks / 30.0;

		this.motionX = AdvMathHelper.lerp(delta, preVX, nextVX);
		this.motionY = AdvMathHelper.lerp(delta, preVY, nextVY);
		this.motionZ = AdvMathHelper.lerp(delta, preVZ, nextVZ);

		this.updateFadeColor();
		this.updateSprite();
		super.onUpdate();
	}
}
