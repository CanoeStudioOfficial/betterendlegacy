package mod.beethoven92.betterendforge.client.renderer;

import java.util.List;

import mod.beethoven92.betterendforge.common.block.HangingWallSignBlock;
import mod.beethoven92.betterendforge.common.tileentity.EndHangingSignTileEntity;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.GuiUtilRenderComponents;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.text.ITextComponent;

public class EndHangingSignTESR extends TileEntitySpecialRenderer<EndHangingSignTileEntity>
{
	@Override
	public void render(EndHangingSignTileEntity te, double x, double y, double z, float partialTicks, int destroyStage, float alpha)
	{
		if (destroyStage >= 0 || !te.hasWorld())
		{
			return;
		}
		boolean wall = te.getBlockType() instanceof HangingWallSignBlock;
		float yaw = wall
				? EnumFacing.byIndex(te.getBlockMetadata() & 7).getHorizontalAngle()
				: te.getBlockMetadata() * 360.0F / 16.0F;

		GlStateManager.pushMatrix();
		GlStateManager.translate((float) x + 0.5F, (float) y + 0.9375F, (float) z + 0.5F);
		GlStateManager.rotate(-yaw, 0.0F, 1.0F, 0.0F);
		GlStateManager.translate(0.0F, -0.3125F, 0.0F);

		FontRenderer font = this.getFontRenderer();
		GlStateManager.pushMatrix();
		float scale = 0.015625F * 0.9F;
		GlStateManager.translate(0.0F, -0.32F, 0.073F);
		GlStateManager.scale(scale, -scale, scale);
		GlStateManager.glNormal3f(0.0F, 0.0F, -scale);
		GlStateManager.depthMask(false);
		int width = 60;
		int height = 9;
		for (int line = 0; line < te.signText.length; line++)
		{
			if (te.signText[line] == null)
			{
				continue;
			}
			List<ITextComponent> split = GuiUtilRenderComponents.splitText(te.signText[line], width, font, false, true);
			String text = split != null && !split.isEmpty() ? split.get(0).getFormattedText() : "";
			if (line == te.lineBeingEdited)
			{
				text = "> " + text + " <";
			}
			font.drawString(text, -font.getStringWidth(text) / 2, line * height - te.signText.length * height / 2, 0);
		}
		GlStateManager.depthMask(true);
		GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
		GlStateManager.popMatrix();
		GlStateManager.popMatrix();
	}
}
