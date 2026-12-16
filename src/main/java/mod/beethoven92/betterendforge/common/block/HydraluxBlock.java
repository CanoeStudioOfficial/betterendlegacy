package mod.beethoven92.betterendforge.common.block;

import mod.beethoven92.betterendforge.common.block.BlockProperties.HydraluxShape;
import mod.beethoven92.betterendforge.common.block.template.UnderwaterPlantBlock;
import mod.beethoven92.betterendforge.common.init.ModBlocks;
import mod.beethoven92.betterendforge.common.init.ModItems;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyEnum;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.NonNullList;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

public class HydraluxBlock extends UnderwaterPlantBlock {
	public static final PropertyEnum<HydraluxShape> SHAPE = PropertyEnum.create("shape", HydraluxShape.class);

	public HydraluxBlock() {
		super(Material.PLANTS);
		this.setDefaultState(this.blockState.getBaseState().withProperty(SHAPE, HydraluxShape.ROOTS));
	}

	@Override
	protected BlockStateContainer createBlockState() {
		return new BlockStateContainer(this, SHAPE);
	}

	@Override
	public IBlockState getStateFromMeta(int meta) {
		HydraluxShape[] shapes = HydraluxShape.values();
		return this.getDefaultState().withProperty(SHAPE, shapes[Math.max(0, Math.min(shapes.length - 1, meta))]);
	}

	@Override
	public int getMetaFromState(IBlockState state) {
		return state.getValue(SHAPE).ordinal();
	}

	@Override
	public boolean canPlaceBlockAt(World worldIn, BlockPos pos) {
		IBlockState state = worldIn.getBlockState(pos);
		HydraluxShape shape = state.getBlock() == this ? state.getValue(SHAPE) : HydraluxShape.ROOTS;
		IBlockState down = worldIn.getBlockState(pos.down());
		if (shape == HydraluxShape.FLOWER_BIG_TOP || shape == HydraluxShape.FLOWER_SMALL_TOP) {
			return down.getBlock() == this;
		} else if (shape == HydraluxShape.ROOTS) {
			return down.getBlock() == ModBlocks.SULPHURIC_ROCK.stone && worldIn.getBlockState(pos.up()).getBlock() == this;
		} else {
			return down.getBlock() == this && worldIn.getBlockState(pos.up()).getBlock() == this;
		}
	}

	@Override
	protected IBlockState getInvalidReplacement(World worldIn, BlockPos pos, IBlockState state) {
		if (state.getBlock() == this) {
			HydraluxShape shape = state.getValue(SHAPE);
			if (shape == HydraluxShape.FLOWER_BIG_TOP || shape == HydraluxShape.FLOWER_SMALL_TOP) {
				return Blocks.AIR.getDefaultState();
			}
		}
		return Blocks.WATER.getDefaultState();
	}

	/**
	 * 与 26.3 的战利品表一致：花的下半节掉 1-4 片花瓣，根掉 1-2 个海德拉勒克斯苗，其余不掉。
	 * 该方块本身没有对应物品（ModBlocks.HYDRALUX 注册时不带 ItemBlock），
	 * 所以走默认掉落什么都不会掉。
	 */
	@Override
	public void getDrops(NonNullList<ItemStack> drops, IBlockAccess world, BlockPos pos, IBlockState state, int fortune) {
		HydraluxShape shape = state.getValue(SHAPE);
		if (shape == HydraluxShape.FLOWER_BIG_BOTTOM || shape == HydraluxShape.FLOWER_SMALL_BOTTOM) {
			drops.add(new ItemStack(ModItems.HYDRALUX_PETAL, 1 + RANDOM.nextInt(4)));
		} else if (shape == HydraluxShape.ROOTS) {
			drops.add(new ItemStack(ModBlocks.HYDRALUX_SAPLING, 1 + RANDOM.nextInt(2)));
		}
	}

	@Override
	public ItemStack getPickBlock(IBlockState state, RayTraceResult target, World world, BlockPos pos, EntityPlayer player) {
		return new ItemStack(ModBlocks.HYDRALUX_SAPLING);
	}
}
