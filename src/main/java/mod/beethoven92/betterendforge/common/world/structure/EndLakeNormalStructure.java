package mod.beethoven92.betterendforge.common.world.structure;

import git.jbredwards.nether_api.api.world.INetherAPIChunkGenerator;
import mod.beethoven92.betterendforge.BetterEnd;
import net.minecraft.world.World;
import net.minecraft.world.gen.structure.StructureStart;

import java.util.Random;

public class EndLakeNormalStructure extends EndLakeStructure
{
	public EndLakeNormalStructure(INetherAPIChunkGenerator endProviderIn, int spacing, int separation, int salt)
	{
		super(endProviderIn, spacing, separation, salt);
	}

	@Override
	public String getStructureName()
	{
		return BetterEnd.MOD_ID + ":end_lake_normal_structure";
	}

	@Override
	protected StructureStart getStructureStart(int chunkX, int chunkZ)
	{
		return new NormalStart(this, this.world, this.rand, chunkX, chunkZ);
	}
}
