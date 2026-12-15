package mod.beethoven92.betterendforge.common.block;

import mod.beethoven92.betterendforge.common.init.ModBlocks;
import mod.beethoven92.betterendforge.common.util.BlockHelper;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.SoundEvents;
import net.minecraft.util.BlockRenderLayer;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import java.util.Random;

public class MengerSpongeWetBlock extends Block
{
	public MengerSpongeWetBlock()
	{
		super(Material.SPONGE);
	}

	@Override
	public void onBlockAdded(World worldIn, BlockPos pos, IBlockState state)
	{
		if (worldIn.provider.doesWaterVaporize())
		{
			worldIn.setBlockState(pos, ModBlocks.MENGER_SPONGE.getDefaultState(), 3);
			worldIn.playEvent(2009, pos, Block.getStateId(Blocks.WATER.getDefaultState()));
			worldIn.playSound((EntityPlayer)null, pos, SoundEvents.BLOCK_FIRE_EXTINGUISH, SoundCategory.BLOCKS, 1.0F, (1.0F + worldIn.rand.nextFloat() * 0.2F) * 0.7F);
		}
	}

	@Override
	public void breakBlock(World worldIn, BlockPos pos, IBlockState state)
	{
		BlockHelper.setWithUpdate(worldIn, pos, Blocks.AIR.getDefaultState());
		super.breakBlock(worldIn, pos, state);
	}

	/**
	 * 26.3 的 animateTick：湿海绵会从没有贴着固体的那一面滴水下滴，1.12 这边整段缺失。
	 * 只用到原版的水滴粒子，不需要额外的粒子类型。
	 */
	@SideOnly(Side.CLIENT)
	@Override
	public void randomDisplayTick(IBlockState stateIn, World worldIn, BlockPos pos, Random rand) {
		EnumFacing direction = EnumFacing.random(rand);
		if (direction == EnumFacing.UP) {
			return;
		}
		BlockPos offset = pos.offset(direction);
		if (stateIn.isOpaqueCube() && worldIn.getBlockState(offset).isSideSolid(worldIn, offset, direction.getOpposite())) {
			return;
		}
		double x = pos.getX();
		double y = pos.getY();
		double z = pos.getZ();
		if (direction == EnumFacing.DOWN) {
			y -= 0.05;
			x += rand.nextDouble();
			z += rand.nextDouble();
		} else {
			y += rand.nextDouble() * 0.8;
			if (direction.getAxis() == EnumFacing.Axis.X) {
				z += rand.nextDouble();
				if (direction == EnumFacing.EAST) {
					++x;
				} else {
					x += 0.05;
				}
			} else {
				x += rand.nextDouble();
				if (direction == EnumFacing.SOUTH) {
					++z;
				} else {
					z += 0.05;
				}
			}
		}
		worldIn.spawnParticle(EnumParticleTypes.WATER_DRIP, x, y, z, 0, 0, 0);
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
