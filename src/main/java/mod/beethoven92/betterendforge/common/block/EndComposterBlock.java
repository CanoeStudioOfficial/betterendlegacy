package mod.beethoven92.betterendforge.common.block;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

import javax.annotation.Nullable;

import mod.beethoven92.betterendforge.BetterEnd;
import mod.beethoven92.betterendforge.common.tileentity.EndComposterTileEntity;
import net.minecraft.block.Block;
import net.minecraft.block.BlockBush;
import net.minecraft.block.BlockLeaves;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyInteger;
import net.minecraft.block.state.BlockFaceShape;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.init.SoundEvents;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

public class EndComposterBlock extends Block
{
	private static final double THICKNESS = 2.0D / 16.0D;
	private static final AxisAlignedBB NORTH_WALL = new AxisAlignedBB(0.0D, 0.0D, 0.0D, 1.0D, 1.0D, THICKNESS);
	private static final AxisAlignedBB SOUTH_WALL = new AxisAlignedBB(0.0D, 0.0D, 1.0D - THICKNESS, 1.0D, 1.0D, 1.0D);
	private static final AxisAlignedBB WEST_WALL = new AxisAlignedBB(0.0D, 0.0D, 0.0D, THICKNESS, 1.0D, 1.0D);
	private static final AxisAlignedBB EAST_WALL = new AxisAlignedBB(1.0D - THICKNESS, 0.0D, 0.0D, 1.0D, 1.0D, 1.0D);

	public static final PropertyInteger LEVEL = PropertyInteger.create("level", 0, 8);
	public static final int READY = 8;
	public static final int FULL = 7;
	private static final int FINISH_TICKS = 20;
	private static final int EVENT_FILL = 1;

	public EndComposterBlock()
	{
		super(Material.WOOD);
		this.setLightOpacity(0);
		this.setDefaultState(this.blockState.getBaseState().withProperty(LEVEL, 0));
	}

	@Override
	protected BlockStateContainer createBlockState()
	{
		return new BlockStateContainer(this, LEVEL);
	}

	@Override
	public IBlockState getStateFromMeta(int meta)
	{
		return this.getDefaultState().withProperty(LEVEL, Math.min(meta, READY));
	}

	@Override
	public int getMetaFromState(IBlockState state)
	{
		return state.getValue(LEVEL);
	}

	@Override
	public boolean onBlockActivated(World world, BlockPos pos, IBlockState state, EntityPlayer player, EnumHand hand, EnumFacing facing, float hitX, float hitY, float hitZ)
	{
		int level = state.getValue(LEVEL);
		ItemStack held = player.getHeldItem(hand);

		if (level < READY && chanceFor(held) > 0.0F)
		{
			if (level < FULL && !world.isRemote)
			{
				boolean grew = insert(world, pos, state, held);
				fillEffects(world, pos, grew);
				if (!player.capabilities.isCreativeMode)
				{
					held.shrink(1);
				}
			}
			return true;
		}
		if (level == READY)
		{
			harvest(world, pos, state);
			return true;
		}
		return false;
	}

	private void harvest(World world, BlockPos pos, IBlockState state)
	{
		if (!world.isRemote)
		{
			EntityItem item = new EntityItem(world,
					pos.getX() + world.rand.nextFloat() * 0.7F + 0.15F,
					pos.getY() + world.rand.nextFloat() * 0.7F + 0.060000002F + 0.6D,
					pos.getZ() + world.rand.nextFloat() * 0.7F + 0.15F, new ItemStack(Items.DYE, 1, 15));
			item.setDefaultPickupDelay();
			world.spawnEntity(item);
			world.setBlockState(pos, state.withProperty(LEVEL, 0), 3);
		}
		world.playSound(null, pos, SoundEvents.BLOCK_GRASS_PLACE, SoundCategory.BLOCKS, 1.0F, 1.0F);
	}

	private static boolean insert(World world, BlockPos pos, IBlockState state, ItemStack stack)
	{
		int level = state.getValue(LEVEL);
		float chance = chanceFor(stack);
		if ((level != 0 || chance <= 0.0F) && !(world.rand.nextDouble() < chance))
		{
			return false;
		}
		int next = level + 1;
		world.setBlockState(pos, state.withProperty(LEVEL, next), 3);
		if (next == FULL)
		{
			world.scheduleUpdate(pos, state.getBlock(), FINISH_TICKS);
		}
		return true;
	}

	@Override
	public void updateTick(World world, BlockPos pos, IBlockState state, Random rand)
	{
		if (state.getValue(LEVEL) == FULL)
		{
			world.setBlockState(pos, state.withProperty(LEVEL, READY), 3);
			world.playSound(null, pos, SoundEvents.BLOCK_WOOD_PLACE, SoundCategory.BLOCKS, 1.0F, 1.2F);
		}
	}

	@Override
	public void onBlockAdded(World world, BlockPos pos, IBlockState state)
	{
		super.onBlockAdded(world, pos, state);
		if (state.getValue(LEVEL) == FULL)
		{
			world.scheduleUpdate(pos, this, FINISH_TICKS);
		}
	}

