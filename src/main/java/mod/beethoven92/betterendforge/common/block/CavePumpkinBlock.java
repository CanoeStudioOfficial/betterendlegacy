package mod.beethoven92.betterendforge.common.block;

import mod.beethoven92.betterendforge.common.init.ModBlocks;
import net.minecraft.block.Block;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyBool;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.item.ItemStack;
import net.minecraft.util.BlockRenderLayer;
import net.minecraft.util.NonNullList;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;

public class CavePumpkinBlock extends Block
{
	// 1.12 没有 BlockStateProperties.SMALL，这里自建同名布尔属性（blockstate 用 small=true/false）
	public static final PropertyBool SMALL = PropertyBool.create("small");

	// 26.3 的多盒选择/碰撞箱（大南瓜 3 个盒、小南瓜 3 个盒），1.12 每个状态只能返回单个 AABB，
	// 因此这里用各盒的并集外框代替。
	private static final AxisAlignedBB SHAPE_BIG = new AxisAlignedBB(0D, 0D, 0D, 1D, 1D, 1D);
	private static final AxisAlignedBB SHAPE_SMALL = new AxisAlignedBB(4D / 16D, 7D / 16D, 4D / 16D, 12D / 16D, 1D, 12D / 16D);

	public CavePumpkinBlock()
	{
		// 26.3 从 vanilla 南瓜复制属性：硬度/抗性 1、木质音效、橙色地图色
		super(Material.GOURD, MapColor.ADOBE);
		setSoundType(SoundType.WOOD);
		this.setDefaultState(this.blockState.getBaseState().withProperty(SMALL, false));
	}

	@Override
	protected BlockStateContainer createBlockState()
	{
		return new BlockStateContainer(this, SMALL);
	}

	@Override
	public IBlockState getStateFromMeta(int meta)
	{
		return this.getDefaultState().withProperty(SMALL, meta != 0);
	}

	@Override
	public int getMetaFromState(IBlockState state)
	{
		return state.getValue(SMALL) ? 1 : 0;
	}

	@Override
	public AxisAlignedBB getBoundingBox(IBlockState state, IBlockAccess source, BlockPos pos)
	{
		return state.getValue(SMALL) ? SHAPE_SMALL : SHAPE_BIG;
	}

	// 26.3：未成熟南瓜亮度 10，成熟南瓜亮度 15
	@Override
	public int getLightValue(IBlockState state, IBlockAccess world, BlockPos pos)
	{
		return state.getValue(SMALL) ? 10 : 15;
	}

	@Override
	public BlockRenderLayer getRenderLayer()
	{
		return BlockRenderLayer.CUTOUT;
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

	// 26.3 的战利品表：小南瓜掉 1 个种子，成熟南瓜掉自身（都是固定 1 个，与附魔无关）
	@Override
	public void getDrops(NonNullList<ItemStack> drops, IBlockAccess world, BlockPos pos, IBlockState state, int fortune)
	{
		if (state.getValue(SMALL))
		{
			drops.add(new ItemStack(ModBlocks.CAVE_PUMPKIN_SEED));
		}
		else
		{
			drops.add(new ItemStack(this));
		}
	}
}
