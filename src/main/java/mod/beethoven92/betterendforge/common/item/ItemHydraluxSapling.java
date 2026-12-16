package mod.beethoven92.betterendforge.common.item;

import java.util.List;

import net.minecraft.block.Block;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.translation.I18n;
import net.minecraft.world.World;

public class ItemHydraluxSapling extends ItemBlock
{
	public ItemHydraluxSapling(Block block)
	{
		super(block);
	}

	@Override
	public void addInformation(ItemStack stack, World worldIn, List<String> tooltip, ITooltipFlag flagIn)
	{
		super.addInformation(stack, worldIn, tooltip, flagIn);
		// 对应 26.3 HydraluxSaplingBlock 的 DescriptionBlockTrait: tooltip.betterend.hydralux_sapling.depth
		tooltip.add(TextFormatting.GRAY + I18n.translateToLocal("tooltip.betterendforge.hydralux_sapling.depth"));
	}
}
