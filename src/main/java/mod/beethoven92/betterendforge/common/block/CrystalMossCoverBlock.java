package mod.beethoven92.betterendforge.common.block;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import com.canoestudio.retrofuturecore.waterlog.Waterloggable;
import com.canoestudio.retrofuturecore.waterlog.Waterlogging;

import mod.beethoven92.betterendforge.common.init.ModBlocks;
import net.minecraft.block.Block;
import net.minecraft.block.IGrowable;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyBool;
import net.minecraft.block.state.BlockFaceShape;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.init.Blocks;
import net.minecraft.util.BlockRenderLayer;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

/**
 * 对应 26.3 的 {@code CrystalMossCoverBlock}（继承 {@code MultifaceSpreadeableBlock} + {@code BonemealableBlock}）。
 * 1.12 没有 MultifaceBlock，这里手写一个六面覆盖层：
 * <ul>
 *   <li>6 个布尔属性 north/east/south/west/up/down，属性 D 表示覆盖层贴在这一格的 D 面上，
 *       支撑方块位于 {@code pos.offset(D)}；6 位压成 meta 0..63。</li>
 *   <li>无碰撞箱、可穿过，渲染在 {@code CUTOUT_MIPPED}，任意一面为 true 时发 7 级光（同 26.3 的
 *       {@code GlowLichenBlock.emission(7)}）。</li>
 *   <li>含水直接走 RetroFutureCore 的 {@link Waterloggable}/{@link Waterlogging}，不需要额外的方块状态。</li>
 * </ul>
 */
public class CrystalMossCoverBlock extends Block implements IGrowable, Waterloggable
{
	public static final PropertyBool DOWN = PropertyBool.create("down");
	public static final PropertyBool UP = PropertyBool.create("up");
	public static final PropertyBool NORTH = PropertyBool.create("north");
	public static final PropertyBool SOUTH = PropertyBool.create("south");
	public static final PropertyBool WEST = PropertyBool.create("west");
	public static final PropertyBool EAST = PropertyBool.create("east");

	private static final PropertyBool[] FACE_BY_INDEX = new PropertyBool[6];

	static
	{
		FACE_BY_INDEX[EnumFacing.DOWN.getIndex()] = DOWN;
		FACE_BY_INDEX[EnumFacing.UP.getIndex()] = UP;
		FACE_BY_INDEX[EnumFacing.NORTH.getIndex()] = NORTH;
		FACE_BY_INDEX[EnumFacing.SOUTH.getIndex()] = SOUTH;
		FACE_BY_INDEX[EnumFacing.WEST.getIndex()] = WEST;
		FACE_BY_INDEX[EnumFacing.EAST.getIndex()] = EAST;
	}

	public CrystalMossCoverBlock()
	{
		super(Material.VINE);
		this.setSoundType(SoundType.PLANT);
		// 默认状态就是六个面全 false
		this.setDefaultState(this.blockState.getBaseState());
		this.setTickRandomly(true);
	}

	public static PropertyBool getFaceProperty(EnumFacing facing)
	{
		return FACE_BY_INDEX[facing.getIndex()];
	}

	public static boolean hasAnyFace(IBlockState state)
	{
		for (EnumFacing facing : EnumFacing.values())
		{
			if (state.getValue(getFaceProperty(facing)))
			{
				return true;
			}
		}
		return false;
	}

	public static boolean isAirOrWater(IBlockState state)
	{
		return state.getMaterial() == Material.AIR || state.getMaterial() == Material.WATER;
	}

	/** 26.3 的 MultifaceGrowthConfiguration 里可替换的方块列表：crystal_moss 与 end_stone。 */
	public static boolean isSpreadSupport(Block block)
	{
		return block == ModBlocks.CRYSTAL_MOSS || block == Blocks.END_STONE;
	}

	/**
	 * 判断支撑方块是否能托住朝向 {@code faceTowardCover} 的覆盖层。
	 *
	 * @param supportPos        支撑方块所在位置
	 * @param faceTowardCover   支撑方块朝向覆盖层的那一面
	 */
	public static boolean canAttachTo(IBlockAccess world, BlockPos supportPos, EnumFacing faceTowardCover)
	{
		IBlockState support = world.getBlockState(supportPos);
		return support.getBlock() != ModBlocks.CRYSTAL_MOSS_COVER && support.isSideSolid(world, supportPos, faceTowardCover);
	}

	/** 蔓延/地物用：只能附着在 crystal_moss 或 end_stone 的实心面上。 */
	public static boolean canSpreadOnto(IBlockAccess world, BlockPos supportPos, EnumFacing faceTowardCover)
	{
		IBlockState support = world.getBlockState(supportPos);
		return isSpreadSupport(support.getBlock()) && support.isSideSolid(world, supportPos, faceTowardCover);
	}

	private boolean canCoverReplace(IBlockAccess world, BlockPos pos, IBlockState state)
	{
		if (state.getBlock() == this)
		{
			return true;
		}
		if (isAirOrWater(state))
		{
			return true;
		}
		return state.getMaterial() != Material.LAVA && state.getBlock().isReplaceable(world, pos);
	}

