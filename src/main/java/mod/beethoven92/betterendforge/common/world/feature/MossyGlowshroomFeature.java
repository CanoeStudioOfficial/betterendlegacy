package mod.beethoven92.betterendforge.common.world.feature;

import java.util.List;
import java.util.Random;
import java.util.function.Function;

import mod.beethoven92.betterendforge.common.block.MossyGlowshroomCapBlock;
import mod.beethoven92.betterendforge.common.block.template.FurBlock;
import mod.beethoven92.betterendforge.common.init.ModBlocks;
import mod.beethoven92.betterendforge.common.init.ModTags;
import mod.beethoven92.betterendforge.common.util.BlockHelper;
import mod.beethoven92.betterendforge.common.util.ModMathHelper;
import mod.beethoven92.betterendforge.common.util.SplineHelper;
import mod.beethoven92.betterendforge.common.util.sdf.SDF;
import mod.beethoven92.betterendforge.common.util.sdf.operator.SDFBinary;
import mod.beethoven92.betterendforge.common.util.sdf.operator.SDFCoordModify;
import mod.beethoven92.betterendforge.common.util.sdf.operator.SDFFlatWave;
import mod.beethoven92.betterendforge.common.util.sdf.operator.SDFScale;
import mod.beethoven92.betterendforge.common.util.sdf.operator.SDFScale3D;
import mod.beethoven92.betterendforge.common.util.sdf.operator.SDFSmoothUnion;
import mod.beethoven92.betterendforge.common.util.sdf.operator.SDFSubtraction;
import mod.beethoven92.betterendforge.common.util.sdf.operator.SDFTranslate;
import mod.beethoven92.betterendforge.common.util.sdf.operator.SDFUnion;
import mod.beethoven92.betterendforge.common.util.sdf.primitive.SDFCappedCone;
import mod.beethoven92.betterendforge.common.util.sdf.primitive.SDFPrimitive;
import mod.beethoven92.betterendforge.common.util.sdf.primitive.SDFSphere;
import mod.beethoven92.betterendforge.common.util.sdf.vector.Vector3f;
import mod.beethoven92.betterendforge.common.world.generator.OpenSimplexNoise;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.gen.feature.WorldGenerator;

public class MossyGlowshroomFeature extends WorldGenerator
{
	private static final Function<IBlockState, Boolean> REPLACE;
	private static final Vector3f CENTER = new Vector3f();
	private static final SDFBinary FUNCTION;
	private static final SDFTranslate HEAD_POS;
	private static final SDFFlatWave ROOTS_ROT;
	
	private static final SDFPrimitive CONE1;
	private static final SDFPrimitive CONE2;
	private static final SDFPrimitive CONE_GLOW;
	private static final SDFPrimitive ROOTS;

	public MossyGlowshroomFeature(){
		super();
	}

	public MossyGlowshroomFeature(boolean notify){
		super(notify);
	}
	
