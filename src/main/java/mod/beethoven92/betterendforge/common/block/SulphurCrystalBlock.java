package mod.beethoven92.betterendforge.common.block;

import java.util.EnumMap;
import java.util.Random;

import com.canoestudio.retrofuturecore.waterlog.Waterloggable;
import com.google.common.collect.Maps;
import git.jbredwards.fluidlogged_api.api.block.IFluidloggable;

import mod.beethoven92.betterendforge.common.block.template.AttachedBlock;
import mod.beethoven92.betterendforge.common.init.ModBlocks;
import mod.beethoven92.betterendforge.common.init.ModItems;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyInteger;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.BlockRenderLayer;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

@net.minecraftforge.fml.common.Optional.InterfaceList({
		@net.minecraftforge.fml.common.Optional.Interface(iface = "com.canoestudio.retrofuturecore.waterlog.Waterloggable", modid = "retrofuturecore", striprefs = true),
		@net.minecraftforge.fml.common.Optional.Interface(iface = "git.jbredwards.fluidlogged_api.api.block.IFluidloggable", modid = "fluidlogged_api", striprefs = true)
})
public class SulphurCrystalBlock extends AttachedBlock implements Waterloggable, IFluidloggable {
	private static final EnumMap<EnumFacing, AxisAlignedBB> BOUNDING_SHAPES = Maps.newEnumMap(EnumFacing.class);
	public static final int MAX_AGE = 2;
	public static final PropertyInteger AGE = PropertyInteger.create("age", 0, MAX_AGE);
	/** 4 位 metadata 装不下 facing(6 种) × age(3 种) = 18 种组合，因此只用最高位保存"已长成"，低 3 位保存朝向。 */
	private static final int GROWN_META_BIT = 8;

	static {
		BOUNDING_SHAPES.put(EnumFacing.UP, new AxisAlignedBB(0.125, 0.0, 0.125, 0.875, 0.5, 0.875));
		BOUNDING_SHAPES.put(EnumFacing.DOWN, new AxisAlignedBB(0.125, 0.5, 0.125, 0.875, 1.0, 0.875));
		BOUNDING_SHAPES.put(EnumFacing.NORTH, new AxisAlignedBB(0.125, 0.125, 0.5, 0.875, 0.875, 1.0));
		BOUNDING_SHAPES.put(EnumFacing.SOUTH, new AxisAlignedBB(0.125, 0.125, 0.0, 0.875, 0.875, 0.5));
		BOUNDING_SHAPES.put(EnumFacing.WEST, new AxisAlignedBB(0.5, 0.125, 0.125, 1.0, 0.875, 0.875));
		BOUNDING_SHAPES.put(EnumFacing.EAST, new AxisAlignedBB(0.0, 0.125, 0.125, 0.5, 0.875, 0.875));
	}

	public SulphurCrystalBlock() {
		super(Material.ROCK);
		this.setTickRandomly(true);
	}

	@Override
	public AxisAlignedBB getBoundingBox(IBlockState state, IBlockAccess source, BlockPos pos) {
		return BOUNDING_SHAPES.get(state.getValue(FACING));
	}

	@Override
	protected boolean canPlaceBlock(World worldIn, BlockPos pos, EnumFacing direction)
	{
		BlockPos blockPos = pos.offset(direction.getOpposite());
		return worldIn.getBlockState(blockPos).getBlock() == ModBlocks.BRIMSTONE;
	}


	@Override
	public int getMetaFromState(IBlockState state) {
		int meta = state.getValue(FACING).getIndex();
		if (state.getValue(AGE) == MAX_AGE) {
			meta |= GROWN_META_BIT;
		}
		return meta;
	}

	@Override
	public IBlockState getStateFromMeta(int meta) {
		EnumFacing facing = EnumFacing.byIndex(meta & 7);
		int age = (meta & GROWN_META_BIT) != 0 ? MAX_AGE : 0;
		return this.getDefaultState().withProperty(FACING, facing).withProperty(AGE, age);
	}

	@Override
	protected BlockStateContainer createBlockState() {
		return new BlockStateContainer(this, FACING, AGE);
	}

	/**
	 * 只有长成的晶体（age == MAX_AGE）会掉落晶硫，未长成的按原版只吃精准采集的自身掉落。
	 * 原来这里比较的是 {@code AGE == 3}，而 age 属性的上限是 2，条件永远不成立，导致晶体从不掉落。
	 */
	public int quantityDropped(IBlockState state, int fortune, Random random)
	{
		if(state.getValue(AGE) == MAX_AGE) {
			return 1 + random.nextInt(3) + random.nextInt(fortune + 1);
		}else {
			return 0;
		}
	}
	protected ItemStack getSilkTouchDrop(IBlockState state)
	{
		return new ItemStack(this, 1, 0);
	}

	public Item getItemDropped(IBlockState state, Random rand, int fortune)
	{
		return ModItems.CRYSTALLINE_SULPHUR;
	}

	@SideOnly(Side.CLIENT)
	public BlockRenderLayer getRenderLayer()
	{
		return BlockRenderLayer.CUTOUT_MIPPED;
	}

	@Override
	public boolean isOpaqueCube(IBlockState state) {
		return false;
	}

	@Override
	public boolean isFullCube(IBlockState state) {
		return false;
	}
}
