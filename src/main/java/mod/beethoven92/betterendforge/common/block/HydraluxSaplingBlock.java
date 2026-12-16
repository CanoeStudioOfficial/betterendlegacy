package mod.beethoven92.betterendforge.common.block;

import java.util.Random;

import mod.beethoven92.betterendforge.common.block.BlockProperties.HydraluxShape;
import mod.beethoven92.betterendforge.common.block.template.PlantBlock;
import mod.beethoven92.betterendforge.common.block.template.UnderwaterPlantBlockWithAge;
import mod.beethoven92.betterendforge.common.init.ModBlocks;
import mod.beethoven92.betterendforge.common.util.GrowthPlacer;
import mod.beethoven92.betterendforge.common.util.ModMathHelper;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyEnum;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.BlockPos.MutableBlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import javax.annotation.Nullable;

public class HydraluxSaplingBlock extends UnderwaterPlantBlockWithAge {
	public HydraluxSaplingBlock() {
		super();
	}

	@Override
	public void doGrow(World world, Random random, BlockPos pos) {
		int h = ModMathHelper.randRange(4, 8, random);
		MutableBlockPos mut = new MutableBlockPos(pos);

		for (int i = 1; i < h; i++) {
			mut.setY(pos.getY() + i);
			net.minecraft.block.Block block = world.getBlockState(mut).getBlock();
			// 1.12 中流动水是独立方块；26.3 的 state.is(Blocks.WATER) 同时包含水源与流动水。
			if (block != Blocks.WATER && block != Blocks.FLOWING_WATER) {
				return;
			}
		}

		GrowthPlacer placer = new GrowthPlacer(world);
		mut.setY(pos.getY());
		IBlockState state = ModBlocks.HYDRALUX.getDefaultState();
		placer.set(pos, state.withProperty(HydraluxBlock.SHAPE, HydraluxShape.ROOTS));
		for (int i = 1; i < h - 2; i++) {
			mut.setY(pos.getY() + i);
			placer.set(mut, state.withProperty(HydraluxBlock.SHAPE, HydraluxShape.VINE));
		}

		mut.setY(mut.getY() + 1);
		boolean big = random.nextBoolean();
		placer.set(mut, state.withProperty(HydraluxBlock.SHAPE, big ? HydraluxShape.FLOWER_BIG_BOTTOM : HydraluxShape.FLOWER_SMALL_BOTTOM));

		mut.setY(mut.getY() + 1);
		placer.set(mut, state.withProperty(HydraluxBlock.SHAPE, big ? HydraluxShape.FLOWER_BIG_TOP : HydraluxShape.FLOWER_SMALL_TOP));
		placer.notifyNeighbours();
	}

	@Override
	protected boolean canSustainBush(IBlockState state) {
		return state.getBlock() == ModBlocks.SULPHURIC_ROCK.stone;
	}

	/**
	 * 26.3 的 HydraluxSaplingBlock 通过 SurvivesOnBlockTrait 只允许种在硫磺岩上。
	 */
	@Override
	protected boolean isTerrain(IBlockState state) {
		return state.getBlock() == ModBlocks.SULPHURIC_ROCK.stone;
	}

	@Override
	public boolean canGrow(World worldIn, BlockPos pos, IBlockState state, boolean isClient) {
		return true;
	}

	@Override
	public boolean canUseBonemeal(World worldIn, Random rand, BlockPos pos, IBlockState state) {
		return true;
	}
}
