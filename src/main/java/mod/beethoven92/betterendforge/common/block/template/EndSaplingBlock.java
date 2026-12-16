package mod.beethoven92.betterendforge.common.block.template;

import java.util.Random;

import mod.beethoven92.betterendforge.common.init.ModTags;
import net.minecraft.block.Block;
import net.minecraft.block.BlockBush;
import net.minecraft.block.IGrowable;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyInteger;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraft.world.gen.feature.WorldGenerator;

public abstract class EndSaplingBlock extends BlockBush implements IGrowable {
	private static final AxisAlignedBB SHAPE = new AxisAlignedBB(4D/16D, 0D/16D, 4D/16D, 12D/16D, 14D/16D, 12D/16D);
	public static final PropertyInteger AGE = PropertyInteger.create("age", 0, 3);

	public EndSaplingBlock(Material material) {
		super(material);
		setSoundType(SoundType.PLANT);
		this.setDefaultState(this.blockState.getBaseState().withProperty(AGE, 0));
	}

	protected abstract WorldGenerator getFeature();

	@Override
	public boolean canPlaceBlockAt(World worldIn, BlockPos pos) {
		return ModTags.END_GROUND.contains(worldIn.getBlockState(pos.down()).getBlock()) && canBlockStay(worldIn, pos, this.getDefaultState());
	}

	@Override
	public void onBlockPlacedBy(World worldIn, BlockPos currentPos, IBlockState stateIn, EntityLivingBase placer, ItemStack stack){
		if (!this.canPlaceBlockAt(worldIn, currentPos)) {
			worldIn.setBlockState(currentPos, Blocks.AIR.getDefaultState());
		}
	}

	/** 与 26.3 BCLib FeatureSaplingBlock 一致：骨粉成功率 45%。 */
	public static final float BONEMEAL_SUCCESS_CHANCE = 0.45F;

	@Override
	public void updateTick(World worldIn, BlockPos pos, IBlockState state, Random rand) {
		if (!worldIn.isAreaLoaded(pos, 1)) {
			return;
		}
		if (!canBlockStay(worldIn, pos, state)) {
			dropBlockAsItem(worldIn, pos, state, 0);
			worldIn.setBlockState(pos, Blocks.AIR.getDefaultState(), 3);
			return;
		}
		// 26.3 FeatureSaplingBlock#isRandomGrowthSuccess: 每随机刻 1/16 概率
		if (rand.nextInt(16) == 0) {
			advanceTree(worldIn, rand, pos, state);
		}
	}

	/**
	 * 26.3 SaplingBlock#advanceTree：STAGE 0 先推进到 STAGE 1，STAGE 1 才真正生成树特征。
	 */
	protected void advanceTree(World worldIn, Random rand, BlockPos pos, IBlockState state) {
		int age = state.getValue(AGE);
		if (age < 1) {
			worldIn.setBlockState(pos, state.withProperty(AGE, 1), 3);
		} else {
			doGrowFeature(worldIn, rand, pos, state);
		}
	}

	/**
	 * 26.3 FeatureSaplingBlock#doGrowFeature：先把树苗位置清空再生成特征；
	 * 若特征未能生成，则恢复树苗。
	 */
	protected boolean doGrowFeature(World worldIn, Random rand, BlockPos pos, IBlockState state) {
		worldIn.setBlockState(pos, Blocks.AIR.getDefaultState(), 2);
		if (growTree(worldIn, rand, pos)) {
			return true;
		}
		worldIn.setBlockState(pos, state, 2);
		return false;
	}

	/**
	 * 26.3 的 BoneMealItemMixin 对创造模式玩家跳过 STAGE 与成功率判定，直接生成树特征。
	 */
	public boolean growFeatureNow(World worldIn, BlockPos pos) {
		IBlockState state = worldIn.getBlockState(pos);
		if (!(state.getBlock() instanceof EndSaplingBlock)) {
			return false;
		}
		return doGrowFeature(worldIn, worldIn.rand, pos, state);
	}

	protected boolean growTree(World worldIn, Random rand, BlockPos pos) {
		return getFeature().generate(worldIn, rand, pos);
	}

	@Override
	public AxisAlignedBB getBoundingBox(IBlockState state, IBlockAccess source, BlockPos pos) {
		return SHAPE;
	}

	@Override
	public boolean canGrow(World worldIn, BlockPos pos, IBlockState state, boolean isClient) {
		return true;
	}

	@Override
	public boolean canUseBonemeal(World worldIn, Random rand, BlockPos pos, IBlockState state) {
		return true;
	}

	/**
	 * 骨粉：与 26.3 FeatureSaplingBlock 一致，45% 概率执行一次 advanceTree
	 * （STAGE 0→1，或 STAGE 1 时生成树特征）。
	 */
	@Override
	public void grow(World worldIn, Random rand, BlockPos pos, IBlockState state) {
		if (!worldIn.isAreaLoaded(pos, 1)) {
			return;
		}
		if (rand.nextFloat() < BONEMEAL_SUCCESS_CHANCE) {
			advanceTree(worldIn, rand, pos, state);
		}
	}

	@Override
	protected BlockStateContainer createBlockState() {
		return new BlockStateContainer(this, AGE);
	}

	@Override
	public IBlockState getStateFromMeta(int meta) {
		return this.getDefaultState().withProperty(AGE, meta);
	}

	@Override
	public int getMetaFromState(IBlockState state) {
		return state.getValue(AGE);
	}
}
