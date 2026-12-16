package mod.beethoven92.betterendforge.common.block;

import java.util.Random;

import mod.beethoven92.betterendforge.common.entity.SilkMothEntity;
import mod.beethoven92.betterendforge.common.init.ModItems;
import mod.beethoven92.betterendforge.common.util.BlockHelper;
import mod.beethoven92.betterendforge.common.util.ModMathHelper;
import net.minecraft.block.Block;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyDirection;
import net.minecraft.block.properties.PropertyInteger;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.SoundEvents;
import net.minecraft.item.ItemShears;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.Mirror;
import net.minecraft.util.Rotation;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/**
 * 蚕蛾巢（silk_moth_hive），对应 26.3 的 SilkMothHiveBlock。
 * 与 SilkMothNestBlock 共用 FULLNESS，但满 3 时可以用剪刀取出丝绸。
 */
public class SilkMothHiveBlock extends Block {
	public static final PropertyDirection FACING = PropertyDirection.create("facing", EnumFacing.Plane.HORIZONTAL);
	public static final PropertyInteger FULLNESS = BlockProperties.FULLNESS;

	public SilkMothHiveBlock() {
		super(Material.CLOTH);
		setSoundType(SoundType.CLOTH);
		setDefaultState(blockState.getBaseState().withProperty(FACING, EnumFacing.NORTH).withProperty(FULLNESS, 0));
		setTickRandomly(true);
	}

	@Override
	protected BlockStateContainer createBlockState() {
		return new BlockStateContainer(this, FACING, FULLNESS);
	}

	@Override
	public IBlockState getStateForPlacement(World worldIn, BlockPos pos, EnumFacing facing, float hitX, float hitY, float hitZ, int meta, EntityLivingBase placer) {
		return getDefaultState().withProperty(FACING, placer.getHorizontalFacing().getOpposite());
	}

	@Override
	public IBlockState withRotation(IBlockState state, Rotation rot) {
		return state.withProperty(FACING, rot.rotate(state.getValue(FACING)));
	}

	@Override
	public IBlockState withMirror(IBlockState state, Mirror mirrorIn) {
		return state.withRotation(mirrorIn.toRotation(state.getValue(FACING)));
	}

	@Override
	public int getMetaFromState(IBlockState state) {
		return state.getValue(FACING).getHorizontalIndex() * 4 + state.getValue(FULLNESS);
	}

	@Override
	public IBlockState getStateFromMeta(int meta) {
		return getDefaultState().withProperty(FACING, EnumFacing.byHorizontalIndex(meta / 4))
				.withProperty(FULLNESS, meta % 4);
	}

	/**
	 * 26.3 用的是 randomTick；1.12 里 WorldServer 调用的是 randomTick，而 randomTick 默认转发给 updateTick，
	 * 所以这里直接重写 randomTick（与 SilkMothNestBlock 保持一致）。
	 */
	@Override
	public void randomTick(World worldIn, BlockPos pos, IBlockState state, Random random) {
		EnumFacing dir = state.getValue(FACING);
		BlockPos spawn = pos.offset(dir);
		if (!worldIn.isAirBlock(spawn)) {
			return;
		}
		int count = worldIn.getEntitiesWithinAABB(SilkMothEntity.class, new AxisAlignedBB(pos).grow(16)).size();
		if (count > 6) {
			return;
		}
		SilkMothEntity moth = new SilkMothEntity(worldIn);
		moth.setLocationAndAngles(spawn.getX() + 0.5, spawn.getY() + 0.5, spawn.getZ() + 0.5, dir.getHorizontalAngle(), 0);
		moth.motionX = dir.getXOffset() * 0.4;
		moth.motionY = 0;
		moth.motionZ = dir.getZOffset() * 0.4;
		moth.setHive(worldIn, pos);
		worldIn.spawnEntity(moth);
		// 26.3 用 SoundEvents.BEEHIVE_EXIT，1.12 没有这个音效，沿用 SilkMothNestBlock 的替代音效
		worldIn.playSound(null, pos, SoundEvents.BLOCK_LAVA_POP, SoundCategory.BLOCKS, 1.0F, 1.0F);
	}

	@Override
	public boolean onBlockActivated(World worldIn, BlockPos pos, IBlockState state, EntityPlayer playerIn, EnumHand hand, EnumFacing facing, float hitX, float hitY, float hitZ) {
		ItemStack stack = playerIn.getHeldItem(hand);
		if (state.getValue(FULLNESS) != 3 || !isShears(stack)) {
			return false;
		}
		if (!worldIn.isRemote) {
			BlockHelper.setWithUpdate(worldIn, pos, state.withProperty(FULLNESS, 0));
			EnumFacing dir = state.getValue(FACING);
			double px = pos.getX() + dir.getXOffset() + 0.5;
			double py = pos.getY() + dir.getYOffset() + 0.5;
			double pz = pos.getZ() + dir.getZOffset() + 0.5;
			ItemStack drop = new ItemStack(ModItems.SILK_FIBER, ModMathHelper.randRange(8, 16, worldIn.rand));
			worldIn.spawnEntity(new EntityItem(worldIn, px, py, pz, drop));
			if (worldIn.rand.nextInt(4) == 0) {
				worldIn.spawnEntity(new EntityItem(worldIn, px, py, pz, new ItemStack(ModItems.SILK_MOTH_MATRIX)));
			}
			if (!playerIn.capabilities.isCreativeMode) {
				stack.damageItem(1, playerIn);
			}
		}
		return true;
	}

	/**
	 * 26.3 用 LootUtil.isShear；RetroFutureCore 没有对应工具方法（loot 包只有现代战利品条件解析），
	 * 这里写 1.12 等价物：原版剪刀，或通过 Forge 工具类声明了 "shears" 的物品。
	 */
	private static boolean isShears(ItemStack stack) {
		return stack.getItem() instanceof ItemShears || stack.getItem().getToolClasses(stack).contains("shears");
	}
}
