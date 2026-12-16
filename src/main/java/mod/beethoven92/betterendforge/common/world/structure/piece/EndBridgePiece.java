package mod.beethoven92.betterendforge.common.world.structure.piece;

import java.util.Random;

import mod.beethoven92.betterendforge.common.init.ModBlocks;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.BlockPos.MutableBlockPos;
import net.minecraft.world.World;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.gen.structure.StructureBoundingBox;
import net.minecraft.world.gen.structure.StructureComponent;
import net.minecraft.world.gen.structure.template.TemplateManager;

/**
 * 对应 26.3 的 EndBridgePiece：每个区块只生成自己范围内的那一截桥。
 */
public class EndBridgePiece extends StructureComponent
{
	private static final int PILLAR_SPACING = 8;
	private static final int PILLAR_MAX_DROP = 12;

	private static final float WEATHERED_CHANCE = 0.10F;
	private static final float CRACKED_CHANCE = 0.15F;
	private static final float RAILING_GAP_CHANCE = 0.20F;
	private static final float EROSION_CHANCE = 0.05F;

	private BlockPos start = BlockPos.ORIGIN;
	private BlockPos end = BlockPos.ORIGIN;
	private long seed;

	public EndBridgePiece()
	{
		super(0);
	}

	public EndBridgePiece(BlockPos start, BlockPos end, long seed)
	{
		super((int) seed);
		this.start = start;
		this.end = end;
		this.seed = seed;
		makeBoundingBox();
	}

	private void makeBoundingBox()
	{
		final int minX = Math.min(start.getX(), end.getX()) - 6;
		final int maxX = Math.max(start.getX(), end.getX()) + 6;
		final int minZ = Math.min(start.getZ(), end.getZ()) - 6;
		final int maxZ = Math.max(start.getZ(), end.getZ()) + 6;
		final int minY = Math.max(0, Math.min(start.getY(), end.getY()) - PILLAR_MAX_DROP);
		final int maxY = Math.min(255, Math.max(start.getY(), end.getY()) + 6);
		this.boundingBox = new StructureBoundingBox(minX, minY, minZ, maxX, maxY, maxZ);
	}

	private static boolean isReplaceable(IBlockState state)
	{
		Material material = state.getMaterial();
		return state.getBlock() == Blocks.AIR
				|| material == Material.AIR
				|| material.isReplaceable()
				|| material.isLiquid()
				|| material == Material.PLANTS
				|| material == Material.VINE;
	}

	private static boolean isTerrain(IBlockState state)
	{
		return !isReplaceable(state);
	}

	private IBlockState deckMaterial(Random random)
	{
		final float r = random.nextFloat();
		if (r < WEATHERED_CHANCE) return ModBlocks.END_STONE_BRICK_WEATHERED.getDefaultState();
		if (r < WEATHERED_CHANCE + CRACKED_CHANCE) return ModBlocks.END_STONE_BRICK_CRACKED.getDefaultState();
		return Blocks.END_BRICKS.getDefaultState();
	}

