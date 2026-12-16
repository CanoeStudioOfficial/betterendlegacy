package mod.beethoven92.betterendforge.common.particles;

import net.minecraft.client.particle.Particle;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;

/**
 * 使用方块图集（FX layer 1）的自定义粒子的公共部分：按存活时间在动画帧之间推进，
 * 以及 26.3 {@code SimpleAnimatedParticle#setFadeColor} 那样的颜色渐变。
 */
public abstract class EndParticle extends Particle
{
	private final ResourceLocation[] frames;
	private float fadeRed;
	private float fadeGreen;
	private float fadeBlue;
	private boolean fading;

	protected EndParticle(World world, double x, double y, double z, ResourceLocation[] frames)
	{
		super(world, x, y, z);
		this.frames = frames;
		this.motionX = 0;
		this.motionY = 0;
		this.motionZ = 0;
		this.canCollide = false;
		this.setSize(0.02F, 0.02F);
		this.updateSprite();
	}

	@Override
	public int getFXLayer()
	{
		return 1;
	}

	/** 颜色在存活期内逐渐向 rgb 靠拢，对应 26.3 的 setFadeColor。 */
	protected void setFadeColor(int rgb)
	{
		this.fadeRed = ((rgb >> 16) & 255) / 255F;
		this.fadeGreen = ((rgb >> 8) & 255) / 255F;
		this.fadeBlue = (rgb & 255) / 255F;
		this.fading = true;
	}

	protected void updateSprite()
	{
		int frame = 0;
		if (frames.length > 1)
		{
			frame = Math.min(frames.length - 1, this.particleAge * frames.length / Math.max(1, this.particleMaxAge));
		}
		TextureAtlasSprite sprite = ParticleSprites.get(frames[frame]);
		if (sprite != null)
		{
			this.setParticleTexture(sprite);
		}
	}

	protected void updateFadeColor()
	{
		if (!fading)
		{
			return;
		}
		this.particleRed += (this.fadeRed - this.particleRed) * 0.2F;
		this.particleGreen += (this.fadeGreen - this.particleGreen) * 0.2F;
		this.particleBlue += (this.fadeBlue - this.particleBlue) * 0.2F;
	}
}
