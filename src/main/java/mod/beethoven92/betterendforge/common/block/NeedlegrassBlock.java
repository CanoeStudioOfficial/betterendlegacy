package mod.beethoven92.betterendforge.common.block;

import mod.beethoven92.betterendforge.common.block.template.PlantBlock;
import mod.beethoven92.betterendforge.common.init.ModBlocks;
import net.minecraft.block.Block;
import net.minecraft.block.BlockBush;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.DamageSource;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

public class NeedlegrassBlock extends BlockBush
{
	public NeedlegrassBlock(Material mat)
	{
		super(mat);
		this.setTickRandomly(true);
		setSoundType(SoundType.PLANT);
	}


	@Override
	public void onEntityCollision(World worldIn, BlockPos pos, IBlockState state, Entity entityIn)
	{
		if (entityIn instanceof EntityLivingBase)
		{
			entityIn.attackEntityFrom(DamageSource.CACTUS, 0.1F);
		}
	}

	@Override
	protected boolean canSustainBush(IBlockState state)
	{
		return state.getBlock() == ModBlocks.SHADOW_GRASS;
	}

	@Override
	public boolean isPassable(IBlockAccess worldIn, BlockPos pos)
	{
		return false;
	}

	/**
	 * 与 26.3 的战利品表一致：只有精准采集才会掉落自身，并额外掉 0-2 根木棍。
	 */
	@Override
	public void harvestBlock(World worldIn, EntityPlayer player, BlockPos pos, IBlockState state, net.minecraft.tileentity.TileEntity te, ItemStack stack)
	{
		if (!worldIn.isRemote && net.minecraft.enchantment.EnchantmentHelper.getEnchantmentLevel(net.minecraft.init.Enchantments.SILK_TOUCH, stack) > 0)
		{
			spawnAsEntity(worldIn, pos, new ItemStack(state.getBlock(), 1, 0));
			int count = worldIn.rand.nextInt(3);
			if (count > 0)
			{
				spawnAsEntity(worldIn, pos, new ItemStack(net.minecraft.init.Items.STICK, count, 0));
			}
		}
	}

	@Override
	public int quantityDropped(java.util.Random random)
	{
		return 0;
	}
}
