package mod.beethoven92.betterendforge.common.tileentity;

import mod.beethoven92.betterendforge.common.block.HydrothermalVentBlock;
import mod.beethoven92.betterendforge.common.item.CustomElytraItem;
import mod.beethoven92.betterendforge.common.particles.EndParticles;

import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ITickable;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;

import java.util.List;

/**
 * 热泉口：激活且在水中时冒气泡，并给上方滑翔的玩家/实体一股上升气流（对齐 26.3 的
 * {@code BlockEntityHydrothermalVent}）。
 */
public class HydrothermalVentTileEntity extends TileEntity implements ITickable
{
	private static final int ACTIVE_HEIGHT = 85;
	private static final int IDLE_HEIGHT = 25;

	@Override
	public void update()
	{
		if (world == null)
		{
			return;
		}
		IBlockState state = world.getBlockState(pos);
		if (!(state.getBlock() instanceof HydrothermalVentBlock))
		{
			return;
		}
		if (world.isRemote)
		{
			spawnParticles(world, pos, world.rand, state.getValue(HydrothermalVentBlock.ACTIVATED));
		}
		else
		{
			updraft(state.getValue(HydrothermalVentBlock.ACTIVATED));
		}
	}

	/** 客户端表现：激活且含水时喷出 26.3 的 geyser 粒子。 */
	private static void spawnParticles(net.minecraft.world.World world, BlockPos pos, java.util.Random rand, boolean activated)
	{
		if (!activated || rand.nextInt(20) != 0)
		{
			return;
		}
		IBlockState state = world.getBlockState(pos);
		if (!(state.getBlock() instanceof HydrothermalVentBlock) || !state.getValue(HydrothermalVentBlock.WATERLOGGED))
		{
			return;
		}
		double x = pos.getX() + rand.nextDouble();
		double y = pos.getY() + 0.9 + rand.nextDouble() * 0.3;
		double z = pos.getZ() + rand.nextDouble();
		EndParticles.geyser(world, x, y, z);
	}

	private void updraft(boolean active)
	{
		BlockPos bottom = pos.up();
		int height = active ? ACTIVE_HEIGHT : IDLE_HEIGHT;
		AxisAlignedBB box = new AxisAlignedBB(
				bottom.getX() - 0.5, bottom.getY() + 0.5, bottom.getZ() - 0.5,
				bottom.getX() + 1.5, bottom.getY() + height + 0.5, bottom.getZ() + 1.5);
		List<EntityLivingBase> entities = world.getEntitiesWithinAABB(EntityLivingBase.class, box);
		if (entities.isEmpty())
		{
			return;
		}
		BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos(bottom);
		while (cursor.getY() < box.maxY)
		{
			IBlockState state = world.getBlockState(cursor);
			if (state.isOpaqueCube())
			{
				break;
			}
			if (state.getBlock().isAir(state, world, cursor))
			{
				double mult = active ? 3.0 : 5.0;
				double force = (1.0 - (cursor.getY() / box.maxY)) / mult;
				int y = cursor.getY();
				for (EntityLivingBase entity : entities)
				{
					if ((int) entity.posY == y && gliding(entity))
					{
						entity.motionY += force;
					}
				}
			}
			cursor.setPos(cursor.getX(), cursor.getY() + 1, cursor.getZ());
		}
	}

	private static boolean gliding(EntityLivingBase entity)
	{
		if (entity instanceof EntityPlayer && ((EntityPlayer) entity).isElytraFlying())
		{
			Item item = entity.getItemStackFromSlot(EntityEquipmentSlot.CHEST).getItem();
			return item == Items.ELYTRA || item instanceof CustomElytraItem;
		}
		return false;
	}
}
