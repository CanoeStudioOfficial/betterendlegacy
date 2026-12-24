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
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.BlockRenderLayer;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

/**
 * 对应 26.3 的 {@code CrystalMossCoverBlock}（继承 {@code MultifaceSpreadeableBlock} + {@code BonemealableBlock}）。
 * 1.12 没有 MultifaceBlock，且方块 metadata 只有 4 位，因此沿用 RetroFuture 的
 * {@code BlockGlowLichen} 做法：把上下两个面拆成 4 个内部方块变体（none / down / up / up_down），
 * 每个变体只保留 4 个水平面属性（16 个状态正好放进 4 位 metadata）：
 * <ul>
 *   <li>掩码为 6 位，位序号与 {@link EnumFacing#getIndex()} 一致；低 2 位（down/up）选择变体方块，
 *       高 4 位（north/south/west/east）存在方块属性里。</li>
 *   <li>无碰撞箱、可穿过，渲染在 {@code CUTOUT_MIPPED}，任意一面存在时发 7 级光（同 26.3 的
 *       {@code GlowLichenBlock.emission(7)}）。</li>
 *   <li>含水直接走 RetroFutureCore 的 {@link Waterloggable}/{@link Waterlogging}，不需要额外的方块状态。</li>
 * </ul>
 */
public class CrystalMossCoverBlock extends Block implements IGrowable, Waterloggable
{
	public static final PropertyBool NORTH = PropertyBool.create("north");
	public static final PropertyBool SOUTH = PropertyBool.create("south");
	public static final PropertyBool WEST = PropertyBool.create("west");
	public static final PropertyBool EAST = PropertyBool.create("east");

	private static final PropertyBool[] SIDES = {NORTH, SOUTH, WEST, EAST};
	private static final EnumFacing[] SIDE_FACES = {EnumFacing.NORTH, EnumFacing.SOUTH, EnumFacing.WEST, EnumFacing.EAST};

	private static final Block[] BLOCKS = new Block[4];
	public static final String[] NAMES = {"crystal_moss_cover", "crystal_moss_cover_down", "crystal_moss_cover_up", "crystal_moss_cover_up_down"};

	/** 0=无上下, 1=down, 2=up, 3=up+down */
	private final int vertical;

	public CrystalMossCoverBlock(int index)
	{
		super(Material.VINE);
		this.vertical = index & 3;
		BLOCKS[this.vertical] = this;
		this.setSoundType(SoundType.PLANT);
		this.setDefaultState(this.blockState.getBaseState().withProperty(NORTH, false).withProperty(SOUTH, false)
				.withProperty(WEST, false).withProperty(EAST, false));
		this.setTickRandomly(true);
	}

	/* ------------------------------------------------------------------
	 * 面掩码 <-> 方块状态（掩码位与 EnumFacing#getIndex() 一致，同 RetroFuture BlockGlowLichen）
	 * ------------------------------------------------------------------ */

	public static IBlockState of(int mask)
	{
		mask &= 0x3F;
		if (mask == 0)
		{
			return Blocks.AIR.getDefaultState();
		}
		IBlockState state = BLOCKS[mask & 3].getDefaultState();
		for (int i = 0; i < 4; i++)
		{
			state = state.withProperty(SIDES[i], (mask & (1 << SIDE_FACES[i].getIndex())) != 0);
		}
		return state;
	}

	public static int faces(IBlockState state)
	{
		if (!(state.getBlock() instanceof CrystalMossCoverBlock))
		{
			return 0;
		}
		int mask = ((CrystalMossCoverBlock) state.getBlock()).vertical;
		for (int i = 0; i < 4; i++)
		{
			if (state.getValue(SIDES[i]))
			{
				mask |= 1 << SIDE_FACES[i].getIndex();
			}
		}
		return mask;
	}

	public static boolean has(int mask, EnumFacing face)
	{
		return (mask & (1 << face.getIndex())) != 0;
	}

	public static boolean hasAnyFace(IBlockState state)
	{
		return faces(state) != 0;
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
		return !(support.getBlock() instanceof CrystalMossCoverBlock) && support.isSideSolid(world, supportPos, faceTowardCover);
	}

	/** 蔓延/地物用：只能附着在 crystal_moss 或 end_stone 的实心面上。 */
	public static boolean canSpreadOnto(IBlockAccess world, BlockPos supportPos, EnumFacing faceTowardCover)
	{
		IBlockState support = world.getBlockState(supportPos);
		return isSpreadSupport(support.getBlock()) && support.isSideSolid(world, supportPos, faceTowardCover);
	}

	private boolean canCoverReplace(IBlockAccess world, BlockPos pos, IBlockState state)
	{
		if (state.getBlock() instanceof CrystalMossCoverBlock)
		{
			return true;
		}
		if (isAirOrWater(state))
		{
			return true;
		}
		return state.getMaterial() != Material.LAVA && state.getBlock().isReplaceable(world, pos);
	}

	/* ------------------------------------------------------------------
	 * 方块状态
	 * ------------------------------------------------------------------ */

