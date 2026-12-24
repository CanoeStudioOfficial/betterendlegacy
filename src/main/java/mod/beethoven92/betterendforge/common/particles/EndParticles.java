package mod.beethoven92.betterendforge.common.particles;

import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.Particle;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

/**
 * 1.12 没有服务端 → 客户端同步自定义粒子的通道，所以这些粒子只在客户端生成：
 * 服务端逻辑要么走 {@code randomDisplayTick}，要么自己发包（热泉口用前者）。
 */
@SideOnly(Side.CLIENT)
public final class EndParticles
{
	private EndParticles()
	{
	}

	public static void spawn(EndParticleType type, World world, double x, double y, double z)
	{
		spawn(type, world, x, y, z, 0.0D, 0.0D, 0.0D);
	}

	public static void spawn(EndParticleType type, World world, double x, double y, double z, double vx, double vy, double vz)
	{
		if (world == null || !world.isRemote)
		{
			return;
		}
		Particle particle = create(type, world, x, y, z, vx, vy, vz);
		if (particle != null)
		{
			Minecraft.getMinecraft().effectRenderer.addEffect(particle);
		}
	}

	public static void infusionMist(World world, double x, double y, double z, double vx, double vy, double vz)
	{
		spawn(EndParticleType.INFUSION_MIST, world, x, y, z, vx, vy, vz);
	}

	public static void infusionMistNorth(World world, double x, double y, double z, double vx, double vy, double vz)
	{
		spawn(EndParticleType.INFUSION_MIST_NORTH, world, x, y, z, vx, vy, vz);
	}

	public static void tenaneaPetal(World world, double x, double y, double z)
	{
		spawn(EndParticleType.TENANEA_PETAL, world, x, y, z);
	}

	public static void geyser(World world, double x, double y, double z)
	{
		spawn(EndParticleType.GEYSER, world, x, y, z);
	}

	public static void snowflake(World world, double x, double y, double z)
	{
		spawn(EndParticleType.SNOWFLAKE, world, x, y, z);
	}

	public static void portalSphere(World world, double x, double y, double z)
	{
		spawn(EndParticleType.PORTAL_SPHERE, world, x, y, z);
	}

	private static Particle create(EndParticleType type, World world, double x, double y, double z, double vx, double vy, double vz)
	{
		switch (type)
		{
			case GLOWING_SPHERE:
				return new GlowingSphereParticle(world, x, y, z, ParticleSprites.GLOWING_SPHERE);
			case AMBER_SPHERE:
				return new GlowingSphereParticle(world, x, y, z, ParticleSprites.AMBER_SPHERE);
			case PORTAL_SPHERE:
				return new PortalSphereParticle(world, x, y, z);
			case TENANEA_PETAL:
				return new TenaneaPetalParticle(world, x, y, z);
			case GEYSER:
				return new GeyserParticle(world, x, y, z);
			case SULPHUR:
				return new SulphurParticle(world, x, y, z);
			case SNOWFLAKE:
				return new SnowflakeParticle(world, x, y, z);
			case JUNGLE_SPORE:
				return new JungleSporeParticle(world, x, y, z);
			case FIREFLY:
				return new FireflyParticle(world, x, y, z);
			case SMARAGDANT:
				return new SmaragdantParticle(world, x, y, z);
			case BLACK_SPORE:
				return new BlackSporeParticle(world, x, y, z);
			case INFUSION_MIST:
				return new InfusionMistParticle(world, x, y, z, vx, vy, vz, ParticleSprites.INFUSION_MIST, InfusionMistParticle.DEFAULT_RGB);
			case INFUSION_MIST_NORTH:
				return new InfusionMistParticle(world, x, y, z, vx, vy, vz, ParticleSprites.INFUSION_MIST, InfusionMistParticle.NORTH_RGB);
			default:
				return null;
		}
	}
}
