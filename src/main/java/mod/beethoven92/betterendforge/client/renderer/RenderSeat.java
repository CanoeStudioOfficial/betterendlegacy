package mod.beethoven92.betterendforge.client.renderer;

import mod.beethoven92.betterendforge.common.entity.EntityChair;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.util.ResourceLocation;

public class RenderSeat extends Render<EntityChair>
{
	public RenderSeat(RenderManager renderManager)
	{
		super(renderManager);
	}

	@Override
	public void doRender(EntityChair entity, double x, double y, double z, float entityYaw, float partialTicks)
	{
	}

	@Override
	protected ResourceLocation getEntityTexture(EntityChair entity)
	{
		return null;
	}
}
