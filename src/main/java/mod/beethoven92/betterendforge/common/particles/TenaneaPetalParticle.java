package mod.beethoven92.betterendforge.common.particles;

import mod.beethoven92.betterendforge.common.block.TenaneaFlowersBlock;
import mod.beethoven92.betterendforge.common.util.AdvMathHelper;
import mod.beethoven92.betterendforge.common.util.ModMathHelper;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** 对应 26.3 的 {@code ParticleTenaneaPetal}，颜色取自所在花朵方块。 */
public class TenaneaPetalParticle extends EndParticle
{
	private double preVX;
	private double preVY;
	private double preVZ;
	private double nextVX;
	private double nextVY;
	private double nextVZ;

	public TenaneaPetalParticle(World world, double x, double y, double z)
	{
		super(world, x, y, z, ParticleSprites.TENANEA_PETAL);

		int color = TenaneaFlowersBlock.getBlockColor(new BlockPos(x, y, z));
		this.particleRed = ((color >> 16) & 255) / 255F;
		this.particleGreen = ((color >> 8) & 255) / 255F;
		this.particleBlue = (color & 255) / 255F;

		this.particleMaxAge = ModMathHelper.randRange(120, 200, rand);
		this.particleScale = ModMathHelper.randRange(0.05F, 0.15F, rand);
		this.particleAlpha = 0;

		nextVX = rand.nextGaussian() * 0.02;
		nextVY = -rand.nextDouble() * 0.02 - 0.02;
		nextVZ = rand.nextGaussian() * 0.02;
	}

	@Override
	public int getBrightnessForRender(float partialTick)
	{
		return 15728880;
	}

	@Override
	public void onUpdate()
	{
		int ticks = this.particleAge & 63;
		if (ticks == 0)
		{
			preVX = nextVX;
			preVY = nextVY;
			preVZ = nextVZ;
			nextVX = rand.nextGaussian() * 0.02;
			nextVY = -rand.nextDouble() * 0.02 - 0.02;
			nextVZ = rand.nextGaussian() * 0.02;
		}

		double delta = (double) ticks / 63.0;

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
