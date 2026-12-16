package mod.beethoven92.betterendforge.common.world.biome.cave;

import mod.beethoven92.betterendforge.client.audio.BetterEndMusicNames;
import mod.beethoven92.betterendforge.common.init.ModBlocks;
import mod.beethoven92.betterendforge.common.init.ModFeatures;
import mod.beethoven92.betterendforge.common.init.ModSoundEvents;
import mod.beethoven92.betterendforge.common.particles.EndParticleType;
import mod.beethoven92.betterendforge.common.world.biome.BetterEndCaveBiome;
import mod.beethoven92.betterendforge.common.world.biome.BiomeTemplate;

public class LushSmaragdantCaveBiome extends BetterEndCaveBiome 
{
	public LushSmaragdantCaveBiome() 
	{
		super(new BiomeTemplate("lush_smaragdant_cave")
				.setFogColor(0, 253, 182)
				.setFogDensity(2.0F)
				.setFoliageColor(0, 131, 145)
				.setGrassColor(0, 131, 145)
				.setWaterColor(31, 167, 212)
				.setWaterFogColor(31, 167, 212)
				.setMusic(BetterEndMusicNames.MUSIC_CAVES)
				.setAmbientSound(ModSoundEvents.AMBIENT_CAVES)
				.setParticles(EndParticleType.SMARAGDANT, 0.001F)
				.setSurface(ModBlocks.CAVE_MOSS));
		
		this.addFloorFeature(ModFeatures.SMARAGDANT_CRYSTAL, 1);
		this.addFloorFeature(ModFeatures.SMARAGDANT_CRYSTAL_SHARD, 20);		
		this.addFloorFeature(ModFeatures.STALACTITE_CLUSTER_CAVEMOSS, 3);
		this.addCeilFeature(ModFeatures.END_STONE_STALACTITE, 1);
		this.addCeilFeature(ModFeatures.MAGNULA, 1);
	}
	
	@Override
	public float getFloorDensity()
	{
		return 0.1F;
	}
	
	@Override
	public float getCeilDensity() 
	{
		return 0.1F;
	}
}
