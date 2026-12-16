package mod.beethoven92.betterendforge.common.block.template;

import java.util.Random;

import com.canoestudio.retrofuturecore.waterlog.Waterloggable;

import mod.beethoven92.betterendforge.common.init.ModBlocks;
import mod.beethoven92.betterendforge.common.init.ModTags;
import com.canoestudio.retrofuturecore.waterlog.Waterlogging;
import net.minecraft.block.Block;
import net.minecraft.block.BlockBush;
import net.minecraft.block.IGrowable;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.IShearable;

public class UnderwaterPlantBlock extends BlockBush implements IGrowable, IShearable, Waterloggable {
	private static final AxisAlignedBB SHAPE = new AxisAlignedBB(4D/16D, 0D/16D, 4D/16D, 12D/16D, 14D/16D, 12D/16D);

	public UnderwaterPlantBlock(Material material) {
		super(material);
	}

	@Override
	public AxisAlignedBB getBoundingBox(IBlockState state, IBlockAccess source, BlockPos pos) {
		return SHAPE;
	}

	@Override
	public EnumOffsetType getOffsetType() {
		return EnumOffsetType.XZ;
	}

	@Override
	public boolean canPlaceBlockAt(World worldIn, BlockPos pos) {
		// 26.3 的 UnderwaterPlantBlock#canSurvive 里的水检查用的是方块自身的 getFluidState()，
		// 而该类恒返回 WATER 源，因此实际只校验下方是否为可生长地形。
		IBlockState down = worldIn.getBlockState(pos.down());
		return isTerrain(down);
	}

	protected boolean isTerrain(IBlockState state) {
		return ModTags.END_GROUND.contains(state.getBlock()) || state.getBlock() == ModBlocks.ENDSTONE_DUST;
	}

	private static final ThreadLocal<Boolean> PLACING_IN_WATER = ThreadLocal.withInitial(() -> Boolean.FALSE);

	@Override
	public IBlockState getStateForPlacement(World worldIn, BlockPos pos, EnumFacing facing, float hitX, float hitY, float hitZ, int meta, EntityLivingBase placer, net.minecraft.util.EnumHand hand) {
		PLACING_IN_WATER.set(worldIn.getBlockState(pos).getMaterial() == Material.WATER);
		return super.getStateForPlacement(worldIn, pos, facing, hitX, hitY, hitZ, meta, placer, hand);
	}

	@Override
	public void onBlockPlacedBy(World worldIn, BlockPos currentPos, IBlockState stateIn, EntityLivingBase placer, ItemStack stack){
		if (!this.canPlaceBlockAt(worldIn, currentPos)) {
			PLACING_IN_WATER.set(false);
			worldIn.destroyBlock(currentPos, true);
			worldIn.setBlockState(currentPos, Blocks.WATER.getDefaultState());
			return;
		}
		if (Boolean.TRUE.equals(PLACING_IN_WATER.get())) {
			PLACING_IN_WATER.set(false);
			if (!worldIn.isRemote && !Waterlogging.hasWater(worldIn, currentPos)) {
				// 放入流动/下落水时 RetroFutureCore 的 World 钩子只自动保留水源，这里补回含水，避免放置种子消耗水
				Waterlogging.setWater(worldIn, currentPos, true, 2);
			}
		}
	}

	@Override
	public void neighborChanged(IBlockState state, World worldIn, BlockPos pos, Block blockIn, BlockPos fromPos) {
		validateSurvival(worldIn, pos, state);
	}

	@Override
	public void updateTick(World worldIn, BlockPos pos, IBlockState state, Random rand) {
		validateSurvival(worldIn, pos, state);
	}

	@Override
	protected void checkAndDropBlock(World worldIn, BlockPos pos, IBlockState state) {
		// 存活校验交给 validateSurvival，避免 BlockBush 默认用草/泥土规则把末地水下植物全部破坏
	}

	protected boolean validateSurvival(World worldIn, BlockPos pos, IBlockState state) {
		if (worldIn.isRemote || !worldIn.isAreaLoaded(pos, 1)) {
			return true;
		}
		if (!this.canPlaceBlockAt(worldIn, pos)) {
			// 26.3 的 UnderwaterPlantBlock#tick 使用 world.destroyBlock(pos, true)，失去支撑时会掉落战利品。
			this.dropBlockAsItem(worldIn, pos, state, 0);
			worldIn.setBlockState(pos, getInvalidReplacement(worldIn, pos, state), 3);
			return false;
		}
		return true;
	}

	protected IBlockState getInvalidReplacement(World worldIn, BlockPos pos, IBlockState state) {
		return Blocks.WATER.getDefaultState();
	}

	@Override
	public boolean canGrow(World worldIn, BlockPos pos, IBlockState state, boolean isClient) {
		return false;
	}

	@Override
	public boolean canUseBonemeal(World worldIn, Random rand, BlockPos pos, IBlockState state) {
		return false;
	}

	@Override
	public void grow(World worldIn, Random rand, BlockPos pos, IBlockState state) {
	}

	@Override
	protected BlockStateContainer createBlockState() {
		return new BlockStateContainer(this);
	}

	@Override
	public IBlockState getStateFromMeta(int meta) {
		return this.getDefaultState();
	}

	@Override
	public int getMetaFromState(IBlockState state) {
		return 0;
	}

	@Override public boolean isShearable(ItemStack item, IBlockAccess world, BlockPos pos) { return true; }
	@Override
	public java.util.List<ItemStack> onSheared(ItemStack item, IBlockAccess world, BlockPos pos, int fortune) {
		// 26.3 的剪刀采集同样走战利品表；Hydralux 等没有对应物品的方块不能再用 Item.getItemFromBlock（会得到 AIR）。
		net.minecraft.util.NonNullList<ItemStack> drops = net.minecraft.util.NonNullList.create();
		this.getDrops(drops, world, pos, world.getBlockState(pos), fortune);
		return new java.util.ArrayList<>(drops);
	}
}
