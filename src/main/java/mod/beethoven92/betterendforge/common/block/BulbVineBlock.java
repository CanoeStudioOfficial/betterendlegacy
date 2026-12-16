package mod.beethoven92.betterendforge.common.block;

import mod.beethoven92.betterendforge.common.block.BlockProperties.TripleShape;
import mod.beethoven92.betterendforge.common.block.template.EndVineBlock;
import mod.beethoven92.betterendforge.common.init.ModBlocks;
import mod.beethoven92.betterendforge.common.init.ModItems;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Enchantments;
import net.minecraft.init.Items;
import net.minecraft.item.ItemHoe;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import javax.annotation.Nullable;

public class BulbVineBlock extends EndVineBlock
{
	public BulbVineBlock()
	{
		super(Material.PLANTS);
	}

	/**
	 * 只有最下面一节可以只靠上方的支撑存在，其余各节必须挂在另一节 bulb_vine 下面。
	 * 对应 26.3 的 canSurvive；这段逻辑原来被注释掉，导致藤蔓可以悬空。
	 * 放置时该位置还是空气（getBlock() != this），按上方支撑判定，避免所有非底部藤蔓都放不下来。
	 */
	@Override
	public boolean canPlaceBlockAt(World worldIn, BlockPos pos)
	{
		boolean canPlace = super.canPlaceBlockAt(worldIn, pos);
		IBlockState state = worldIn.getBlockState(pos);
		if (state.getBlock() != this)
		{
			return canPlace;
		}
		return state.getValue(SHAPE) == TripleShape.BOTTOM ? canPlace : canPlace && worldIn.getBlockState(pos.down()).getBlock() == this;
	}

	/**
	 * 与 26.3 的战利品表一致：用剪刀/锄/精准采集破坏时，最底下一节掉荧光浆果，
	 * 其余各节按 5%~10% 的概率（受时运影响）掉 1 个种子；不再掉落方块本身。
	 */
	@Override
	public void harvestBlock(World worldIn, EntityPlayer player, BlockPos pos, IBlockState state, @Nullable TileEntity te, ItemStack stack)
	{
		if (worldIn.isRemote) {
			return;
		}
		boolean correctTool = stack.getItem() == Items.SHEARS
				|| stack.getItem() instanceof ItemHoe
				|| EnchantmentHelper.getEnchantmentLevel(Enchantments.SILK_TOUCH, stack) > 0;
		if (!correctTool) {
			return;
		}
		if (state.getValue(SHAPE) == TripleShape.BOTTOM) {
			spawnAsEntity(worldIn, pos, new ItemStack(ModItems.GLOWING_BULB));
		} else {
			int fortune = EnchantmentHelper.getEnchantmentLevel(Enchantments.FORTUNE, stack);
			float[] chances = {0.05F, 0.0625F, 0.083333336F, 0.1F};
			float chance = chances[Math.max(0, Math.min(fortune, chances.length - 1))];
			if (worldIn.rand.nextFloat() < chance) {
				spawnAsEntity(worldIn, pos, new ItemStack(ModBlocks.BULB_VINE_SEED));
			}
		}
	}

}