	static 
	{
		SDFCappedCone cone1 = new SDFCappedCone().setHeight(2.5F).setRadius1(1.5F).setRadius2(2.5F);
		SDFCappedCone cone2 = new SDFCappedCone().setHeight(3F).setRadius1(2.5F).setRadius2(13F);
		SDF posedCone2 = new SDFTranslate().setTranslate(0, 5, 0).setSource(cone2);
		SDF posedCone3 = new SDFTranslate().setTranslate(0, 12F, 0).setSource(new SDFScale().setScale(2).setSource(cone2));
		SDF upCone = new SDFSubtraction().setSourceA(posedCone2).setSourceB(posedCone3);
		SDF wave = new SDFFlatWave().setRaysCount(12).setIntensity(1.3F).setSource(upCone);
		SDF cones = new SDFSmoothUnion().setRadius(3).setSourceA(cone1).setSourceB(wave);
		
		CONE1 = cone1;
		CONE2 = cone2;
		
		SDF innerCone = new SDFTranslate().setTranslate(0, 1.25F, 0).setSource(upCone);
		innerCone = new SDFScale3D().setScale(1.2F, 1F, 1.2F).setSource(innerCone);
		cones = new SDFUnion().setSourceA(cones).setSourceB(innerCone);
		
		SDF glowCone = new SDFCappedCone().setHeight(3F).setRadius1(2F).setRadius2(12.5F);
		CONE_GLOW = (SDFPrimitive) glowCone;
		glowCone = new SDFTranslate().setTranslate(0, 4.25F, 0).setSource(glowCone);
		glowCone = new SDFSubtraction().setSourceA(glowCone).setSourceB(posedCone3);
		
		cones = new SDFUnion().setSourceA(cones).setSourceB(glowCone);
		
		OpenSimplexNoise noise = new OpenSimplexNoise(1234);
		cones = new SDFCoordModify().setFunction((pos) -> {
			float dist = ModMathHelper.length(pos.getX(), pos.getZ());
			float y = pos.getY() + (float) noise.eval(pos.getX() * 0.1 + CENTER.getX(), pos.getZ() * 0.1 + CENTER.getZ()) * dist * 0.3F - dist * 0.15F;
			pos.set(pos.getX(), y, pos.getZ());
		}).setSource(cones);
		
		HEAD_POS = (SDFTranslate) new SDFTranslate().setSource(new SDFTranslate().setTranslate(0, 2.5F, 0).setSource(cones));
		
		SDF roots = new SDFSphere().setRadius(4F);
		ROOTS = (SDFPrimitive) roots;
		roots = new SDFScale3D().setScale(1, 0.7F, 1).setSource(roots);
		ROOTS_ROT = (SDFFlatWave) new SDFFlatWave().setRaysCount(5).setIntensity(1.5F).setSource(roots);
		
		FUNCTION = new SDFSmoothUnion().setRadius(4).setSourceB(new SDFUnion().setSourceA(HEAD_POS).setSourceB(ROOTS_ROT));
		
		REPLACE = (state) -> {
			if (ModTags.END_GROUND.contains(state.getBlock()))
			{
				return true;
			}
			if (state.getMaterial().equals(Material.PLANTS)) 
			{
				return true;
			}
			return state.getMaterial().isReplaceable();
		};
	}
	
	/**
	 * 与 26.3 EndTags.SURVIVES_ON_MOSS_OR_MYCELIUM 一致：末地苔藓/菌丝，以及花岛上的 sangnum / pallidium。
	 */
	public static boolean isValidSoil(IBlockState state)
	{
		if (state == null) return false;
		return isFlowerIsletSoil(state) || state.getBlock() == ModBlocks.END_MOSS || state.getBlock() == ModBlocks.END_MYCELIUM;
	}

	private static boolean isFlowerIsletSoil(IBlockState state)
	{
		net.minecraft.block.Block block = state.getBlock();
		return block == ModBlocks.SANGNUM
				|| block == ModBlocks.PALLIDIUM_FULL
				|| block == ModBlocks.PALLIDIUM_HEAVY
				|| block == ModBlocks.PALLIDIUM_THIN
				|| block == ModBlocks.PALLIDIUM_TINY;
	}

	@Override
	public boolean generate(World world, Random random, BlockPos blockPos) 
	{
		IBlockState down = world.getBlockState(blockPos.down());
		if (down.getBlock()!= (ModBlocks.END_MYCELIUM) && down.getBlock()!=(ModBlocks.END_MOSS))
		{
			return false;
		}
		return generateInner(world, random, blockPos);
	}

	/**
	 * 26.3 里由 GrowableFeature#grow 处理树苗：允许在完整 SURVIVES_ON_MOSS_OR_MYCELIUM 标签上生长，
	 * 而自然世界生成仍只允许末地苔藓/菌丝。
	 */
	public boolean growFromSapling(World world, Random random, BlockPos blockPos)
	{
		if (!isValidSoil(world.getBlockState(blockPos.down())))
		{
			return false;
		}
		return generateInner(world, random, blockPos);
	}

