package mod.beethoven92.betterendforge.common.world.structure;

import java.util.Random;

import git.jbredwards.nether_api.api.world.INetherAPIChunkGenerator;
import mod.beethoven92.betterendforge.BetterEnd;
import mod.beethoven92.betterendforge.common.init.ModBiomes;
import mod.beethoven92.betterendforge.common.util.ModMathHelper;
import mod.beethoven92.betterendforge.common.world.moderngen.decorator.Decoration;
import mod.beethoven92.betterendforge.common.world.structure.piece.LakePiece;
import mod.beethoven92.betterendforge.common.world.structure.piece.SurfaceSampler;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.gen.structure.StructureStart;

public class MegaLakeSmallStructure extends SepMapGenStructure
{
	public MegaLakeSmallStructure(INetherAPIChunkGenerator endProviderIn, int spacing, int separation, int salt)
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
		return BetterEnd.MOD_ID + ":megalake_small_structure";
	}

	@Override
	protected boolean canSpawnStructureAtCoords(int chunkX, int chunkZ)
	{
		return isGridChunk(chunkX, chunkZ) && isBiomeAt(chunkX, chunkZ, ModBiomes.MEGALAKE_GROVE.getBiome());
	}

	@Override
	protected StructureStart getStructureStart(int chunkX, int chunkZ)
	{
		return new SDFStructureStart(this, this.world, this.rand, chunkX, chunkZ);
	}

	public static class SDFStructureStart extends StructureStart
	{
		SepMapGenStructure structure;

		public SDFStructureStart()
		{
		}

		public SDFStructureStart(MegaLakeSmallStructure structure, World worldIn, Random random, int chunkX, int chunkZ)
		{
			super(chunkX, chunkZ);
			this.structure = structure;
			this.create(worldIn, random, chunkX, chunkZ);
		}

		private void create(World worldIn, Random rand, int chunkX, int chunkZ)
		{
			int x = (chunkX << 4) + ModMathHelper.randRange(4, 12, rand);
			int z = (chunkZ << 4) + ModMathHelper.randRange(4, 12, rand);
			int y = getYPosForStructure(chunkX, chunkZ, structure.endProvider);
			if (y > 5)
			{
				float radius = ModMathHelper.randRange(20, 40, rand);
				float depth = ModMathHelper.randRange(5, 10, rand);
				SurfaceSampler sampler = new SurfaceSampler(structure.endProvider);
				int dist = (int) radius;
				int[][] corners = { { -dist, 0 }, { dist, 0 }, { 0, -dist }, { 0, dist } };
				for (int[] o : corners)
				{
					if (sampler.getHeight(x + o[0], z + o[1]) < y - 6)
					{
						this.updateBoundingBox();
						return;
					}
				}
				LakePiece piece = new LakePiece(new BlockPos(x, y, z), radius, depth, rand,
						worldIn.getBiome(new BlockPos(x, y, z)), y);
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
}