	public static void fillEffects(World world, BlockPos pos, boolean success)
	{
		world.playSound(null, pos, SoundEvents.BLOCK_GRASS_PLACE, SoundCategory.BLOCKS, 1.0F, success ? 1.2F : 0.8F);
		IBlockState state = world.getBlockState(pos);
		if (state.getBlock() instanceof EndComposterBlock)
		{
			world.addBlockEvent(pos, state.getBlock(), EVENT_FILL, success ? 1 : 0);
		}
	}

	@Override
	public boolean eventReceived(IBlockState state, World world, BlockPos pos, int id, int param)
	{
		if (id != EVENT_FILL)
		{
			return super.eventReceived(state, world, pos, id, param);
		}
		if (world.isRemote)
		{
			double floor = floorHeight(state);
			for (int i = 0; i < 6; i++)
			{
				world.spawnParticle(param > 0 ? EnumParticleTypes.VILLAGER_HAPPY : EnumParticleTypes.CLOUD,
						pos.getX() + 0.3D + world.rand.nextDouble() * 0.4D,
						pos.getY() + floor + 0.1D,
						pos.getZ() + 0.3D + world.rand.nextDouble() * 0.4D,
						0.0D, 0.0D, 0.0D);
			}
		}
		return true;
	}

	public static void empty(World world, BlockPos pos)
	{
		IBlockState state = world.getBlockState(pos);
		if (state.getBlock() instanceof EndComposterBlock && state.getValue(LEVEL) == READY)
		{
			world.setBlockState(pos, state.withProperty(LEVEL, 0), 3);
		}
	}

	public static void compostFromHopper(World world, BlockPos pos, ItemStack stack)
	{
		compostOne(world, pos, stack, true);
	}

	public static boolean compostOne(World world, BlockPos pos, ItemStack stack, boolean effects)
	{
		IBlockState state = world.getBlockState(pos);
		if (!(state.getBlock() instanceof EndComposterBlock) || state.getValue(LEVEL) >= FULL || chanceFor(stack) <= 0.0F)
		{
			return false;
		}
		boolean grew = insert(world, pos, state, stack);
		if (effects)
		{
			fillEffects(world, pos, grew);
		}
		return grew;
	}

	public static boolean isFull(World world, BlockPos pos)
	{
		IBlockState state = world.getBlockState(pos);
		return state.getBlock() instanceof EndComposterBlock && state.getValue(LEVEL) >= FULL;
	}

	public static boolean isReady(World world, BlockPos pos)
	{
		IBlockState state = world.getBlockState(pos);
		return state.getBlock() instanceof EndComposterBlock && state.getValue(LEVEL) == READY;
	}

	public static void takeBoneMeal(World world, BlockPos pos)
	{
		IBlockState state = world.getBlockState(pos);
		if (state.getBlock() instanceof EndComposterBlock && state.getValue(LEVEL) == READY)
		{
			((EndComposterBlock) state.getBlock()).harvest(world, pos, state);
		}
	}

	private static final Map<String, Float> END_COMPOST = new HashMap<>();

	private static void addCompost(float chance, String... names)
	{
		for (String name : names)
		{
			END_COMPOST.put(name, chance);
		}
	}

	static
	{
		addCompost(1.0F,
				"blossom_berry", "blossom_berry_jelly", "bolux_mushroom_cooked", "cave_pumpkin_pie",
				"chorus_mushroom_cooked", "end_fish_cooked", "sweet_berry_jelly");
		addCompost(0.85F, "shadow_berry_cooked", "shadow_berry_jelly");
		addCompost(0.65F,
				"amaranita_lantern", "blue_vine_lantern", "glowing_pillar_luminophor",
				"mossy_glowshroom_hymenophore", "umbrella_cluster_juice");
		addCompost(0.3F,
				"amaranita_fur", "amber_root_raw", "blue_vine_fur", "cave_bush", "chorus_mushroom_raw",
				"dragon_tree_leaves", "glowing_pillar_leaves", "helix_tree_leaves", "lacugrove_leaves",
				"lucernia_leaves", "lucernia_outer_leaves", "mossy_glowshroom_fur", "pythadendron_leaves",
				"shadow_berry_raw", "tenanea_leaves", "tenanea_outer_leaves", "umbrella_tree_membrane");
		addCompost(0.1F,
				"aeridium", "amber_grass", "amber_root_seed", "aurant_polypore", "blooming_cooksonia",
				"blossom_berry_seed", "blue_vine", "blue_vine_seed", "bolux_mushroom", "bubble_coral",
				"bulb_moss", "bulb_vine", "bulb_vine_seed", "bushy_grass", "cave_grass", "cave_pumpkin_seed",
				"charnia_cyan", "charnia_green", "charnia_light_blue", "charnia_orange", "charnia_purple",
				"charnia_red", "chorus_grass", "chorus_mushroom_seed", "clawfern", "creeping_moss",
				"crystal_grass", "crystal_moss_cover", "cyan_moss", "dense_vine", "dragon_tree_sapling",
				"end_fish_raw", "end_lily", "end_lily_seed", "end_lotus_flower", "end_lotus_leaf",
				"end_lotus_seed", "filalux", "filalux_wings", "flamaea", "flammalix", "fracturn", "globulagus",
				"glowing_pillar_roots", "glowing_pillar_seed", "helix_tree_sapling", "hydralux",
				"hydralux_petal_block", "hydralux_sapling", "inflexia", "jungle_fern", "jungle_grass",
				"jungle_vine", "lacugrove_sapling", "lamellarium", "lanceleaf", "lanceleaf_seed",
				"large_amaranita_mushroom", "lucernia_sapling", "lumecorn_seed", "lutebus", "magnula",
				"mossy_glowshroom_sapling", "murkweed", "needlegrass", "orango", "pond_anemone",
				"purple_polypore", "pythadendron_sapling", "rubinea", "ruscus", "salteago", "shadow_berry",
				"shadow_plant", "small_amaranita_mushroom", "small_jellyshroom", "tail_moss",
				"tenanea_flowers", "tenanea_sapling", "tube_worm", "twisted_moss", "twisted_umbrella_moss",
				"twisted_umbrella_moss_tall", "twisted_vine", "umbrella_moss", "umbrella_moss_tall",
				"umbrella_tree_sapling", "vaiolush_fern");
	}

