package mod.beethoven92.betterendforge.common.world.structure;

import java.util.Random;

import git.jbredwards.nether_api.api.world.INetherAPIChunkGenerator;
import mod.beethoven92.betterendforge.BetterEnd;
import mod.beethoven92.betterendforge.common.util.ModMathHelper;
import mod.beethoven92.betterendforge.common.world.moderngen.decorator.Decoration;
import mod.beethoven92.betterendforge.common.world.structure.piece.SulphuricCavePiece;
import mod.beethoven92.betterendforge.common.world.structure.piece.SurfaceSampler;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.gen.structure.StructureStart;

public class SulphuricCaveStructure extends SepMapGenStructure
{
	public SulphuricCaveStructure(INetherAPIChunkGenerator endProviderIn, int spacing, int separation, int salt)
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
		return BetterEnd.MOD_ID + ":sulphuric_cave_structure";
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

	public static class Start extends StructureStart
	{
		SepMapGenStructure structure;

		public Start()
		{
		}

		public Start(SulphuricCaveStructure structure, World worldIn, Random random, int chunkX, int chunkZ)
		{
			super(chunkX, chunkZ);
			this.structure = structure;
			create(structure, worldIn, random, chunkX, chunkZ);
			this.updateBoundingBox();
		}

		private void create(SulphuricCaveStructure structure, World worldIn, Random rand, int chunkX, int chunkZ)
		{
			int x = (chunkX << 4) + ModMathHelper.randRange(4, 12, rand);
			int z = (chunkZ << 4) + ModMathHelper.randRange(4, 12, rand);
			SurfaceSampler sampler = structure.endProvider != null ? new SurfaceSampler(structure.endProvider) : new SurfaceSampler(worldIn);
			int surfaceY = sampler.getHeight(x, z) + 1;
			if (surfaceY < 10)
			{
				return;
			}
			float radius = (float) ModMathHelper.randRange(10.0D, 30.0D, rand);
			int margin = ModMathHelper.floor(radius * 1.3F + 5);
			int y = surfaceY - margin - rand.nextInt(Math.max(1, ModMathHelper.floor(radius)));
			if (y < 10)
			{
				return;
			}
			this.components.add(new SulphuricCavePiece(new BlockPos(x, y, z), radius, rand));
		}

		@Override
		public boolean isSizeableStructure()
		{
			return !this.components.isEmpty();
		}
	}
}
