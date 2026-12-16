package mod.beethoven92.betterendforge.common.item;

import java.util.List;

import javax.annotation.Nullable;

import mod.beethoven92.betterendforge.BetterEnd;
import net.minecraft.client.resources.I18n;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

/**
 * Minimal 1.12 equivalent of the 1.20 smithing template item. RetroFutureCore only ships the
 * smithing API (SmithingTemplates/SmithingUpgrades) and no standalone template item class that a
 * third-party mod can reuse, so Better End keeps the item itself (name + the two tooltip lines).
 */
public class SmithingTemplateItem extends Item
{
	private final String templateName;

	public SmithingTemplateItem(String templateName)
	{
		this.templateName = templateName;
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void addInformation(ItemStack stack, @Nullable World worldIn, List<String> tooltip, ITooltipFlag flagIn)
	{
		super.addInformation(stack, worldIn, tooltip, flagIn);
		tooltip.add(TextFormatting.GRAY + I18n.format("upgrade." + BetterEnd.MOD_ID + "." + templateName));
		tooltip.add("");
		tooltip.add(TextFormatting.GRAY + I18n.format("item." + BetterEnd.MOD_ID + ".smithing_template.applies_to"));
		tooltip.add(" " + TextFormatting.BLUE + I18n.format("item." + BetterEnd.MOD_ID + ".smithing_template." + templateName + ".applies_to"));
		tooltip.add(TextFormatting.GRAY + I18n.format("item." + BetterEnd.MOD_ID + ".smithing_template.ingredients"));
		tooltip.add(" " + TextFormatting.BLUE + I18n.format("item." + BetterEnd.MOD_ID + ".smithing_template." + templateName + ".ingredients"));
	}
}
