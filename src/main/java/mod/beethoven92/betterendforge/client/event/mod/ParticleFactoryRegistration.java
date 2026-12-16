package mod.beethoven92.betterendforge.client.event.mod;

import mod.beethoven92.betterendforge.BetterEnd;
import mod.beethoven92.betterendforge.common.particles.ParticleSprites;
import net.minecraftforge.client.event.TextureStitchEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;

/**
 * 1.12 没有 modded 粒子注册表，自定义粒子共用方块图集：贴图拼接时把
 * {@code betterendforge:particle/*} 注册进去，粒子再用 FX layer 1 画。
 */
@EventBusSubscriber(modid = BetterEnd.MOD_ID, value = Side.CLIENT)
public class ParticleFactoryRegistration
{
	@SubscribeEvent
	public static void registerSprites(TextureStitchEvent.Pre event)
	{
		ParticleSprites.register(event);
	}
}