	@Override
	public boolean addComponentParts(World worldIn, Random randomIn, StructureBoundingBox structureBoundingBoxIn)
	{
		// 1.12 传入的 box 是本次要落块的全局坐标窗口（与区块边界相差 8 格），
		// 所有窗口恰好无缝平铺整个世界；只处理窗口与自身包围盒的交集，每列只会被写一次。
		final int x0 = Math.max(boundingBox.minX, structureBoundingBoxIn.minX);
		final int x1 = Math.min(boundingBox.maxX, structureBoundingBoxIn.maxX);
		final int z0 = Math.max(boundingBox.minZ, structureBoundingBoxIn.minZ);
		final int z1 = Math.min(boundingBox.maxZ, structureBoundingBoxIn.maxZ);
		if (x0 > x1 || z0 > z1)
		{
			return true;
		}

		final EndBridgeGeometry span = new EndBridgeGeometry(start, end);
		if (span.lengthSq() < 1.0)
		{
			return true;
		}

		Chunk chunk = null;
		int lastChunkX = Integer.MIN_VALUE;
		int lastChunkZ = Integer.MIN_VALUE;
		final MutableBlockPos POS = new MutableBlockPos();

		for (int x = x0; x <= x1; x++)
		{
			for (int z = z0; z <= z1; z++)
			{
				final double tc = span.t(x, z);
				final double perp = span.perp(x, z, tc);
				final boolean landing = span.isLanding(tc);
				final double halfWidth = span.halfWidth(tc);

				if (perp > halfWidth + 0.5) continue;

				final double along = span.along(tc);
				final int deckY = span.deckY(tc);
				if (deckY < 0 || deckY > 255)
				{
					continue;
				}

				final Random colRandom = new Random(
						seed
								^ ((long) x * 0x9E3779B97F4A7C15L)
								^ ((long) z * 0xC2B2AE3D27D4EB4FL)
				);

				final boolean erodeDeck = colRandom.nextFloat() < EROSION_CHANCE;
				final boolean erodeUnderside = !erodeDeck && colRandom.nextFloat() < EROSION_CHANCE;

				final int chunkX = x >> 4;
				final int chunkZ = z >> 4;
				if (chunk == null || chunkX != lastChunkX || chunkZ != lastChunkZ)
				{
					chunk = worldIn.getChunk(chunkX, chunkZ);
					lastChunkX = chunkX;
					lastChunkZ = chunkZ;
				}

				if (!landing)
				{
					POS.setPos(x, deckY, z);
					if (isTerrain(chunk.getBlockState(POS))) continue;
					POS.setY(deckY + 1);
					if (isTerrain(chunk.getBlockState(POS))) continue;
				}

				boolean deckPlaced = false;
				POS.setPos(x, deckY, z);
				if (!erodeDeck && (landing || isReplaceable(chunk.getBlockState(POS))))
				{
					chunk.setBlockState(POS, deckMaterial(colRandom));
					deckPlaced = true;
				}

				POS.setY(deckY - 1);
				if (deckY - 1 >= 0 && !erodeUnderside && isReplaceable(chunk.getBlockState(POS)))
				{
					chunk.setBlockState(POS, deckMaterial(colRandom));
				}

				if (landing)
				{
					POS.setY(deckY - 2);
					if (deckY - 2 >= 0 && isReplaceable(chunk.getBlockState(POS)))
					{
						chunk.setBlockState(POS, deckMaterial(colRandom));
					}
				}

				if (!landing && deckPlaced && span.isEdge(x, z))
				{
					POS.setY(deckY + 1);
					if (colRandom.nextFloat() >= RAILING_GAP_CHANCE && isReplaceable(chunk.getBlockState(POS)))
					{
						// 1.12 没有末地石砖墙，这里使用完整的末地石砖作为栏杆
						chunk.setBlockState(POS, Blocks.END_BRICKS.getDefaultState());
					}
				}

				final boolean centre = perp < 0.5;
				if (centre && !landing && Math.round(along) % PILLAR_SPACING == 0)
				{
					final int bottom = Math.max(0, deckY - 1 - PILLAR_MAX_DROP);
					int terrainTop = Integer.MIN_VALUE;
					for (int y = deckY - 2; y >= bottom; y--)
					{
						POS.setY(y);
						if (isTerrain(chunk.getBlockState(POS)))
						{
							terrainTop = y;
							break;
						}
					}
					if (terrainTop != Integer.MIN_VALUE)
					{
						for (int y = deckY - 2; y > terrainTop; y--)
						{
							POS.setY(y);
							if (isReplaceable(chunk.getBlockState(POS)))
							{
								chunk.setBlockState(POS, deckMaterial(colRandom));
							}
						}
					}
				}
			}
		}

		return true;
	}

	@Override
	protected void readStructureFromNBT(NBTTagCompound nbt, TemplateManager manager)
	{
		this.start = new BlockPos(nbt.getInteger("startX"), nbt.getInteger("startY"), nbt.getInteger("startZ"));
		this.end = new BlockPos(nbt.getInteger("endX"), nbt.getInteger("endY"), nbt.getInteger("endZ"));
		this.seed = nbt.getLong("seed");
		makeBoundingBox();
	}

	@Override
	protected void writeStructureToNBT(NBTTagCompound nbt)
	{
		nbt.setInteger("startX", start.getX());
		nbt.setInteger("startY", start.getY());
		nbt.setInteger("startZ", start.getZ());
		nbt.setInteger("endX", end.getX());
		nbt.setInteger("endY", end.getY());
		nbt.setInteger("endZ", end.getZ());
		nbt.setLong("seed", seed);
	}
}
