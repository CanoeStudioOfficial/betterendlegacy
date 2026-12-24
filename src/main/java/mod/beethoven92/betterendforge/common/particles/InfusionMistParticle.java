package mod.beethoven92.betterendforge.common.particles;

import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

/**
 * Port of 26.3 {@code InfusionMistParticle}: heavy mist sinking from a ghost pedestal socket,
 * pooling and rolling outwards once it reaches the floor.
 */
@SideOnly(Side.CLIENT)
public class InfusionMistParticle extends EndParticle
{
	public static final int DEFAULT_RGB = 0xFFD98A;
	public static final int NORTH_RGB = 0xC79BFF;

	private static final double SINK_SPEED_MIN = 0.022D;
	private static final double SINK_SPEED_MAX = 0.048D;
	private static final double SWAY_STRENGTH = 0.0015D;
	private static final float SWAY_SPEED_MIN = 0.12F;
	private static final float SWAY_SPEED_MAX = 0.28F;
	private static final double MAX_FALL_DRIFT = 0.012D;
	private static final double GROUND_ACCELERATION = 0.0035D;
	private static final double MAX_GROUND_SPEED = 0.045D;
	private static final float GROUND_GROWTH = 1.025F;
	private static final float MAX_QUAD_SIZE = 0.42F;
	private static final float MAX_ALPHA = 0.85F;
	private static final int FADE_TICKS = 10;

	private final double driftX;
	private final double driftZ;
	private final double sinkSpeed;
	private final float swaySpeed;
	private final float swayPhase;
	private final float swayAxis;
	private double groundSpeed;
	private boolean landed;

	public InfusionMistParticle(World world, double x, double y, double z, double vx, double vy, double vz,
			ResourceLocation[] frames, int rgb)
	{
		super(world, x, y, z, frames);

		this.particleMaxAge = 50 + this.rand.nextInt(31);
		this.particleScale = 0.10F + this.rand.nextFloat() * 0.10F;
		this.sinkSpeed = SINK_SPEED_MIN + this.rand.nextDouble() * (SINK_SPEED_MAX - SINK_SPEED_MIN);
		this.swaySpeed = SWAY_SPEED_MIN + this.rand.nextFloat() * (SWAY_SPEED_MAX - SWAY_SPEED_MIN);
		this.swayPhase = this.rand.nextFloat() * (float) (Math.PI * 2.0D);
		this.swayAxis = this.rand.nextFloat() * (float) (Math.PI * 2.0D);
		this.motionX = vx;
		this.motionY = vy;
		this.motionZ = vz;
		this.particleRed = ((rgb >> 16) & 255) / 255F;
		this.particleGreen = ((rgb >> 8) & 255) / 255F;
		this.particleBlue = (rgb & 255) / 255F;
		this.particleAlpha = 0.0F;
		this.particleGravity = 0.0F;
		this.canCollide = true;

		double offsetX = x - Math.floor(x) - 0.5D;
		double offsetZ = z - Math.floor(z) - 0.5D;
		double length = Math.sqrt(offsetX * offsetX + offsetZ * offsetZ);
		if (length < 1.0E-4D)
		{
			float angle = this.rand.nextFloat() * (float) (Math.PI * 2.0D);
			this.driftX = MathHelper.cos(angle);
			this.driftZ = MathHelper.sin(angle);
		}
		else
		{
			this.driftX = offsetX / length;
			this.driftZ = offsetZ / length;
		}
	}

	@Override
	public void onUpdate()
	{
		if (!this.landed)
		{
			this.motionY = -this.sinkSpeed;
			float sway = MathHelper.sin(this.swayPhase + this.particleAge * this.swaySpeed) * (float) SWAY_STRENGTH;
			this.motionX = MathHelper.clamp(this.motionX + MathHelper.cos(this.swayAxis) * sway, -MAX_FALL_DRIFT, MAX_FALL_DRIFT);
			this.motionZ = MathHelper.clamp(this.motionZ + MathHelper.sin(this.swayAxis) * sway, -MAX_FALL_DRIFT, MAX_FALL_DRIFT);
		}

		if (this.particleAge < FADE_TICKS)
		{
			this.particleAlpha = MAX_ALPHA * this.particleAge / FADE_TICKS;
		}
		else if (this.particleAge >= this.particleMaxAge - FADE_TICKS)
		{
			this.particleAlpha = MAX_ALPHA * (this.particleMaxAge - this.particleAge) / FADE_TICKS;
		}
		else
		{
			this.particleAlpha = MAX_ALPHA;
		}

		super.onUpdate();

		if (this.onGround)
		{
			this.landed = true;
		}
		if (this.landed)
		{
			this.groundSpeed = Math.min(MAX_GROUND_SPEED, this.groundSpeed + GROUND_ACCELERATION);
			this.particleScale = Math.min(MAX_QUAD_SIZE, this.particleScale * GROUND_GROWTH);
			this.setPosition(this.posX + this.driftX * this.groundSpeed, this.posY, this.posZ + this.driftZ * this.groundSpeed);
		}
		this.updateSprite();
	}

	@Override
	public int getBrightnessForRender(float partialTick)
	{
		return 0xF000F0;
	}
}