	@Override
	protected BlockStateContainer createBlockState()
	{
		return new BlockStateContainer(this, DOWN, UP, NORTH, SOUTH, WEST, EAST);
	}

	@Override
	public IBlockState getStateFromMeta(int meta)
	{
		IBlockState state = this.getDefaultState();
		for (EnumFacing facing : EnumFacing.values())
		{
			if ((meta & (1 << facing.getIndex())) != 0)
			{
				state = state.withProperty(getFaceProperty(facing), true);
			}
		}
		return state;
	}

	@Override
	public int getMetaFromState(IBlockState state)
	{
		int meta = 0;
		for (EnumFacing facing : EnumFacing.values())
		{
			if (state.getValue(getFaceProperty(facing)))
			{
				meta |= 1 << facing.getIndex();
			}
		}
		return meta;
	}

	@Override
	public IBlockState getStateForPlacement(World world, BlockPos pos, EnumFacing facing, float hitX, float hitY, float hitZ, int meta, EntityLivingBase placer)
	{
		// 1.12 里 pos 已经是即将放置的位置，facing 是玩家点击的支撑面朝向，因此覆盖层贴在这一格的反面上。
		EnumFacing face = facing.getOpposite();
		IBlockState existing = world.getBlockState(pos);
		if (existing.getBlock() == this)
		{
			return existing.withProperty(getFaceProperty(face), true);
		}
		return this.getDefaultState().withProperty(getFaceProperty(face), true);
	}

	@Override
	public boolean canPlaceBlockOnSide(World worldIn, BlockPos pos, EnumFacing side)
	{
		EnumFacing face = side.getOpposite();
		IBlockState existing = worldIn.getBlockState(pos);
		if (existing.getBlock() == this)
		{
			if (existing.getValue(getFaceProperty(face)))
			{
				return false;
			}
		}
		else if (!canCoverReplace(worldIn, pos, existing))
		{
			return false;
		}
		BlockPos supportPos = pos.offset(face);
		return canAttachTo(worldIn, supportPos, side);
	}

	@Override
	public void neighborChanged(IBlockState state, World worldIn, BlockPos pos, Block blockIn, BlockPos fromPos)
	{
		if (worldIn.isRemote)
		{
			return;
		}
		IBlockState newState = state;
		for (EnumFacing facing : EnumFacing.values())
		{
			if (newState.getValue(getFaceProperty(facing)))
			{
				if (!canAttachTo(worldIn, pos.offset(facing), facing.getOpposite()))
				{
					newState = newState.withProperty(getFaceProperty(facing), false);
				}
			}
		}
		if (newState != state)
		{
			if (!hasAnyFace(newState))
			{
				worldIn.setBlockState(pos, Blocks.AIR.getDefaultState(), 3);
			}
			else
			{
				worldIn.setBlockState(pos, newState, 3);
			}
		}
	}

	/* ------------------------------------------------------------------
	 * 扩散（26.3 MultifaceSpreader 的简化规则）
	 * ------------------------------------------------------------------ */

	private static List<EnumFacing> missingSpreadFaces(IBlockAccess world, BlockPos pos, IBlockState state)
	{
		List<EnumFacing> faces = new ArrayList<>();
		for (EnumFacing facing : EnumFacing.values())
		{
			if (!state.getValue(getFaceProperty(facing)) && canSpreadOnto(world, pos.offset(facing), facing.getOpposite()))
			{
				faces.add(facing);
			}
		}
		return faces;
	}

	private static List<EnumFacing> spreadFacesAt(IBlockAccess world, BlockPos pos)
	{
		List<EnumFacing> faces = new ArrayList<>();
		for (EnumFacing facing : EnumFacing.values())
		{
			if (canSpreadOnto(world, pos.offset(facing), facing.getOpposite()))
			{
				faces.add(facing);
			}
		}
		return faces;
	}

