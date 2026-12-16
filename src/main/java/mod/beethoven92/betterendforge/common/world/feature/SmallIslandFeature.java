package mod.beethoven92.betterendforge.common.world.feature;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import mod.beethoven92.betterendforge.common.block.BlockProperties.TripleShape;
import mod.beethoven92.betterendforge.common.block.StalactiteBlock;
import mod.beethoven92.betterendforge.common.block.template.EndVineBlock;
import mod.beethoven92.betterendforge.common.init.ModBlocks;
import mod.beethoven92.betterendforge.common.util.BlockHelper;
import mod.beethoven92.betterendforge.common.util.ModMathHelper;
import mod.beethoven92.betterendforge.common.util.sdf.PosInfo;
import mod.beethoven92.betterendforge.common.util.sdf.SDF;
import mod.beethoven92.betterendforge.common.util.sdf.operator.SDFCoordModify;
import mod.beethoven92.betterendforge.common.util.sdf.operator.SDFScale3D;
import mod.beethoven92.betterendforge.common.util.sdf.operator.SDFSmoothUnion;
import mod.beethoven92.betterendforge.common.util.sdf.operator.SDFTranslate;
import mod.beethoven92.betterendforge.common.util.sdf.primitive.SDFCappedCone;
import mod.beethoven92.betterendforge.common.util.sdf.primitive.SDFRadialNoiseMap;
import mod.beethoven92.betterendforge.common.world.generator.OpenSimplexNoise;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.gen.feature.WorldGenerator;

/**
 * 对应 26.3 的 SmallIslandStructure（花岛 / 瀑布水潭岛使用的 SDF 自支撑小岛）。
 */
public class SmallIslandFeature extends WorldGenerator
{
	private static final int MIN_RADIUS = 6;
	private static final int MAX_RADIUS = 12;
	private static final int WATERFALL_MIN_RADIUS = 12;
	private static final int WATERFALL_MAX_RADIUS = 17;

	private static final IBlockState END_STONE = Blocks.END_STONE.getDefaultState();
	private static final IBlockState END_MOSS = ModBlocks.END_MOSS.getDefaultState();
	private static final IBlockState SANGNUM = ModBlocks.SANGNUM.getDefaultState();
	private static final IBlockState PALLIDIUM_FULL = ModBlocks.PALLIDIUM_FULL.getDefaultState();
	private static final IBlockState PALLIDIUM_HEAVY = ModBlocks.PALLIDIUM_HEAVY.getDefaultState();
	private static final IBlockState PALLIDIUM_THIN = ModBlocks.PALLIDIUM_THIN.getDefaultState();
	private static final IBlockState PALLIDIUM_TINY = ModBlocks.PALLIDIUM_TINY.getDefaultState();
	private static final IBlockState UMBRALITH = ModBlocks.UMBRALITH.stone.getDefaultState();

	private static final OpenSimplexNoise UNDERSIDE_PATCH = new OpenSimplexNoise(0x5A9C_1DE5L);
	private static final double PATCH_FREQ = 0.14;
	private static final double PATCH_THRESHOLD = 0.05;

	private final boolean flowerIslets;

	public SmallIslandFeature(boolean flowerIslets)
	{
		super(false);
		this.flowerIslets = flowerIslets;
	}