	public static float chanceFor(ItemStack stack)
	{
		if (stack.isEmpty())
		{
			return 0.0F;
		}
		Item item = stack.getItem();
		if (item == Items.CAKE || item == Items.PUMPKIN_PIE)
		{
			return 1.0F;
		}
		if (item == Items.BREAD || item == Items.BAKED_POTATO || item == Items.COOKIE)
		{
			return 0.85F;
		}
		if (item == Items.APPLE || item == Items.CARROT || item == Items.POTATO || item == Items.BEETROOT
				|| item == Items.WHEAT || item == Items.MELON)
		{
			return 0.65F;
		}
		if (item == Items.WHEAT_SEEDS || item == Items.BEETROOT_SEEDS || item == Items.MELON_SEEDS
				|| item == Items.PUMPKIN_SEEDS || item == Items.POISONOUS_POTATO || item == Items.BOWL)
		{
			return 0.3F;
		}
		if (item.getRegistryName() != null && BetterEnd.MOD_ID.equals(item.getRegistryName().getNamespace()))
		{
			Float chance = END_COMPOST.get(item.getRegistryName().getPath());
			return chance == null ? 0.0F : chance;
		}
		if (item instanceof ItemBlock)
		{
			Block block = ((ItemBlock) item).getBlock();
			if (block == Blocks.HAY_BLOCK || block == Blocks.BROWN_MUSHROOM_BLOCK || block == Blocks.RED_MUSHROOM_BLOCK)
			{
				return 0.85F;
			}
			if (block == Blocks.MELON_BLOCK || block == Blocks.PUMPKIN)
			{
				return 0.65F;
			}
			if (block instanceof BlockLeaves || block instanceof BlockBush || block == Blocks.TALLGRASS || block == Blocks.DEADBUSH)
			{
				return 0.3F;
			}
		}
		return 0.0F;
	}

	@Override
	public boolean hasTileEntity(IBlockState state)
	{
		return true;
	}

	@Override
	public TileEntity createTileEntity(World world, IBlockState state)
	{
		return new EndComposterTileEntity();
	}

	@Override
	public boolean hasComparatorInputOverride(IBlockState state)
	{
		return true;
	}

	@Override
	public int getComparatorInputOverride(IBlockState state, World world, BlockPos pos)
	{
		return state.getValue(LEVEL);
	}

	@Override
	public void addCollisionBoxToList(IBlockState state, World world, BlockPos pos, AxisAlignedBB entityBox, List<AxisAlignedBB> collidingBoxes, @Nullable Entity entity, boolean isActualState)
	{
		double floor = floorHeight(state);
		if (floor >= 1.0D)
		{
			addCollisionBoxToList(pos, entityBox, collidingBoxes, FULL_BLOCK_AABB);
			return;
		}
		addCollisionBoxToList(pos, entityBox, collidingBoxes, new AxisAlignedBB(0.0D, 0.0D, 0.0D, 1.0D, floor, 1.0D));
		addCollisionBoxToList(pos, entityBox, collidingBoxes, NORTH_WALL);
		addCollisionBoxToList(pos, entityBox, collidingBoxes, SOUTH_WALL);
		addCollisionBoxToList(pos, entityBox, collidingBoxes, WEST_WALL);
		addCollisionBoxToList(pos, entityBox, collidingBoxes, EAST_WALL);
	}

	private static double floorHeight(IBlockState state)
	{
		int level = state.getValue(LEVEL);
		return Math.min(16, Math.max(2, 1 + level * 2)) / 16.0D;
	}

	@Override
	public AxisAlignedBB getBoundingBox(IBlockState state, IBlockAccess source, BlockPos pos)
	{
		return FULL_BLOCK_AABB;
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
	public BlockFaceShape getBlockFaceShape(IBlockAccess world, IBlockState state, BlockPos pos, EnumFacing face)
	{
		return face == EnumFacing.UP ? BlockFaceShape.UNDEFINED : BlockFaceShape.SOLID;
	}
}