	@Override
	protected BlockStateContainer createBlockState()
	{
		return new BlockStateContainer(this, NORTH, SOUTH, WEST, EAST);
	}

	@Override
	public IBlockState getStateFromMeta(int meta)
	{
		IBlockState state = this.getDefaultState();
		for (int i = 0; i < 4; i++)
		{
			state = state.withProperty(SIDES[i], (meta & (1 << i)) != 0);
		}
		return state;
	}

	@Override
	public int getMetaFromState(IBlockState state)
	{
		int meta = 0;
		for (int i = 0; i < 4; i++)
		{
			if (state.getValue(SIDES[i]))
			{
				meta |= 1 << i;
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
		int mask = faces(existing) | (1 << face.getIndex());
		return of(mask);
	}

	@Override
	public boolean canPlaceBlockOnSide(World worldIn, BlockPos pos, EnumFacing side)
	{
		EnumFacing face = side.getOpposite();
		IBlockState existing = worldIn.getBlockState(pos);
		if (existing.getBlock() instanceof CrystalMossCoverBlock)
		{
			if (has(faces(existing), face))
			{
				return false;
			}
		}
		else if (!canCoverReplace(worldIn, pos, existing))
		{
			return false;
		}
		return canAttachTo(worldIn, pos.offset(face), side);
	}

	@Override
	public boolean isReplaceable(IBlockAccess world, BlockPos pos)
	{
		return true;
	}

	@Override
	public void neighborChanged(IBlockState state, World worldIn, BlockPos pos, Block blockIn, BlockPos fromPos)
	{
		if (worldIn.isRemote)
		{
			return;
		}
		int mask = faces(state);
		int keep = 0;
		for (EnumFacing facing : EnumFacing.values())
		{
			if (has(mask, facing) && canAttachTo(worldIn, pos.offset(facing), facing.getOpposite()))
			{
				keep |= 1 << facing.getIndex();
			}
		}
		if (keep != mask)
		{
			worldIn.setBlockState(pos, of(keep), 3);
		}
	}

	/* ------------------------------------------------------------------
	 * 掉落 / 选取
	 * ------------------------------------------------------------------ */

	@Override
	public Item getItemDropped(IBlockState state, Random rand, int fortune)
	{
		return Item.getItemFromBlock(ModBlocks.CRYSTAL_MOSS_COVER);
	}

	@Override
	public ItemStack getPickBlock(IBlockState state, RayTraceResult target, World world, BlockPos pos, EntityPlayer player)
	{
		return new ItemStack(ModBlocks.CRYSTAL_MOSS_COVER);
	}

	/* ------------------------------------------------------------------
	 * 扩散（26.3 MultifaceSpreader 的简化规则）
	 * ------------------------------------------------------------------ */

	private static List<EnumFacing> missingSpreadFaces(IBlockAccess world, BlockPos pos, int mask)
	{
		List<EnumFacing> faces = new ArrayList<>();
		for (EnumFacing facing : EnumFacing.values())
		{
			if (!has(mask, facing) && canSpreadOnto(world, pos.offset(facing), facing.getOpposite()))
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
		if (world.isRemote || !(state.getBlock() instanceof CrystalMossCoverBlock))
		{
			return false;
		}
		int selfMask = faces(state);
		// ① 填满自身空缺面
		if (rand.nextBoolean())
		{
			List<EnumFacing> missing = missingSpreadFaces(world, pos, selfMask);
			if (!missing.isEmpty())
			{
				EnumFacing face = missing.get(rand.nextInt(missing.size()));
				Waterlogging.placeKeepingWater(world, pos, of(selfMask | (1 << face.getIndex())), 3);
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
		if (targetState.getBlock() instanceof CrystalMossCoverBlock)
		{
			int targetMask = faces(targetState);
			List<EnumFacing> missing = missingSpreadFaces(world, target, targetMask);
			if (!missing.isEmpty())
			{
				EnumFacing face = missing.get(rand.nextInt(missing.size()));
				Waterlogging.placeKeepingWater(world, target, of(targetMask | (1 << face.getIndex())), 3);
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
		Waterlogging.placeKeepingWater(world, target, of(1 << face.getIndex()), 3);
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
		if (current.getBlock() instanceof CrystalMossCoverBlock)
		{
			spreadOnce(worldIn, pos, current, rand);
		}
	}

	/* ------------------------------------------------------------------
	 * 骨粉（对应 26.3 的 performBonemeal / MultifaceSpreadeableBlock）
	 * ------------------------------------------------------------------ */

	public boolean canSpread(World world, BlockPos pos, IBlockState state)
	{
		if (state.getBlock() instanceof CrystalMossCoverBlock && !missingSpreadFaces(world, pos, faces(state)).isEmpty())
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
			if (targetState.getBlock() instanceof CrystalMossCoverBlock)
			{
				if (!missingSpreadFaces(world, target, faces(targetState)).isEmpty())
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
			if (!(current.getBlock() instanceof CrystalMossCoverBlock))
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
		return new AxisAlignedBB(0.0D, 0.0D, 0.0D, 0.0D, 0.0D, 0.0D);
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
		return faces(state) != 0 ? 7 : 0;
	}
}
