package mod.beethoven92.betterendforge.common.world.biome;

import mod.beethoven92.betterendforge.client.audio.BetterEndMusicNames;
import mod.beethoven92.betterendforge.common.init.ModBlocks;
import mod.beethoven92.betterendforge.common.init.ModConfiguredFeatures;
import mod.beethoven92.betterendforge.common.particles.EndParticleType;
import mod.beethoven92.betterendforge.common.world.moderngen.decorator.Decoration;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.entity.monster.EntityEnderman;

public class WaterfallPondsBiome extends BetterEndBiome
{
	public WaterfallPondsBiome()
	{
		super(new BiomeTemplate("waterfall_ponds").
				setFogColor(120, 200, 230).
				setFogDensity(1.1F).
				setParticles(EndParticleType.FIREFLY, 0.0008F).
				setMusic(BetterEndMusicNames.MUSIC_WATER).
				setWaterColor(80, 210, 220).
				setWaterFogColor(80, 210, 220).
				setGrassColor(110, 195, 150).
				setFoliageColor(110, 195, 150).
				setGenChance(0.4F).
				setCaves(false).
				setSurface(ModBlocks.END_MOSS).
				addFeature(Decoration.RAW_GENERATION, ModConfiguredFeatures.WATERFALL_PONDS_ISLAND).
				addFeature(Decoration.LAKES, ModConfiguredFeatures.POND_WITH_WATERFALL).
				addFeature(Decoration.VEGETAL_DECORATION, ModConfiguredFeatures.DRAGON_HELIX_TREE).
				addFeature(Decoration.VEGETAL_DECORATION, ModConfiguredFeatures.BLOOMING_COOKSONIA).
				addFeature(Decoration.VEGETAL_DECORATION, ModConfiguredFeatures.SALTEAGO).
				addFeature(Decoration.VEGETAL_DECORATION, ModConfiguredFeatures.GLOBULAGUS).
				addFeature(Decoration.VEGETAL_DECORATION, ModConfiguredFeatures.UMBRELLA_MOSS).
				addFeature(Decoration.VEGETAL_DECORATION, ModConfiguredFeatures.CREEPING_MOSS).
				addFeature(Decoration.VEGETAL_DECORATION, ModConfiguredFeatures.END_LILY).
				addFeature(Decoration.VEGETAL_DECORATION, ModConfiguredFeatures.POND_ANEMONE).
				addFeature(Decoration.VEGETAL_DECORATION, ModConfiguredFeatures.BUBBLE_CORAL).
				addFeature(Decoration.VEGETAL_DECORATION, ModConfiguredFeatures.CHARNIA_CYAN).
				addFeature(Decoration.VEGETAL_DECORATION, ModConfiguredFeatures.CHARNIA_GREEN).
				addMobSpawn(EnumCreatureType.MONSTER, EntityEnderman.class, 3, 1, 2));
	}
}