	private boolean generateInner(World world, Random random, BlockPos blockPos)
	{
		CONE1.setBlock(ModBlocks.MOSSY_GLOWSHROOM_CAP);
		CONE2.setBlock(ModBlocks.MOSSY_GLOWSHROOM_CAP);
		CONE_GLOW.setBlock(ModBlocks.MOSSY_GLOWSHROOM_HYMENOPHORE);
		ROOTS.setBlock(ModBlocks.MOSSY_GLOWSHROOM.bark);
		
		float height = ModMathHelper.randRange(10F, 25F, random);
		int count = MathHelper.floor(height / 4);
		List<Vector3f> spline = SplineHelper.makeSpline(0, 0, 0, 0, height, 0, count);
		SplineHelper.offsetParts(spline, random, 1F, 0, 1F);
		SDF sdf = SplineHelper.buildSDF(spline, 2.1F, 1.5F, (pos) -> {
			return ModBlocks.MOSSY_GLOWSHROOM.log.getDefaultState();
		});
		Vector3f pos = spline.get(spline.size() - 1);
		float scale = ModMathHelper.randRange(0.75F, 1.1F, random);
		
		if (!SplineHelper.canGenerate(spline, scale, blockPos, world, REPLACE)) 
		{
			return false;
		}
		world.setBlockState(blockPos, Blocks.AIR.getDefaultState(), 2);
		
		CENTER.set(blockPos.getX(), 0, blockPos.getZ());
		HEAD_POS.setTranslate(pos.getX(), pos.getY(), pos.getZ());
		ROOTS_ROT.setAngle(random.nextFloat() * ModMathHelper.PI2);
		FUNCTION.setSourceA(sdf);
	
		new SDFScale().setScale(scale)
				.setSource(FUNCTION)
				.setReplaceFunction(REPLACE)
				.addPostProcess((info) -> {
					if (ModBlocks.MOSSY_GLOWSHROOM.isTreeLog(info.getState())) 
					{
						if (random.nextBoolean() && info.getStateUp().getBlock() == ModBlocks.MOSSY_GLOWSHROOM_CAP) 
						{
							info.setState(ModBlocks.MOSSY_GLOWSHROOM_CAP.getDefaultState().withProperty(MossyGlowshroomCapBlock.TRANSITION, true));
							return info.getState();
						}
						else if (!ModBlocks.MOSSY_GLOWSHROOM.isTreeLog(info.getStateUp()) || !ModBlocks.MOSSY_GLOWSHROOM.isTreeLog(info.getStateDown()))
						{
							info.setState(ModBlocks.MOSSY_GLOWSHROOM.bark.getDefaultState());
							return info.getState();
						}
					}
					else if (info.getState().getBlock() == ModBlocks.MOSSY_GLOWSHROOM_CAP)
					{
						if (ModBlocks.MOSSY_GLOWSHROOM.isTreeLog(info.getStateDown().getBlock())) 
						{
							info.setState(ModBlocks.MOSSY_GLOWSHROOM_CAP.getDefaultState().withProperty(MossyGlowshroomCapBlock.TRANSITION, true));
							return info.getState();
						}
						
						info.setState(ModBlocks.MOSSY_GLOWSHROOM_CAP.getDefaultState());
						return info.getState();
					}
					else if (info.getState().getBlock() == ModBlocks.MOSSY_GLOWSHROOM_HYMENOPHORE) 
					{
						for (EnumFacing dir: BlockHelper.HORIZONTAL_DIRECTIONS)
						{
							if (info.getState(dir) == Blocks.AIR.getDefaultState()) 
							{
								info.setBlockPos(info.getPos().offset(dir), ModBlocks.MOSSY_GLOWSHROOM_FUR.getDefaultState().withProperty(FurBlock.FACING, dir));
							}
						}
						
						if (info.getStateDown().getBlock() != ModBlocks.MOSSY_GLOWSHROOM_HYMENOPHORE) 
						{
							info.setBlockPos(info.getPos().down(), ModBlocks.MOSSY_GLOWSHROOM_FUR.getDefaultState().withProperty(FurBlock.FACING, EnumFacing.DOWN));
						}
					}
					return info.getState();
				})
				.fillRecursive(world, blockPos);
		EndTreeHelper.waterlogSubmerged(world, blockPos, 26);
		
		return true;
	}
}