	@Override
	public boolean generate(World world, Random random, BlockPos origin)
	{
		if (random.nextFloat() < 0.25F)
		{
			return false;
		}

		int x = origin.getX() + ModMathHelper.randRange(6, 10, random);
		int z = origin.getZ() + ModMathHelper.randRange(6, 10, random);
		int y = ModMathHelper.randRange(48, 68, random);
		BlockPos start = new BlockPos(x, y, z);

		float radius = flowerIslets
				? ModMathHelper.randRange(MIN_RADIUS, MAX_RADIUS, random)
				: ModMathHelper.randRange(WATERFALL_MIN_RADIUS, WATERFALL_MAX_RADIUS, random);

		float scale = radius / 0.5F;
		float aspect = flowerIslets
				? ModMathHelper.randRange(0.55F, 0.9F, random)
				: ModMathHelper.randRange(0.8F, 0.95F, random);
		float major = scale;
		float minor = scale * aspect;
		boolean swap = random.nextBoolean();
		float scaleX = swap ? minor : major;
		float scaleZ = swap ? major : minor;
		float noiseIntensity = (flowerIslets ? 1.6F : 0.8F) / scale;
		int noiseSeed = random.nextInt();

		int r = Math.round(radius);
		if (overlapsTerrain(world, x, z, r))
		{
			return false;
		}

		List<BlockPos> pallidiumTops = new ArrayList<>();
		SDF sdf = getSDF(random, flowerIslets, radius, scaleX, scale, scaleZ, noiseIntensity, noiseSeed, pallidiumTops);
		sdf.fillRecursive(world, start);

		if (flowerIslets)
		{
			for (BlockPos top : pallidiumTops)
			{
				BlockPos below = top.down();
				if (world.getBlockState(below).getBlock() == Blocks.END_STONE)
				{
					BlockHelper.setWithoutUpdate(world, below, UMBRALITH);
				}
			}
		}
		return true;
	}

	private static boolean overlapsTerrain(World world, int x, int z, int r)
	{
		int[][] probes = {{0, 0}, {r, 0}, {-r, 0}, {0, r}, {0, -r}};
		for (int[] p : probes)
		{
			int px = x + p[0];
			int pz = z + p[1];
			int h = world.getHeight(px, pz);
			if (h > 4 && !world.isAirBlock(new BlockPos(px, h - 1, pz)))
			{
				return true;
			}
		}
		return false;
	}

	private static SDF getSDF(Random random, boolean flowerIslets, float radius, float scaleX, float scaleY,
			float scaleZ, float noiseIntensity, int noiseSeed, List<BlockPos> pallidiumTops)
	{
		SDF cone1 = makeCone(0, 0.4F, 0.2F, -0.3F);
		SDF cone2 = makeCone(0.4F, 0.5F, 0.1F, -0.1F);
		SDF cone3 = makeCone(0.5F, 0.45F, 0.03F, 0.0F);
		SDF cone4 = makeCone(0.45F, 0, 0.02F, 0.03F);

		SDF coneBottom = new SDFSmoothUnion().setRadius(0.02F).setSourceA(cone1).setSourceB(cone2);
		SDF coneTop = new SDFSmoothUnion().setRadius(0.02F).setSourceA(cone3).setSourceB(cone4);
		SDF noise = new SDFRadialNoiseMap().setSeed(noiseSeed)
				.setRadius(0.5F)
				.setIntensity(noiseIntensity)
				.setSource(coneTop);
		SDF island = new SDFSmoothUnion().setRadius(0.01F).setSourceA(noise).setSourceB(coneBottom);
		SDF scaled = new SDFScale3D().setScale(scaleX, scaleY, scaleZ).setSource(island);

		OpenSimplexNoise warpX = new OpenSimplexNoise(((long) noiseSeed) ^ 0x51AB_11E5L);
		OpenSimplexNoise warpZ = new OpenSimplexNoise(((long) noiseSeed) ^ 0x0FF5_E7C0L);
		float warpAmp = radius * 0.35F;
		SDF warped = new SDFCoordModify().setFunction((p) -> {
			float wx = (float) warpX.eval(p.x() * 0.22, p.z() * 0.22) * warpAmp;
			float wz = (float) warpZ.eval(p.x() * 0.22, p.z() * 0.22) * warpAmp;
			p.set(p.x() + wx, p.y(), p.z() + wz);
		}).setSource(scaled);
		warped.setReplaceFunction((state) -> {
			Material material = state.getMaterial();
			return material == Material.AIR || material == Material.WATER || material.isReplaceable();
		});

		return flowerIslets
				? warped.addPostProcess((info) -> flowerCoat(info, random, pallidiumTops))
				: warped.addPostProcess((info) -> waterfallCoat(info, random));
	}

