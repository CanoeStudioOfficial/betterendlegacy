package mod.beethoven92.betterendforge.common.particles;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import mod.beethoven92.betterendforge.BetterEnd;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.event.TextureStitchEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

/**
 * 1.12 没有可注册的自定义粒子类型，粒子的贴图只能塞进方块图集，然后用 FX layer 1 渲染。
 * 这里按 26.3 的 {@code assets/betterend/particles/*.json} 手工登记每套粒子的动画帧，
 * 并在贴图拼接时注册，运行时按帧名取精灵。
 */
@SideOnly(Side.CLIENT)
public final class ParticleSprites
{
	/** 26.3 的 glowing_sphere / amber_sphere / portal_sphere 共用同一套循环帧。 */
	private static final int[] SPHERE_FRAMES = {
			0, 1, 2, 3, 4, 5, 6, 7, 6, 5, 4, 5, 6, 7, 6, 5, 4, 5, 6, 7, 6, 5, 4, 3, 2, 1, 0
	};

	public static final ResourceLocation[] GLOWING_SPHERE = frames("glowing_sphere", SPHERE_FRAMES);
	public static final ResourceLocation[] AMBER_SPHERE = frames("amber_sphere", SPHERE_FRAMES);
	public static final ResourceLocation[] PORTAL_SPHERE = frames("glowing_sphere", SPHERE_FRAMES);
	public static final ResourceLocation[] SNOWFLAKE = frames("snowflake", new int[] {0, 1, 2, 3, 4, 5, 6});
	public static final ResourceLocation[] TENANEA_PETAL = frames("tenanea_petal", new int[] {0, 1});
	public static final ResourceLocation[] JUNGLE_SPORE = frames("jungle_spore", new int[] {
			0, 1, 2, 0, 1, 2, 0, 1, 2, 0, 1, 2, 0, 1, 2, 0, 1, 2
	});
	public static final ResourceLocation[] SMARAGDANT = frames("smaragdant_particle", new int[] {1, 2, 3, 4, 5, 6, 7, 8, 9});
	public static final ResourceLocation[] BLACK_SPORE = frames("black_spore", new int[] {0, 1, 2, 3, 4, 5});
	public static final ResourceLocation[] FIREFLY = single("firefly");
	public static final ResourceLocation[] SULPHUR = single("sulphur_particle");
	public static final ResourceLocation[] INFUSION_MIST = frames("infusion_mote", new int[] {0, 1});

	private static final List<ResourceLocation> ALL = new ArrayList<>();
	private static final Map<ResourceLocation, TextureAtlasSprite> SPRITES = new HashMap<>();

	static
	{
		add(GLOWING_SPHERE);
		add(AMBER_SPHERE);
		add(PORTAL_SPHERE);
		add(SNOWFLAKE);
		add(TENANEA_PETAL);
		add(JUNGLE_SPORE);
		add(SMARAGDANT);
		add(BLACK_SPORE);
		add(FIREFLY);
		add(SULPHUR);
		add(INFUSION_MIST);
	}

	private ParticleSprites()
	{
	}

	private static ResourceLocation[] single(String name)
	{
		return new ResourceLocation[] {new ResourceLocation(BetterEnd.MOD_ID, "particle/" + name)};
	}

	private static ResourceLocation[] frames(String name, int[] indices)
	{
		ResourceLocation[] result = new ResourceLocation[indices.length];
		for (int i = 0; i < indices.length; i++)
		{
			result[i] = new ResourceLocation(BetterEnd.MOD_ID, "particle/" + name + "_" + indices[i]);
		}
		return result;
	}

	private static void add(ResourceLocation[] frames)
	{
		for (ResourceLocation frame : frames)
		{
			if (!ALL.contains(frame))
			{
				ALL.add(frame);
			}
		}
	}

	public static void register(TextureStitchEvent.Pre event)
	{
		// 资源重载会重建图集，旧的精灵对象要丢掉。
		SPRITES.clear();
		for (ResourceLocation frame : ALL)
		{
			event.getMap().registerSprite(frame);
		}
	}

	/** 取动画帧对应的精灵，贴图还没拼接时返回 null，调用方跳过这一帧即可。 */
	public static TextureAtlasSprite get(ResourceLocation frame)
	{
		TextureAtlasSprite sprite = SPRITES.get(frame);
		if (sprite == null)
		{
			sprite = Minecraft.getMinecraft().getTextureMapBlocks().getAtlasSprite(frame.toString());
			if (sprite == null)
			{
				return null;
			}
			SPRITES.put(frame, sprite);
		}
		return sprite;
	}
}
