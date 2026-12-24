package mod.beethoven92.betterendforge.config;

import mod.beethoven92.betterendforge.client.ClientOptions;

public class ClientConfig
{
	public static boolean shouldCustomSkyRender()
	{
		return ClientOptions.isCustomSky();
	}

	public static boolean isFogDensityEnabled()
	{
		return ClientOptions.useFogDensity();
	}

	public static boolean shouldBlendBiomeMusic()
	{
		return ClientOptions.blendBiomeMusic();
	}
}
