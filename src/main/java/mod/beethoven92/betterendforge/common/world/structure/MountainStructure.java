package mod.beethoven92.betterendforge.common.world.structure;

import java.util.Random;

import git.jbredwards.nether_api.api.world.INetherAPIChunkGenerator;
import mod.beethoven92.betterendforge.BetterEnd;
import mod.beethoven92.betterendforge.common.init.ModBiomes;
import mod.beethoven92.betterendforge.common.util.ModMathHelper;
import mod.beethoven92.betterendforge.common.world.moderngen.decorator.Decoration;
import mod.beethoven92.betterendforge.common.world.structure.piece.MountainPiece;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.gen.structure.StructureStart;

public class MountainStructure extends SepMapGenStructure
{
	public MountainStructure(INetherAPIChunkGenerator endProviderIn, int spacing, int separation, int salt)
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
		return BetterEnd.MOD_ID + ":mountain_structure";
	}

	@Override
	protected boolean canSpawnStructureAtCoords(int chunkX, int chunkZ)
	{
		return isGridChunk(chunkX, chunkZ) && isBiomeAt(chunkX, chunkZ, ModBiomes.CRYSTAL_MOUNTAINS.getBiome());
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

		public Start(MountainStructure structure, World worldIn, Random random, int chunkX, int chunkZ)
		{
			super(chunkX, chunkZ);
			this.structure = structure;
			this.create(worldIn, random, chunkX, chunkZ);
		}

		private void create(World worldIn, Random rand, int chunkX, int chunkZ)
		{
			int x = (chunkX << 4) + ModMathHelper.randRange(4, 12, rand);
			int z = (chunkZ << 4) + ModMathHelper.randRange(4, 12, rand);
			int y = SepMapGenStructure.getYPosForStructure(chunkX, chunkZ, structure.endProvider);
			if (y > 5)
			{
				float radius = ModMathHelper.randRange(50, 100, rand);
				float height = radius * MathHelper.nextFloat(rand, 0.8F, 1.2F);
				MountainPiece piece = new MountainPiece(new BlockPos(x, y, z), radius, height, rand,
						worldIn.getBiome(new BlockPos(x, y, z)));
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
