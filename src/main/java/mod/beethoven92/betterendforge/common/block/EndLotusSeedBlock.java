package mod.beethoven92.betterendforge.common.block;

import java.util.Random;

import mod.beethoven92.betterendforge.common.block.BlockProperties.TripleShape;
import mod.beethoven92.betterendforge.common.block.template.UnderwaterPlantBlockWithAge;
import mod.beethoven92.betterendforge.common.init.ModBlocks;
import mod.beethoven92.betterendforge.common.init.ModTags;
import mod.beethoven92.betterendforge.common.integration.WaterlogCompat;
import mod.beethoven92.betterendforge.common.util.BlockHelper;
import mod.beethoven92.betterendforge.common.util.GrowthPlacer;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.BlockPos.MutableBlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

public class EndLotusSeedBlock extends UnderwaterPlantBlockWithAge
{
	private static final AxisAlignedBB SHAPE = new AxisAlignedBB(0.25D, 0.0D, 0.25D, 0.75D, 0.875D, 0.75D);

	public EndLotusSeedBlock()
	{
		super();
		this.setDefaultState(this.blockState.getBaseState().withProperty(AGE, 0));
	}

	@Override
	public AxisAlignedBB getBoundingBox(IBlockState state, IBlockAccess source, BlockPos pos)
	{
		return SHAPE;
	}

	@Override
	protected boolean isTerrain(IBlockState state)
	{
		return ModTags.END_GROUND.contains(state.getBlock()) || state.getBlock() == ModBlocks.ENDSTONE_DUST;
	}

	@Override
	public void doGrow(World worldIn, Random rand, BlockPos pos)
	{
		generate(worldIn, rand, pos);
	}

	public boolean searchForAirAbove(World worldIn, BlockPos pos)
	{
		MutableBlockPos bpos = new MutableBlockPos(pos);
		while (WaterlogCompat.hasWaterSource(worldIn, bpos))
		{
			bpos.move(EnumFacing.UP);
		}
		return worldIn.isAirBlock(bpos) && worldIn.isAirBlock(bpos.up());
	}

	public void generate(World worldIn, Random rand, BlockPos pos)
	{
		if (searchForAirAbove(worldIn, pos))
		{
			GrowthPlacer placer = new GrowthPlacer(worldIn);
			IBlockState startLeaf = ModBlocks.END_LOTUS_STEM.getDefaultState().withProperty(EndLotusStemBlock.LEAF, true);
			// 1.12 的茎没有流体属性，原来这里的 withProperty(BlockLiquid.LEVEL, 0) 会直接抛
			// IllegalArgumentException（LEVEL 不在茎的 state 容器里），导致莲花长大时崩溃。
			IBlockState roots = ModBlocks.END_LOTUS_STEM.getDefaultState().withProperty(EndLotusStemBlock.SHAPE, TripleShape.BOTTOM);
			IBlockState stem = ModBlocks.END_LOTUS_STEM.getDefaultState();
			IBlockState flower = ModBlocks.END_LOTUS_FLOWER.getDefaultState();

			placer.set(pos, roots);
			MutableBlockPos bpos = new MutableBlockPos(pos);
			bpos.move(EnumFacing.UP);
			while (WaterlogCompat.hasWaterSource(worldIn, bpos))
			{
				placer.set(bpos, stem);
				bpos.move(EnumFacing.UP);
			}

			int height = rand.nextBoolean() ? 0 : rand.nextBoolean() ? 1 : rand.nextBoolean() ? 1 : -1;
			TripleShape shape = (height == 0) ? TripleShape.TOP : TripleShape.MIDDLE;
			EnumFacing dir = BlockHelper.getRandomHorizontalDirection(rand);
			BlockPos leafCenter = bpos.toImmutable().offset(dir);
			if (canGenerateLeaf(worldIn, leafCenter))
			{
				generateLeaf(placer, leafCenter);
				placer.set(bpos, startLeaf.withProperty(EndLotusStemBlock.SHAPE, shape).withProperty(EndLotusStemBlock.FACING, dir));
			}
			else
			{
				placer.set(bpos, stem.withProperty(EndLotusStemBlock.SHAPE, shape));
			}

			bpos.move(EnumFacing.UP);
			for (int i = 1; i <= height; i++)
			{
				if (!worldIn.isAirBlock(bpos))
				{
					bpos.move(EnumFacing.DOWN);
					placer.set(bpos, flower);
					bpos.move(EnumFacing.DOWN);
					stem = worldIn.getBlockState(bpos);
					placer.set(bpos, stem.withProperty(EndLotusStemBlock.SHAPE, TripleShape.TOP));
					placer.notifyNeighbours();
					return;
				}
				placer.set(bpos, stem);
				bpos.move(EnumFacing.UP);
			}

			if (!worldIn.isAirBlock(bpos) || height < 0)
			{
				bpos.move(EnumFacing.DOWN);
			}

			placer.set(bpos, flower);
			bpos.move(EnumFacing.DOWN);
			stem = worldIn.getBlockState(bpos);
			if (stem.getBlock() != (ModBlocks.END_LOTUS_STEM))
			{
				stem = ModBlocks.END_LOTUS_STEM.getDefaultState();
			}

			if (worldIn.getBlockState(bpos.offset(dir)).getBlock() == (ModBlocks.END_LOTUS_LEAF))
			{
				stem = stem.withProperty(EndLotusStemBlock.LEAF, true).withProperty(EndLotusStemBlock.FACING, dir);
			}

			placer.set(bpos, stem.withProperty(EndLotusStemBlock.SHAPE, TripleShape.TOP));
			placer.notifyNeighbours();
		}
	}

	private boolean canGenerateLeaf(World world, BlockPos pos)
	{
		MutableBlockPos p = new MutableBlockPos();
		p.setY(pos.getY());
		int count = 0;
		for (int x = -1; x < 2; x++)
		{
			p.setPos(pos.getX() + x, p.getY(), pos.getZ());
			for (int z = -1; z < 2; z++)
			{
				p.setPos(p.getX(), p.getY(), pos.getZ() + z);
				if (world.isAirBlock(p) && world.getBlockState(p.down()).getMaterial().isLiquid())
					count++;
			}
		}
		return count == 9;
	}

	private void generateLeaf(GrowthPlacer placer, BlockPos pos)
	{
		MutableBlockPos p = new MutableBlockPos();
		IBlockState leaf = ModBlocks.END_LOTUS_LEAF.getDefaultState();
		placer.set(pos, leaf.withProperty(EndLotusLeafBlock.SHAPE, TripleShape.BOTTOM));

		for (EnumFacing move : EnumFacing.Plane.HORIZONTAL)
		{
			placer.set(p.setPos(pos).move(move), leaf.withProperty(EndLotusLeafBlock.HORIZONTAL_FACING, move).withProperty(EndLotusLeafBlock.SHAPE, TripleShape.MIDDLE));
		}

		for (int i = 0; i < 4; i++)
		{
			EnumFacing d1 = BlockHelper.HORIZONTAL_DIRECTIONS[i];
			EnumFacing d2 = BlockHelper.HORIZONTAL_DIRECTIONS[(i + 1) & 3];
			placer.set(p.setPos(pos).move(d1).move(d2), leaf.withProperty(EndLotusLeafBlock.HORIZONTAL_FACING, d1).withProperty(EndLotusLeafBlock.SHAPE, TripleShape.TOP));
		}
	}
}
