package mod.beethoven92.betterendforge.common.world.structure;

import java.util.Random;

import git.jbredwards.nether_api.api.world.INetherAPIChunkGenerator;
import mod.beethoven92.betterendforge.BetterEnd;
import mod.beethoven92.betterendforge.common.init.ModBiomes;
import mod.beethoven92.betterendforge.common.util.ModMathHelper;
import mod.beethoven92.betterendforge.common.util.StructureHelper;
import mod.beethoven92.betterendforge.common.world.structure.piece.NBTPiece;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.gen.structure.StructureStart;
import net.minecraft.world.gen.structure.template.Template;

public class EternalPortalStructure extends SepMapGenStructure
{
	private static final ResourceLocation STRUCTURE_ID = new ResourceLocation(BetterEnd.MOD_ID, "portal/eternal_portal");
	private static final Template STRUCTURE = StructureHelper.readStructure(STRUCTURE_ID);

	public EternalPortalStructure(INetherAPIChunkGenerator endProviderIn, int spacing, int separation, int salt)
	{
		super(endProviderIn, spacing, separation, salt);
	}

	@Override
	public String getStructureName()
	{
		return BetterEnd.MOD_ID + ":eternal_portal_structure";
	}

	@Override
	protected boolean canSpawnStructureAtCoords(int chunkX, int chunkZ)
	{
		if (!isGridChunk(chunkX, chunkZ))
		{
			return false;
		}
		long x = chunkX;
		long z = chunkZ;
		if (x * x + z * z < 1024L)
		{
			return false;
		}
		if (!isBiomeAt(chunkX, chunkZ,
			ModBiomes.DRAGON_GRAVEYARDS.getBiome(),
			ModBiomes.DRY_SHRUBLAND.getBiome(),
			ModBiomes.CHORUS_FOREST.getBiome(),
			ModBiomes.DUST_WASTELANDS.getBiome(),
			ModBiomes.FOGGY_MUSHROOMLAND.getBiome(),
			ModBiomes.LANTERN_WOODS.getBiome(),
			ModBiomes.NEON_OASIS.getBiome(),
			ModBiomes.SULPHUR_SPRINGS.getBiome(),
			ModBiomes.UMBRELLA_JUNGLE.getBiome(),
			ModBiomes.SHADOW_FOREST.getBiome()))
		{
			return false;
		}
		return getYPosForStructure(chunkX, chunkZ, endProvider) >= 5;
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

		public Start(SepMapGenStructure structure, World world, Random rand, int chunkX, int chunkZ)
		{
			super(chunkX, chunkZ);
			this.structure = structure;
			this.create(world, rand, chunkX, chunkZ);
		}

		private void create(World world, Random rand, int chunkX, int chunkZ)
		{
			int x = (chunkX << 4) + ModMathHelper.randRange(4, 12, rand);
			int z = (chunkZ << 4) + ModMathHelper.randRange(4, 12, rand);
			int y = getYPosForStructure(chunkX, chunkZ, structure.endProvider);
			if (y >= 5)
			{
				BlockPos pos = new BlockPos(x, y - 2, z);
				NBTPiece piece = new NBTPiece(STRUCTURE_ID, STRUCTURE, pos, rand.nextInt(5), true, rand);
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
