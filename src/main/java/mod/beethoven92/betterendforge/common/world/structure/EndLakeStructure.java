package mod.beethoven92.betterendforge.common.world.structure;

import java.util.Random;

import git.jbredwards.nether_api.api.world.INetherAPIChunkGenerator;
import mod.beethoven92.betterendforge.BetterEnd;
import mod.beethoven92.betterendforge.common.util.ModMathHelper;
import mod.beethoven92.betterendforge.common.world.moderngen.decorator.Decoration;
import mod.beethoven92.betterendforge.common.world.structure.piece.LakePiece;
import mod.beethoven92.betterendforge.common.world.structure.piece.SurfaceSampler;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.gen.structure.StructureStart;

public class EndLakeStructure extends SepMapGenStructure
{
	public EndLakeStructure(INetherAPIChunkGenerator endProviderIn, int spacing, int separation, int salt)
	{
		super(endProviderIn, spacing, separation, salt);
	}

	public Decoration getDecorationStage()
	{
		return Decoration.RAW_GENERATION;
	}

	@Override
	public String getStructureName()
	{
		return BetterEnd.MOD_ID + ":end_lake_structure";
	}

	@Override
	protected boolean canSpawnStructureAtCoords(int chunkX, int chunkZ)
	{
		return isGridChunk(chunkX, chunkZ);
	}

	@Override
	protected StructureStart getStructureStart(int chunkX, int chunkZ)
	{
		return new Start(this, this.world, this.rand, chunkX, chunkZ);
	}

	protected static LakePiece createLake(EndLakeStructure structure, World worldIn, Random rand, int chunkX, int chunkZ)
	{
		int x = (chunkX << 4) + ModMathHelper.randRange(4, 12, rand);
		int z = (chunkZ << 4) + ModMathHelper.randRange(4, 12, rand);
		SurfaceSampler sampler = structure.endProvider != null ? new SurfaceSampler(structure.endProvider) : new SurfaceSampler(worldIn);
		int y = sampler.getHeight(x, z) + 1;
		if (y < 10)
		{
			return null;
		}
		float radius = (float) ModMathHelper.randRange(10.0D, 20.0D, rand);
		float depth = (float) (radius * 0.5D * ModMathHelper.randRange(0.8D, 1.2D, rand));
		int dist = ModMathHelper.floor(radius);
		int waterLevel = y;
		int[][] offsets = {{-dist, 0}, {dist, 0}, {0, -dist}, {0, dist}};
		for (int[] o : offsets)
		{
			int h = sampler.getHeight(x + o[0], z + o[1]) + 1;
			if (Math.abs(y - h) > 5)
			{
				return null;
			}
			waterLevel = Math.min(waterLevel, h);
		}
		return new LakePiece(new BlockPos(x, y, z), radius, depth, rand,
				worldIn.getBiome(new BlockPos(x, y, z)), waterLevel);
	}

	public static class Start extends StructureStart
	{
		SepMapGenStructure structure;

		public Start()
		{
		}

		public Start(EndLakeStructure structure, World worldIn, Random random, int chunkX, int chunkZ)
		{
			super(chunkX, chunkZ);
			this.structure = structure;
			LakePiece piece = createLake(structure, worldIn, random, chunkX, chunkZ);
			if (piece != null)
			{
				this.components.add(piece);
			}
			this.updateBoundingBox();
		}

		@Override
		public boolean isSizeableStructure()
		{
			return !this.components.isEmpty();
		}
	}

	public static class NormalStart extends Start
	{
		public NormalStart()
		{
		}

		public NormalStart(EndLakeNormalStructure structure, World worldIn, Random random, int chunkX, int chunkZ)
		{
			super((EndLakeStructure) structure, worldIn, random, chunkX, chunkZ);
		}
	}

	public static class RareStart extends Start
	{
		public RareStart()
		{
		}

		public RareStart(EndLakeRareStructure structure, World worldIn, Random random, int chunkX, int chunkZ)
		{
			super((EndLakeStructure) structure, worldIn, random, chunkX, chunkZ);
		}
	}
}
