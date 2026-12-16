package mod.beethoven92.betterendforge.common.world.structure;

import git.jbredwards.nether_api.api.world.INetherAPIChunkGenerator;
import mod.beethoven92.betterendforge.BetterEnd;
import net.minecraft.world.gen.structure.StructureStart;

public class EndLakeRareStructure extends EndLakeStructure
{
	public EndLakeRareStructure(INetherAPIChunkGenerator endProviderIn, int spacing, int separation, int salt)
	{
		super(endProviderIn, spacing, separation, salt);
	}

	@Override
	public String getStructureName()
	{
		return BetterEnd.MOD_ID + ":end_lake_rare_structure";
	}

	@Override
	protected StructureStart getStructureStart(int chunkX, int chunkZ)
	{
		return new RareStart(this, this.world, this.rand, chunkX, chunkZ);
	}
}
