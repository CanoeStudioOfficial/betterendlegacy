package mod.beethoven92.betterendforge.common.block;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import mod.beethoven92.betterendforge.BetterEnd;
import mod.beethoven92.betterendforge.common.tileentity.EndFlowerPotTileEntity;
import net.minecraft.block.Block;
import net.minecraft.block.BlockContainer;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyInteger;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.SoundEvents;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumBlockRenderType;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

public class EndFlowerPotBlock extends BlockContainer
{
	public static final PropertyInteger POT_LIGHT = PropertyInteger.create("pot_light", 0, 3);
	private static final AxisAlignedBB POT_SHAPE = new AxisAlignedBB(0.25D, 0.0D, 0.25D, 0.75D, 0.5D, 0.75D);

	private static final Set<String> SOILS = new HashSet<>(Arrays.asList(
			"end_mycelium", "end_moss", "chorus_nylium", "cave_moss", "crystal_moss", "shadow_grass",
			"pink_moss", "amber_moss", "jungle_moss", "sangnum", "rutiscus", "pallidium_full"));

	private static final Set<String> PLANTS = new HashSet<>(Arrays.asList(
			"mossy_glowshroom_sapling", "pythadendron_sapling", "pythadendron_leaves", "end_lotus_flower",
			"lacugrove_sapling", "lacugrove_leaves", "dragon_tree_sapling", "dragon_tree_leaves",
			"tenanea_sapling", "tenanea_leaves", "helix_tree_sapling", "umbrella_tree_sapling",
			"lucernia_sapling", "lucernia_leaves", "umbrella_moss", "creeping_moss", "chorus_grass",
			"cave_grass", "crystal_grass", "shadow_plant", "bushy_grass", "amber_grass",
			"twisted_umbrella_moss", "jungle_grass", "blooming_cooksonia", "salteago", "vaiolush_fern",
			"fracturn", "clawfern", "globulagus", "orango", "aeridium", "lutebus", "lamellarium",
			"inflexia", "flammalix", "small_jellyshroom", "bolux_mushroom", "small_amaranita_mushroom",
			"neon_cactus", "shadow_berry", "blossom_berry_seed", "amber_root_seed", "chorus_mushroom_seed",
			"murkweed", "needlegrass"));

	public EndFlowerPotBlock()
	{
		super(Material.ROCK);
		this.setDefaultState(this.blockState.getBaseState().withProperty(POT_LIGHT, 0));
	}

	@Override
	public TileEntity createNewTileEntity(World worldIn, int meta)
	{
		return new EndFlowerPotTileEntity();
	}

	@Override
	public EnumBlockRenderType getRenderType(IBlockState state)
	{
		return EnumBlockRenderType.MODEL;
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
	public AxisAlignedBB getBoundingBox(IBlockState state, IBlockAccess source, BlockPos pos)
	{
		return POT_SHAPE;
	}

	@Override
	public AxisAlignedBB getCollisionBoundingBox(IBlockState blockState, IBlockAccess worldIn, BlockPos pos)
	{
		return POT_SHAPE;
	}

	@Override
	public int getLightValue(IBlockState state)
	{
		return state.getValue(POT_LIGHT) * 5;
	}

	@Override
	public int getLightValue(IBlockState state, IBlockAccess world, BlockPos pos)
	{
		return state.getValue(POT_LIGHT) * 5;
	}

	@Override
	public boolean onBlockActivated(World world, BlockPos pos, IBlockState state, EntityPlayer player, EnumHand hand, EnumFacing facing, float hitX, float hitY, float hitZ)
	{
		TileEntity tile = world.getTileEntity(pos);
		if (!(tile instanceof EndFlowerPotTileEntity))
		{
			return false;
		}
		EndFlowerPotTileEntity pot = (EndFlowerPotTileEntity) tile;
		ItemStack stack = player.getHeldItem(hand);

		if (pot.getSoil() == null)
		{
			Block block = blockFromItem(stack);
			if (!isPottableSoil(block))
			{
				return false;
			}
			if (!world.isRemote)
			{
				pot.setSoil(block);
				if (!player.isCreative())
				{
					stack.shrink(1);
				}
				world.playSound(null, pos, SoundEvents.BLOCK_GRASS_PLACE, SoundCategory.BLOCKS, 0.8F, 1.0F);
			}
			return true;
		}

		if (stack.isEmpty())
		{
			Block plant = pot.getPlant();
			Block soil = pot.getSoil();
			if (plant != null)
			{
				if (!world.isRemote)
				{
					pot.setPlant(null);
					giveItem(player, plant);
				}
				return true;
			}
			if (soil != null)
			{
				if (!world.isRemote)
				{
					pot.setSoil(null);
					giveItem(player, soil);
				}
				return true;
			}
			return true;
		}

		Block block = blockFromItem(stack);
		if (isPottablePlant(block))
		{
			if (!world.isRemote)
			{
				pot.setPlant(block);
				if (!player.isCreative())
				{
					stack.shrink(1);
				}
				world.playSound(null, pos, SoundEvents.ITEM_HOE_TILL, SoundCategory.BLOCKS, 0.8F, 1.0F);
			}
			return true;
		}
		return false;
	}

	private static Block blockFromItem(ItemStack stack)
	{
		if (stack.isEmpty() || !(stack.getItem() instanceof ItemBlock))
		{
			return null;
		}
		return ((ItemBlock) stack.getItem()).getBlock();
	}

	private static boolean isPottableSoil(Block block)
	{
		ResourceLocation name = block == null ? null : block.getRegistryName();
		return name != null && BetterEnd.MOD_ID.equals(name.getNamespace()) && SOILS.contains(name.getPath());
	}

	private static boolean isPottablePlant(Block block)
	{
		ResourceLocation name = block == null ? null : block.getRegistryName();
		return name != null && BetterEnd.MOD_ID.equals(name.getNamespace()) && PLANTS.contains(name.getPath());
	}

	private static void giveItem(EntityPlayer player, Block block)
	{
		Item item = Item.getItemFromBlock(block);
		if (item != null)
		{
			ItemStack stack = new ItemStack(item);
			if (!player.inventory.addItemStackToInventory(stack))
			{
				player.dropItem(stack, false);
			}
		}
	}

	@Override
	public void getDrops(net.minecraft.util.NonNullList<ItemStack> drops, IBlockAccess world, BlockPos pos, IBlockState state, int fortune)
	{
		if (world instanceof World)
		{
			TileEntity tile = ((World) world).getTileEntity(pos);
			if (tile instanceof EndFlowerPotTileEntity)
			{
				EndFlowerPotTileEntity pot = (EndFlowerPotTileEntity) tile;
				if (pot.getSoil() != null)
				{
					drops.add(new ItemStack(Item.getItemFromBlock(pot.getSoil())));
				}
				if (pot.getPlant() != null)
				{
					drops.add(new ItemStack(Item.getItemFromBlock(pot.getPlant())));
				}
			}
		}
		drops.add(new ItemStack(Item.getItemFromBlock(this)));
	}

	@Override
	public IBlockState getStateFromMeta(int meta)
	{
		return this.getDefaultState().withProperty(POT_LIGHT, meta & 3);
	}

	@Override
	public int getMetaFromState(IBlockState state)
	{
		return state.getValue(POT_LIGHT);
	}

	@Override
	protected BlockStateContainer createBlockState()
	{
		return new BlockStateContainer(this, POT_LIGHT);
	}
}
