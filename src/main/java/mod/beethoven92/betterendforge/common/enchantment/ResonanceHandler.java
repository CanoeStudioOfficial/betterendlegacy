package mod.beethoven92.betterendforge.common.enchantment;

import mod.beethoven92.betterendforge.BetterEnd;
import mod.beethoven92.betterendforge.common.init.ModEnchantments;
import mod.beethoven92.betterendforge.common.item.HammerItem;
import net.minecraft.block.state.IBlockState;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.minecraftforge.event.world.BlockEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

@Mod.EventBusSubscriber(modid = BetterEnd.MOD_ID)
public class ResonanceHandler
{
	private static final ThreadLocal<Boolean> ACTIVE = ThreadLocal.withInitial(() -> Boolean.FALSE);

	@SubscribeEvent(priority = EventPriority.LOWEST)
	public static void onBlockBreak(BlockEvent.BreakEvent event)
	{
		if (event.isCanceled() || ACTIVE.get())
		{
			return;
		}
		EntityPlayer player = event.getPlayer();
		if (player == null || player.isSneaking())
		{
			return;
		}
		ItemStack stack = player.getHeldItemMainhand();
		if (!(stack.getItem() instanceof HammerItem))
		{
			return;
		}
		int level = EnchantmentHelper.getEnchantmentLevel(ModEnchantments.RESONANCE, stack);
		if (level <= 0)
		{
			return;
		}

		final int radius = level;
		final int[] step = viewStep(player);
		final int[] xRange = axisRange(step[0], radius);
		final int[] yRange = axisRange(step[1], radius);
		final int[] zRange = axisRange(step[2], radius);
		final BlockPos origin = event.getPos();
		final World world = player.world;

		ACTIVE.set(Boolean.TRUE);
		try
		{
			for (int dx = xRange[0]; dx <= xRange[1]; dx++)
			{
				for (int dy = yRange[0]; dy <= yRange[1]; dy++)
				{
					for (int dz = zRange[0]; dz <= zRange[1]; dz++)
					{
						if (dx == 0 && dy == 0 && dz == 0)
						{
							continue;
						}
						BlockPos pos = origin.add(dx, dy, dz);
						if (!world.isBlockLoaded(pos))
						{
							continue;
						}
						IBlockState state = world.getBlockState(pos);
						if (state.getBlock().isAir(state, world, pos))
						{
							continue;
						}
						if (state.getBlockHardness(world, pos) < 0.0F)
						{
							continue;
						}
						world.destroyBlock(pos, true);
					}
				}
			}
		}
		finally
		{
			ACTIVE.set(Boolean.FALSE);
		}
	}

	private static int[] axisRange(int step, int radius)
	{
		if (step > 0)
		{
			return new int[]{0, 2 * radius};
		}
		if (step < 0)
		{
			return new int[]{-2 * radius, 0};
		}
		return new int[]{-radius, radius};
	}

	private static int[] viewStep(EntityPlayer player)
	{
		Vec3d look = player.getLookVec();
		double ax = Math.abs(look.x);
		double ay = Math.abs(look.y);
		double az = Math.abs(look.z);
		int[] step = new int[3];
		if (ax >= ay && ax >= az)
		{
			step[0] = look.x >= 0.0D ? 1 : -1;
		}
		else if (ay >= az)
		{
			step[1] = look.y >= 0.0D ? 1 : -1;
		}
		else
		{
			step[2] = look.z >= 0.0D ? 1 : -1;
		}
		return step;
	}
}
