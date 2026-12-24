package mod.beethoven92.betterendforge.config;

import mod.beethoven92.betterendforge.common.world.generator.GeneratorOptions;

public class CommonConfig
{
	public static boolean isVanillaEndIntegrationEnabled()
	{
		return GeneratorOptions.isVanillaEndIntegrationEnabled();
	}

	public static int biomeSizeLand()
	{
		return GeneratorOptions.getBiomeSizeLand();
	}

	public static int biomeSizeVoid()
	{
		return GeneratorOptions.getBiomeSizeVoid();
	}

	public static boolean isDragonFightEnabled()
	{
		return GeneratorOptions.hasDragonFights();
	}

	public static boolean shouldGenerateVanillaPortal()
	{
		return GeneratorOptions.hasPortal();
	}

	public static boolean shouldGenerateObsidianPillars()
	{
		return GeneratorOptions.hasPillars();
	}

	public static boolean shouldGenerateObsidianPlatform()
	{
		return GeneratorOptions.generateObsidianPlatform();
	}

	public static boolean isCustomChorusPlantEnabled()
	{
		return GeneratorOptions.changeChorusPlant();
	}

	public static boolean isChorusInVanillaBiomesEnabled()
	{
		return !GeneratorOptions.removeChorusFromVanillaBiomes();
	}

	public static boolean isNewGeneratorEnabled()
	{
		return GeneratorOptions.useNewGenerator();
	}

	public static boolean noRingVoid()
	{
		return GeneratorOptions.noRingVoid();
	}

	public static boolean shouldGenerateCentralIsland()
	{
		return GeneratorOptions.hasCentralIsland();
	}

	public static boolean swapOverworldWithEnd()
	{
		return GeneratorOptions.swapOverworldToEnd();
	}

	public static boolean giveGuideBook()
	{
		return Configs.GENERATOR_CONFIG.getBooleanRoot("giveGuideBook", true);
	}

	public static boolean reduceEndermanSpawn()
	{
		return Configs.GENERATOR_CONFIG.getBooleanRoot("reduceEndermanSpawn", true);
	}

	public static int endCityFailChance()
	{
		return GeneratorOptions.getEndCityFailChance();
	}
}
