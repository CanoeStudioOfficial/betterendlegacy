package mod.beethoven92.betterendforge.client.renderer;

import mod.beethoven92.betterendforge.common.tileentity.EndFlowerPotTileEntity;
import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.BlockRendererDispatcher;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;

public class EndFlowerPotTESR extends TileEntitySpecialRenderer<EndFlowerPotTileEntity>
{
	@Override
	public void render(EndFlowerPotTileEntity te, double x, double y, double z, float partialTicks, int destroyStage, float alpha)
	{
		Block soil = te.getSoil();
		Block plant = te.getPlant();
		if (soil == null && plant == null)
		{
			return;
		}

		BlockRendererDispatcher dispatcher = Minecraft.getMinecraft().getBlockRendererDispatcher();
		float brightness = te.getWorld() != null ? te.getWorld().getLightBrightness(te.getPos()) : 1.0F;

		if (soil != null)
		{
			GlStateManager.pushMatrix();
			GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
			GlStateManager.enableRescaleNormal();
			GlStateManager.disableLighting();
			GlStateManager.translate(x + 0.5D, y + 0.0625D, z + 0.5D);
			GlStateManager.scale(0.4D, 0.4D, 0.4D);
			GlStateManager.translate(-0.5D, 0.0D, -0.5D);
			dispatcher.renderBlockBrightness(soil.getDefaultState(), brightness);
			GlStateManager.enableLighting();
			GlStateManager.disableRescaleNormal();
			GlStateManager.popMatrix();
		}

		if (plant != null)
		{
			GlStateManager.pushMatrix();
			GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
			GlStateManager.enableRescaleNormal();
			GlStateManager.disableLighting();
			GlStateManager.translate(x + 0.5D, y + 0.25D, z + 0.5D);
			GlStateManager.scale(0.5D, 0.5D, 0.5D);
			GlStateManager.translate(-0.5D, 0.0D, -0.5D);
			dispatcher.renderBlockBrightness(plant.getDefaultState(), brightness);
			GlStateManager.enableLighting();
			GlStateManager.disableRescaleNormal();
			GlStateManager.popMatrix();
		}
	}
}
