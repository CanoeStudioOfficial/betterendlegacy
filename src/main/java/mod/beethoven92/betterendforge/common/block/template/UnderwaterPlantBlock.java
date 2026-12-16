package mod.beethoven92.betterendforge.common.block.template;

import java.util.Random;

import com.canoestudio.retrofuturecore.waterlog.Waterloggable;
import git.jbredwards.fluidlogged_api.api.block.IFluidloggable;

import mod.beethoven92.betterendforge.common.init.ModBlocks;
import mod.beethoven92.betterendforge.common.init.ModTags;
import mod.beethoven92.betterendforge.common.integration.WaterlogCompat;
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
import net.minecraftforge.fml.common.Optional;

@Optional.InterfaceList({
		@Optional.Interface(iface = "com.canoestudio.retrofuturecore.waterlog.Waterloggable", modid = "retrofuturecore", striprefs = true),
		@Optional.Interface(iface = "git.jbredwards.fluidlogged_api.api.block.IFluidloggable", modid = "fluidlogged_api", striprefs = true)
})
public class UnderwaterPlantBlock extends BlockBush implements IGrowable, IShearable, Waterloggable, IFluidloggable {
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
		IBlockState down = worldIn.getBlockState(pos.down());
		return isTerrain(down) && WaterlogCompat.hasWater(worldIn, pos);
	}

	protected boolean isTerrain(IBlockState state) {
		return ModTags.END_GROUND.contains(state.getBlock()) || state.getBlock() == ModBlocks.ENDSTONE_DUST;
	}

	@Override
	public void onBlockPlacedBy(World worldIn, BlockPos currentPos, IBlockState stateIn, EntityLivingBase placer, ItemStack stack){
		if (!this.canPlaceBlockAt(worldIn, currentPos)) {
			worldIn.destroyBlock(currentPos, true);
			worldIn.setBlockState(currentPos, Blocks.WATER.getDefaultState());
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
		return com.google.common.collect.Lists.newArrayList(new ItemStack(Item.getItemFromBlock(this)));
	}
}
