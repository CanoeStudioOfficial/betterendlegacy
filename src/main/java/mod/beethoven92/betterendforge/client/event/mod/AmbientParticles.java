package mod.beethoven92.betterendforge.client.event.mod;

import java.util.Random;

import mod.beethoven92.betterendforge.BetterEnd;
import mod.beethoven92.betterendforge.common.particles.EndParticleType;
import mod.beethoven92.betterendforge.common.particles.EndParticles;
import mod.beethoven92.betterendforge.common.world.biome.ExtendedBiome;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.biome.Biome;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.relauncher.Side;

/**
 * 1.12 没有 {@code Biome#spawnParticle} 这种数据驱动入口，只能在客户端每 tick
 * 像原版 {@code WorldClient#doVoidFogParticles} 那样在玩家附近采样，再按生物群系配置生成。
 */
@EventBusSubscriber(modid = BetterEnd.MOD_ID, value = Side.CLIENT)
public class AmbientParticles
{
	private static final Random RANDOM = new Random();

	@SubscribeEvent
	public static void clientTick(TickEvent.ClientTickEvent event)
	{
		if (event.phase != TickEvent.Phase.END)
		{
			return;
		}
		Minecraft mc = Minecraft.getMinecraft();
		WorldClient world = mc.world;
		if (world == null || mc.player == null || mc.isGamePaused())
		{
			return;
		}
		int x = (int) Math.floor(mc.player.posX);
		int y = (int) Math.floor(mc.player.posY);
		int z = (int) Math.floor(mc.player.posZ);
		BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
		for (int i = 0; i < 667; i++)
		{
			sample(world, x, y, z, 16, pos);
			sample(world, x, y, z, 32, pos);
		}
	}

	private static void sample(WorldClient world, int x, int y, int z, int range, BlockPos.MutableBlockPos pos)
	{
		pos.setPos(x + RANDOM.nextInt(range) - RANDOM.nextInt(range),
				y + RANDOM.nextInt(range) - RANDOM.nextInt(range),
				z + RANDOM.nextInt(range) - RANDOM.nextInt(range));
		if (pos.getY() < 0 || pos.getY() > 255 || !world.isBlockLoaded(pos))
		{
			return;
		}
		Biome biome = world.getBiome(pos);
		if (!(biome instanceof ExtendedBiome))
		{
			return;
		}
		ExtendedBiome endBiome = (ExtendedBiome) biome;
		EndParticleType type = endBiome.getAmbientParticle();
		if (type == null || RANDOM.nextFloat() > endBiome.getAmbientParticleChance())
		{
			return;
		}
		if (world.getBlockState(pos).isFullCube())
		{
			return;
		}
		EndParticles.spawn(type, world, pos.getX() + RANDOM.nextDouble(), pos.getY() + RANDOM.nextDouble(),
				pos.getZ() + RANDOM.nextDouble());
	}
}