	/**
	 * 单次随机扩散。26.3 的 MultifaceSpreader 会沿表面和拐角蔓延，这里简化成三种稳定情况：
	 * <ol>
	 *   <li>同一格还有空缺面，且该面靠着 crystal_moss / end_stone 的可附着面：直接把那一面补上；</li>
	 *   <li>随机选中的相邻格已经是同类覆盖层：为它补上一个可附着的空缺面；</li>
	 *   <li>随机选中的相邻格是空气或水：随机挑一个靠着 crystal_moss / end_stone 的方向，放一块覆盖层，
	 *       含水时用 {@link Waterlogging#placeKeepingWater} 保留水源。</li>
	 * </ol>
	 */
	public boolean spreadOnce(World world, BlockPos pos, IBlockState state, Random rand)
	{
		if (world.isRemote || state.getBlock() != this)
		{
			return false;
		}
		// ① 填满自身空缺面
		if (rand.nextBoolean())
		{
			List<EnumFacing> missing = missingSpreadFaces(world, pos, state);
			if (!missing.isEmpty())
			{
				EnumFacing face = missing.get(rand.nextInt(missing.size()));
				Waterlogging.placeKeepingWater(world, pos, state.withProperty(getFaceProperty(face), true), 3);
				return true;
			}
		}
		EnumFacing dir = EnumFacing.byIndex(rand.nextInt(6));
		BlockPos target = pos.offset(dir);
		if (!world.isBlockLoaded(target))
		{
			return false;
		}
		IBlockState targetState = world.getBlockState(target);
		if (targetState.getBlock() == this)
		{
			List<EnumFacing> missing = missingSpreadFaces(world, target, targetState);
			if (!missing.isEmpty())
			{
				EnumFacing face = missing.get(rand.nextInt(missing.size()));
				Waterlogging.placeKeepingWater(world, target, targetState.withProperty(getFaceProperty(face), true), 3);
				return true;
			}
			return false;
		}
		if (!isAirOrWater(targetState))
		{
			return false;
		}
		List<EnumFacing> faces = spreadFacesAt(world, target);
		if (faces.isEmpty())
		{
			return false;
		}
		EnumFacing face = faces.get(rand.nextInt(faces.size()));
		IBlockState newState = this.getDefaultState().withProperty(getFaceProperty(face), true);
		Waterlogging.placeKeepingWater(world, target, newState, 3);
		return true;
	}

	@Override
	public void updateTick(World worldIn, BlockPos pos, IBlockState state, Random rand)
	{
		if (worldIn.isRemote || rand.nextInt(16) != 0)
		{
			return;
		}
		IBlockState current = worldIn.getBlockState(pos);
		if (current.getBlock() == this)
		{
			spreadOnce(worldIn, pos, current, rand);
		}
	}

	/* ------------------------------------------------------------------
	 * 骨粉（对应 26.3 的 performBonemeal / MultifaceSpreadeableBlock）
	 * ------------------------------------------------------------------ */

	public boolean canSpread(World world, BlockPos pos, IBlockState state)
	{
		if (!missingSpreadFaces(world, pos, state).isEmpty())
		{
			return true;
		}
		for (EnumFacing dir : EnumFacing.values())
		{
			BlockPos target = pos.offset(dir);
			if (!world.isBlockLoaded(target))
			{
				continue;
			}
			IBlockState targetState = world.getBlockState(target);
			if (targetState.getBlock() == this)
			{
				if (!missingSpreadFaces(world, target, targetState).isEmpty())
				{
					return true;
				}
			}
			else if (isAirOrWater(targetState) && !spreadFacesAt(world, target).isEmpty())
			{
				return true;
			}
		}
		return false;
	}

	@Override
	public boolean canGrow(World worldIn, BlockPos pos, IBlockState state, boolean isClient)
	{
		return canSpread(worldIn, pos, state);
	}

	@Override
	public boolean canUseBonemeal(World worldIn, Random rand, BlockPos pos, IBlockState state)
	{
		return true;
	}

	@Override
	public void grow(World worldIn, Random rand, BlockPos pos, IBlockState state)
	{
		// 26.3 的 performBonemeal 只做一次随机扩散；这里多试几次，避免随机方向落空时骨粉完全没反应。
		for (int i = 0; i < 4; i++)
		{
			IBlockState current = worldIn.getBlockState(pos);
			if (current.getBlock() != this)
			{
				break;
			}
			if (spreadOnce(worldIn, pos, current, rand))
			{
				break;
			}
		}
	}

	/* ------------------------------------------------------------------
	 * 碰撞箱 / 渲染 / 光照
	 * ------------------------------------------------------------------ */

	@Override
	public AxisAlignedBB getBoundingBox(IBlockState state, IBlockAccess source, BlockPos pos)
	{
		return NULL_AABB;
	}

	@Override
	public AxisAlignedBB getCollisionBoundingBox(IBlockState blockState, IBlockAccess worldIn, BlockPos pos)
	{
		return NULL_AABB;
	}

	@Override
	public boolean isOpaqueCube(IBlockState state)
	{
		return false;
	}

	@Override
	public boolean isFullCube(IBlockState state)
	{
		return false;
	}

	@Override
	public BlockFaceShape getBlockFaceShape(IBlockAccess worldIn, IBlockState state, BlockPos pos, EnumFacing face)
	{
		return BlockFaceShape.UNDEFINED;
	}

	@SideOnly(Side.CLIENT)
	@Override
	public boolean shouldSideBeRendered(IBlockState blockState, IBlockAccess blockAccess, BlockPos pos, EnumFacing side)
	{
		return true;
	}

	@SideOnly(Side.CLIENT)
	@Override
	public BlockRenderLayer getRenderLayer()
	{
		return BlockRenderLayer.CUTOUT_MIPPED;
	}

	@Override
	public int getLightValue(IBlockState state, IBlockAccess world, BlockPos pos)
	{
		return hasAnyFace(state) ? 7 : 0;
	}
}
