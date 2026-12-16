package mod.beethoven92.betterendforge.common.entity;

import java.util.List;

import mod.beethoven92.betterendforge.common.block.ChairBlock;
import mod.beethoven92.betterendforge.common.block.SeatBlock;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public class EntityChair extends Entity
{
	private BlockPos chairPos = BlockPos.ORIGIN;

	public EntityChair(World worldIn)
	{
		super(worldIn);
		this.setSize(0.5F, 0.5F);
	}

	@Override
	protected void entityInit()
	{
	}

	public BlockPos getChairPos()
	{
		return chairPos;
	}

	public void setChairPos(BlockPos pos)
	{
		this.chairPos = pos;
	}

	@Override
	public void onUpdate()
	{
		super.onUpdate();
		if (!world.isRemote)
		{
			BlockPos pos = chairPos != null ? chairPos : getPosition();
			if (!(world.getBlockState(pos).getBlock() instanceof ChairBlock) && !(world.getBlockState(pos).getBlock() instanceof SeatBlock))
			{
				this.removePassengers();
				this.setDead();
			}
		}
	}

	@Override
	public EnumActionResult applyPlayerInteraction(EntityPlayer player, Vec3d vec, EnumHand hand)
	{
		if (!world.isRemote && !player.isSneaking() && !this.isBeingRidden() && !player.isRiding())
		{
			return player.startRiding(this, true) ? EnumActionResult.SUCCESS : EnumActionResult.PASS;
		}
		return EnumActionResult.PASS;
	}

	@Override
	public boolean canBeCollidedWith()
	{
		return false;
	}

	@Override
	public boolean canBePushed()
	{
		return false;
	}

	@Override
	public boolean attackEntityFrom(DamageSource source, float amount)
	{
		return false;
	}

	@Override
	public double getMountedYOffset()
	{
		return 0.0D;
	}

	@Override
	protected void writeEntityToNBT(NBTTagCompound compound)
	{
		BlockPos pos = chairPos != null ? chairPos : getPosition();
		compound.setIntArray("ChairPos", new int[] { pos.getX(), pos.getY(), pos.getZ() });
	}

	@Override
	protected void readEntityFromNBT(NBTTagCompound compound)
	{
		int[] pos = compound.getIntArray("ChairPos");
		if (pos.length == 3)
		{
			this.chairPos = new BlockPos(pos[0], pos[1], pos[2]);
		}
		else
		{
			this.chairPos = new BlockPos(this);
		}
	}

	public static boolean sit(World world, BlockPos pos, float yaw, double seatHeight, EntityPlayer player)
	{
		List<EntityChair> list = world.getEntitiesWithinAABB(EntityChair.class, new AxisAlignedBB(pos).grow(0.25D), entity -> entity != null && pos.equals(entity.getChairPos()));
		EntityChair seat = list.isEmpty() ? null : list.get(0);
		if (seat != null && seat.isBeingRidden())
		{
			return false;
		}
		if (seat == null)
		{
			seat = new EntityChair(world);
			seat.setChairPos(pos);
			seat.setLocationAndAngles(pos.getX() + 0.5D, pos.getY() + seatHeight, pos.getZ() + 0.5D, yaw, 0.0F);
			seat.setNoGravity(true);
			seat.setInvisible(true);
			if (!world.spawnEntity(seat))
			{
				return false;
			}
		}
		return player.startRiding(seat, true);
	}
}