	private static SDF makeCone(float radiusBottom, float radiusTop, float height, float minY)
	{
		float hh = height * 0.5F;
		SDF sdf = new SDFCappedCone().setHeight(hh).setRadius1(radiusBottom).setRadius2(radiusTop).setBlock(END_STONE);
		return new SDFTranslate().setTranslate(0, minY + hh, 0).setSource(sdf);
	}

	private static boolean isAir(IBlockState state)
	{
		return state.getMaterial() == Material.AIR;
	}

	private static IBlockState waterfallCoat(PosInfo info, Random random)
	{
		IBlockState state = info.getState();
		if (state.getBlock() != Blocks.END_STONE)
		{
			return state;
		}
		if (isAir(info.getStateUp()))
		{
			return END_MOSS;
		}
		if (isAir(info.getStateDown()) && inUndersidePatch(info.getPos(), random, 0.55F, 0.05F))
		{
			hangStalactite(info, random);
		}
		return state;
	}

	private static boolean inUndersidePatch(BlockPos pos, Random random, float inChance, float outChance)
	{
		boolean inPatch = UNDERSIDE_PATCH.eval(pos.getX() * PATCH_FREQ, pos.getZ() * PATCH_FREQ) > PATCH_THRESHOLD;
		return random.nextFloat() < (inPatch ? inChance : outChance);
	}

	private static void hangStalactite(PosInfo info, Random random)
	{
		int length = ModMathHelper.randRange(2, 5, random);
		BlockPos base = info.getPos();
		for (int k = 1; k <= length; k++)
		{
			int size = MathHelper.clamp(length - k, 0, 7);
			info.setBlockPos(base.down(k),
					ModBlocks.END_STONE_STALACTITE.getDefaultState()
							.withProperty(StalactiteBlock.SIZE, size)
							.withProperty(StalactiteBlock.IS_FLOOR, false));
		}
	}

	private static IBlockState flowerCoat(PosInfo info, Random random, List<BlockPos> pallidiumTops)
	{
		IBlockState state = info.getState();
		if (state.getBlock() != Blocks.END_STONE)
		{
			return state;
		}
		if (isAir(info.getStateUp()))
		{
			if (random.nextFloat() < 0.55F)
			{
				return SANGNUM;
			}
			pallidiumTops.add(new BlockPos(info.getPos()));
			info.setBlockPos(info.getPos().down(), UMBRALITH);
			float p = random.nextFloat();
			if (p < 0.5F) return PALLIDIUM_FULL;
			if (p < 0.8F) return PALLIDIUM_HEAVY;
			if (p < 0.93F) return PALLIDIUM_THIN;
			return PALLIDIUM_TINY;
		}
		if (isAir(info.getStateDown()) && inUndersidePatch(info.getPos(), random, 0.7F, 0.08F))
		{
			hangVineStrand(info, random);
		}
		return state;
	}

	private static void hangVineStrand(PosInfo info, Random random)
	{
		int length = ModMathHelper.randRange(3, 10, random);
		net.minecraft.block.Block vine = pickVine(random);
		BlockPos base = info.getPos();
		for (int k = 1; k <= length; k++)
		{
			TripleShape shape = (k == length) ? TripleShape.BOTTOM : (k == 1 ? TripleShape.TOP : TripleShape.MIDDLE);
			info.setBlockPos(base.down(k),
					vine.getDefaultState().withProperty(EndVineBlock.SHAPE, shape));
		}
	}

	private static net.minecraft.block.Block pickVine(Random random)
	{
		float p = random.nextFloat();
		if (p < 0.5F) return ModBlocks.BULB_VINE;
		if (p < 0.75F) return ModBlocks.TWISTED_VINE;
		return ModBlocks.JUNGLE_VINE;
	}
}
