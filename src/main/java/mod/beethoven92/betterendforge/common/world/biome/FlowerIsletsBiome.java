package mod.beethoven92.betterendforge.common.world.biome;

import mod.beethoven92.betterendforge.client.audio.BetterEndMusicNames;
import mod.beethoven92.betterendforge.common.init.ModBlocks;
import mod.beethoven92.betterendforge.common.init.ModConfiguredFeatures;
import mod.beethoven92.betterendforge.common.particles.EndParticleType;
import mod.beethoven92.betterendforge.common.world.moderngen.decorator.Decoration;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.entity.monster.EntityEnderman;

public class FlowerIsletsBiome extends BetterEndBiome
{
	public FlowerIsletsBiome()
	{
		super(new BiomeTemplate("flower_islets").
				setFogColor(215, 165, 240).
				setFogDensity(1.2F).
				setParticles(EndParticleType.TENANEA_PETAL, 0.0007F).
				setMusic(BetterEndMusicNames.MUSIC_OPENSPACE).
				setWaterColor(150, 210, 230).
				setWaterFogColor(150, 210, 230).
				setGrassColor(140, 200, 120).
				setFoliageColor(140, 200, 120).
				setGenChance(0.4F).
				setCaves(false).
				setSurface(ModBlocks.END_MOSS).
				addFeature(Decoration.RAW_GENERATION, ModConfiguredFeatures.FLOWER_ISLETS_ISLAND).
				addFeature(Decoration.VEGETAL_DECORATION, ModConfiguredFeatures.BLOOMING_COOKSONIA).
				addFeature(Decoration.VEGETAL_DECORATION, ModConfiguredFeatures.SALTEAGO).
				addFeature(Decoration.VEGETAL_DECORATION, ModConfiguredFeatures.VAIOLUSH_FERN).
				addFeature(Decoration.VEGETAL_DECORATION, ModConfiguredFeatures.AERIDIUM).
				addFeature(Decoration.VEGETAL_DECORATION, ModConfiguredFeatures.LUTEBUS).
				addFeature(Decoration.VEGETAL_DECORATION, ModConfiguredFeatures.LAMELLARIUM).
				addFeature(Decoration.VEGETAL_DECORATION, ModConfiguredFeatures.FRACTURN).
				addFeature(Decoration.VEGETAL_DECORATION, ModConfiguredFeatures.GLOW_PILLAR).
				addFeature(Decoration.VEGETAL_DECORATION, ModConfiguredFeatures.AMARANITA_PATCH).
				addFeature(Decoration.VEGETAL_DECORATION, ModConfiguredFeatures.UMBRELLA_MOSS).
				addFeature(Decoration.VEGETAL_DECORATION, ModConfiguredFeatures.CREEPING_MOSS_RARE).
				addFeature(Decoration.VEGETAL_DECORATION, ModConfiguredFeatures.TWISTED_UMBRELLA_MOSS_RARE).
				addMobSpawn(EnumCreatureType.MONSTER, EntityEnderman.class, 3, 1, 2));
	}
}
