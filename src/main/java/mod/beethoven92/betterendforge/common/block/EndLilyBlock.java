package mod.beethoven92.betterendforge.common.block;

import mod.beethoven92.betterendforge.common.block.BlockProperties.TripleShape;
import mod.beethoven92.betterendforge.common.block.template.UnderwaterPlantBlock;
import mod.beethoven92.betterendforge.common.init.ModBlocks;
import mod.beethoven92.betterendforge.common.init.ModItems;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyEnum;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import javax.annotation.Nullable;
import java.util.Random;

public class EndLilyBlock extends UnderwaterPlantBlock
{
	public static final PropertyEnum<TripleShape> SHAPE = BlockProperties.TRIPLE_SHAPE;
	private static final AxisAlignedBB SHAPE_BOTTOM = new AxisAlignedBB(4D/16D, 0D/16D, 4D/16D, 12D/16D, 16D/16D, 12D/16D);
	private static final AxisAlignedBB SHAPE_TOP = new AxisAlignedBB(2D/16D, 0D/16D, 2D/16D, 14D/16D, 6D/16D, 14D/16D);
	
	public EndLilyBlock()
	{
		super(Material.PLANTS);
	}

	@Override
	public int getLightValue(IBlockState state, IBlockAccess world, BlockPos pos) {
		return state.getValue(EndLilyBlock.SHAPE) == TripleShape.TOP ? 13 : 0;
	}

	@Override
	public AxisAlignedBB getBoundingBox(IBlockState state, IBlockAccess source, BlockPos pos) {
		Vec3d vec3d = state.getOffset(source, pos);
		AxisAlignedBB shape = state.getValue(SHAPE) == TripleShape.TOP ? SHAPE_TOP : SHAPE_BOTTOM;
		return shape.offset(vec3d.x, vec3d.y, vec3d.z);
	}

	@Override
	public boolean canPlaceBlockAt(World worldIn, BlockPos pos) {
		IBlockState state = worldIn.getBlockState(pos);
		TripleShape shape = state.getBlock() == this ? state.getValue(SHAPE) : TripleShape.BOTTOM;
		if (shape == TripleShape.TOP)
		{
			return worldIn.getBlockState(pos.down()).getBlock() == this;
		}
		else if (shape == TripleShape.BOTTOM)
		{
			return isTerrain(worldIn.getBlockState(pos.down()));
		}
		else
		{
			IBlockState up = worldIn.getBlockState(pos.up());
			IBlockState down = worldIn.getBlockState(pos.down());
			return up.getBlock() == this && down.getBlock() == this;
		}
	}

	@Override
	protected IBlockState getInvalidReplacement(World worldIn, BlockPos pos, IBlockState state) {
		return state.getBlock() == this && state.getValue(SHAPE) == TripleShape.TOP
				? Blocks.AIR.getDefaultState()
				: Blocks.WATER.getDefaultState();
	}

	@Override
	public void onBlockPlacedBy(World worldIn, BlockPos currentPos, IBlockState stateIn, EntityLivingBase placer, ItemStack stack) {
		if (!canPlaceBlockAt(worldIn, currentPos))
		{
			worldIn.setBlockState(currentPos, stateIn.getValue(SHAPE) == TripleShape.TOP ? Blocks.AIR.getDefaultState() : Blocks.WATER.getDefaultState());
		}
		else
		{
			worldIn.setBlockState(currentPos, stateIn);
		}
	}

	@Override
	protected BlockStateContainer createBlockState() {
		return new BlockStateContainer(this, SHAPE);
	}

//	@Override
//	public FluidState getFluidState(IBlockState state)
//	{
//		return state.get(SHAPE) == TripleShape.TOP ? Fluids.EMPTY.getDefaultState() : Fluids.WATER.getStillFluidState(false);
//	}
//


	/**
	 * 与 26.3 的战利品表一致：只有最顶上一节掉落 1-2 片叶子 + 1-2 个种子，其余各节不掉落。
	 */
	@Override
	public void harvestBlock(World worldIn, EntityPlayer player, BlockPos pos, IBlockState state, @Nullable TileEntity te, ItemStack stack)
	{
		if (!worldIn.isRemote && state.getValue(EndLilyBlock.SHAPE) == TripleShape.TOP)
		{
			spawnAsEntity(worldIn, pos, new ItemStack(ModItems.END_LILY_LEAF, 1 + worldIn.rand.nextInt(2), 0));
			spawnAsEntity(worldIn, pos, new ItemStack(ModBlocks.END_LILY_SEED, 1 + worldIn.rand.nextInt(2), 0));
		}
	}

	/**
	 * 与 26.3 的 end_lily 战利品表一致：仅 TOP 掉落 1-2 片叶子 + 1-2 个种子。
	 * 失去支撑被 validateSurvival 连锁移除时也走这里，因此不能用默认空掉落。
	 */
	@Override
	public void getDrops(net.minecraft.util.NonNullList<ItemStack> drops, IBlockAccess world, BlockPos pos, IBlockState state, int fortune)
	{
		if (state.getValue(SHAPE) == TripleShape.TOP)
		{
			Random rand = world instanceof World && ((World) world).rand != null ? ((World) world).rand : RANDOM;
			drops.add(new ItemStack(ModItems.END_LILY_LEAF, 1 + rand.nextInt(2), 0));
			drops.add(new ItemStack(ModBlocks.END_LILY_SEED, 1 + rand.nextInt(2), 0));
		}
	}

	/** 该方块本身没有物品，中键选取必须回落到种子（与 26.3 的 getCloneItemStack 一致）。 */
	@Override
	public ItemStack getPickBlock(IBlockState state, RayTraceResult target, World world, BlockPos pos, EntityPlayer player) {
		return new ItemStack(ModBlocks.END_LILY_SEED);
	}
}
