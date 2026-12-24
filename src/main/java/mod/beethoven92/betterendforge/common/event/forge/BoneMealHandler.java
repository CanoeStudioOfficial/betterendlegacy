package mod.beethoven92.betterendforge.common.event.forge;

import mod.beethoven92.betterendforge.BetterEnd;
import mod.beethoven92.betterendforge.common.init.ModBiomes;
import mod.beethoven92.betterendforge.common.init.ModBlocks;
import mod.beethoven92.betterendforge.common.init.ModTags;
import mod.beethoven92.betterendforge.common.util.BlockHelper;
import mod.beethoven92.betterendforge.common.world.biome.BetterEndBiome;
import mod.beethoven92.betterendforge.common.world.feature.Mutable;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemDye;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.event.entity.player.AdvancementEvent;
import net.minecraftforge.event.entity.player.BonemealEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.Event;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;

@Mod.EventBusSubscriber(modid = BetterEnd.MOD_ID)
public class BoneMealHandler {
    private static final EnumFacing[] DIR = BlockHelper.makeHorizontal();
    private static final Mutable POS = new Mutable();
    
    @SubscribeEvent
    public static void onBonemealApplied(BonemealEvent event) {
        EntityPlayer player = event.getEntityPlayer();
        World world = event.getWorld();
        BlockPos blockPos = event.getPos();
        EnumHand hand = event.getHand();
        ItemStack itemstack = event.getStack();

        if (!world.isRemote) {
            // 26.3 BCLib BoneMealItemMixin：创造模式玩家对 FeatureSaplingBlock 使用骨粉时
            // 跳过 STAGE 与成功率判定，直接生成树（一次点击）。
            if (player != null && player.isCreative()
                    && world.getBlockState(blockPos).getBlock() instanceof mod.beethoven92.betterendforge.common.block.template.EndSaplingBlock) {
                mod.beethoven92.betterendforge.common.block.template.EndSaplingBlock sapling =
                        (mod.beethoven92.betterendforge.common.block.template.EndSaplingBlock) world.getBlockState(blockPos).getBlock();
                if (sapling.growFeatureNow(world, blockPos)) {
                    world.playEvent(2005, blockPos, 0);
                    event.setResult(Event.Result.ALLOW);
                }
                return;
            }
            BlockPos offseted = blockPos.offset(EnumFacing.UP);
            boolean endBiome = world.provider.getDimension() == 1; //world.getBiome(offseted).getCategory() == Category.THEEND;
            Block clicked = world.getBlockState(blockPos).getBlock();

            // 26.3: obsidian / dragon bone spread mossy variants from 3x3x3 neighbours when the block above is air
            if (clicked == ModBlocks.DRAGON_BONE_BLOCK || clicked == Blocks.OBSIDIAN) {
                Block source = clicked == ModBlocks.DRAGON_BONE_BLOCK ? ModBlocks.MOSSY_DRAGON_BONE : ModBlocks.MOSSY_OBSIDIAN;
                if (spreadFromNeighbours(world, blockPos, source)) {
                    if (player != null && !player.isCreative()) {
                        itemstack.shrink(1);
                    }
                    world.playEvent(2005, blockPos, 0);
                    event.setResult(Event.Result.ALLOW);
                    return;
                }
            }

            if (ModTags.END_GROUND.contains(clicked)) {
                boolean consume = false;
                if (clicked == (Blocks.END_STONE)) {
                    if (world.getBlockState(offseted).getBlock() == Blocks.WATER && endBiome) {
                        consume = growWaterGrass(world, blockPos);
                    } else if (world.getBlockState(offseted).getBlock() == Blocks.AIR) {
                        IBlockState nylium = getNylium(world, blockPos);
                        if (nylium != null) {
                            BlockHelper.setWithoutUpdate(world, blockPos, nylium);
                            consume = true;
                        }
                    }
                } else {
                    if (world.getBlockState(offseted).getBlock() == Blocks.WATER && endBiome) {
                        // FIX being able to use bone meal underwater on a block where plants already grew
                        if (world.getBlockState(offseted).getBlock() == (Blocks.WATER)) {
                            consume = growWaterGrass(world, blockPos);
                        }
                    } else if (world.getBlockState(offseted).getBlock() == Blocks.AIR) // FIX being able to use bone meal on a block where plants already grew
                    {
                        consume = growGrass(world, blockPos);
                    }
                }
                if (consume) {
                    if (!player.isCreative()) {
                        itemstack.shrink(1);
                    }
                    world.playEvent(2005, blockPos, 0);
                    event.setResult(Event.Result.ALLOW);
                }
            }
            // Prevents bonemeal generating sea grass underwater in end biomes.
            // 但如果点击的是可催熟的水下植物/种子（如 Hydralux Sapling、End Lotus Seed），
            // 必须放行给原版 IGrowable 逻辑，否则它们在水里永远无法用骨粉生长。
            else if (world.getBlockState(offseted).getBlock() == Blocks.WATER && endBiome
                    && !(world.getBlockState(blockPos).getBlock() instanceof net.minecraft.block.IGrowable)) {
                event.setResult(Event.Result.DENY);
            }
        }
        
    }


    private static boolean growGrass(World world, BlockPos pos) {
        int y1 = pos.getY() + 3;
        int y2 = pos.getY() - 3;
        boolean result = false;
        for (int i = 0; i < 64; i++) {
            int x = (int) (pos.getX() + world.rand.nextGaussian() * 2);
            int z = (int) (pos.getZ() + world.rand.nextGaussian() * 2);
            POS.setX(x);
            POS.setZ(z);
            for (int y = y1; y >= y2; y--) {
                POS.setY(y);
                BlockPos down = POS.down();
                if (world.isAirBlock(POS) && !world.isAirBlock(down)) {
                    IBlockState grass = getGrassState(world, down);
                    if (grass != null) {
                        BlockHelper.setWithoutUpdate(world, POS, grass);
                        result = true;
                    }
                    break;
                }
            }
        }
        return result;
    }

    private static boolean growWaterGrass(World world, BlockPos pos) {
        int y1 = pos.getY() + 3;
        int y2 = pos.getY() - 3;
        boolean result = false;
        for (int i = 0; i < 64; i++) {
            int x = (int) (pos.getX() + world.rand.nextGaussian() * 2);
            int z = (int) (pos.getZ() + world.rand.nextGaussian() * 2);
            POS.setX(x);
            POS.setZ(z);
            for (int y = y1; y >= y2; y--) {
                POS.setY(y);
                BlockPos down = POS.down();
                if (world.getBlockState(POS).getBlock() == (Blocks.WATER) && world.getBlockState(down).getMaterial().isSolid()) {
                    IBlockState grass = getWaterGrassState(world);
                    if (grass != null) {
                        BlockHelper.setWithoutUpdate(world, POS, grass);
                        result = true;
                    }
                    break;
                }
            }
        }
        return result;
    }

    private static IBlockState getGrassState(World world, BlockPos pos) {
        IBlockState state = world.getBlockState(pos);
        Block block = state.getBlock();
        if (block == ModBlocks.END_MOSS) {
            if (world.getBiome(pos).getRegistryName().equals(ModBiomes.GLOWING_GRASSLANDS.getID())) {
                return getWeightedGrassState(world.rand,
                        new Block[]{ModBlocks.CREEPING_MOSS, ModBlocks.UMBRELLA_MOSS, ModBlocks.BLOOMING_COOKSONIA,
                                ModBlocks.VAIOLUSH_FERN, ModBlocks.FRACTURN, ModBlocks.SALTEAGO, ModBlocks.TWISTED_UMBRELLA_MOSS},
                        new int[]{10, 10, 100, 100, 100, 100, 10});
            }
            return getWeightedGrassState(world.rand,
                    new Block[]{ModBlocks.CREEPING_MOSS, ModBlocks.UMBRELLA_MOSS},
                    new int[]{10, 10});
        } else if (block == ModBlocks.END_MYCELIUM) {
            return getWeightedGrassState(world.rand,
                    new Block[]{ModBlocks.CREEPING_MOSS, ModBlocks.UMBRELLA_MOSS},
                    new int[]{100, 100});
        } else if (block == ModBlocks.CAVE_MOSS) {
            return ModBlocks.CAVE_GRASS.getDefaultState();
        } else if (block == ModBlocks.CHORUS_NYLIUM) {
            return ModBlocks.CHORUS_GRASS.getDefaultState();
        } else if (block == ModBlocks.CRYSTAL_MOSS) {
            return ModBlocks.CRYSTAL_GRASS.getDefaultState();
        } else if (block == ModBlocks.AMBER_MOSS) {
            return ModBlocks.AMBER_GRASS.getDefaultState();
        } else if (block == ModBlocks.SHADOW_GRASS) {
            return ModBlocks.SHADOW_PLANT.getDefaultState();
        } else if (block == ModBlocks.PINK_MOSS) {
            return ModBlocks.BUSHY_GRASS.getDefaultState();
        } else if (block == ModBlocks.JUNGLE_MOSS) {
            return getWeightedGrassState(world.rand,
                    new Block[]{ModBlocks.JUNGLE_GRASS, ModBlocks.TWISTED_UMBRELLA_MOSS, ModBlocks.SMALL_JELLYSHROOM},
                    new int[]{100, 100, 10});
        } else if (block == ModBlocks.SANGNUM || block == ModBlocks.MOSSY_DRAGON_BONE || block == ModBlocks.MOSSY_OBSIDIAN) {
            return getWeightedGrassState(world.rand,
                    new Block[]{ModBlocks.CLAWFERN, ModBlocks.GLOBULAGUS, ModBlocks.SMALL_AMARANITA_MUSHROOM},
                    new int[]{100, 100, 10});
        } else if (block == ModBlocks.RUTISCUS) {
            if (world.getBiome(pos).getRegistryName().equals(ModBiomes.LANTERN_WOODS.getID())) {
                return getWeightedGrassState(world.rand,
                        new Block[]{ModBlocks.AERIDIUM, ModBlocks.BOLUX_MUSHROOM, ModBlocks.LAMELLARIUM},
                        new int[]{20, 5, 100});
            }
            return getWeightedGrassState(world.rand,
                    new Block[]{ModBlocks.ORANGO, ModBlocks.AERIDIUM, ModBlocks.LUTEBUS, ModBlocks.LAMELLARIUM},
                    new int[]{100, 20, 20, 100});
        }
        return null;
    }

    private static IBlockState getWaterGrassState(World world) {
        Block[] charnias = new Block[] {
                ModBlocks.CHARNIA_CYAN, ModBlocks.CHARNIA_GREEN, ModBlocks.CHARNIA_ORANGE,
                ModBlocks.CHARNIA_LIGHT_BLUE, ModBlocks.CHARNIA_PURPLE, ModBlocks.CHARNIA_RED
        };
        return charnias[world.rand.nextInt(charnias.length)].getDefaultState();
    }

    private static IBlockState getWeightedGrassState(Random rand, Block[] blocks, int[] weights) {
        int total = 0;
        for (int weight : weights) {
            total += weight;
        }
        int value = rand.nextInt(total);
        for (int i = 0; i < blocks.length; i++) {
            value -= weights[i];
            if (value < 0) {
                return blocks[i].getDefaultState();
            }
        }
        return blocks[blocks.length - 1].getDefaultState();
    }

    private static boolean spreadFromNeighbours(World world, BlockPos pos, Block source) {
        if (world.getBlockState(pos.up()).getBlock() != Blocks.AIR) {
            return false;
        }
        Map<IBlockState, Integer> sources = new HashMap<>();
        for (BlockPos test : BlockPos.getAllInBoxMutable(pos.add(-1, -1, -1), pos.add(1, 1, 1))) {
            IBlockState state = world.getBlockState(test);
            if (state.getBlock() == source) {
                sources.merge(state, 1, Integer::sum);
            }
        }
        if (sources.isEmpty()) {
            return false;
        }
        int total = 0;
        for (int weight : sources.values()) {
            total += weight;
        }
        int value = world.rand.nextInt(total);
        for (Map.Entry<IBlockState, Integer> entry : sources.entrySet()) {
            value -= entry.getValue();
            if (value < 0) {
                world.setBlockState(pos, entry.getKey(), 3);
                return true;
            }
        }
        return false;
    }

    private static void shuffle(Random random) {
        for (int i = 0; i < 4; i++) {
            int j = random.nextInt(4);
            EnumFacing d = DIR[i];
            DIR[i] = DIR[j];
            DIR[j] = d;
        }
    }

    private static IBlockState getNylium(World world, BlockPos pos) {
        shuffle(world.rand);
        for (EnumFacing dir : DIR) {
            IBlockState state = world.getBlockState(pos.offset(dir));
            if (BlockHelper.isEndNylium(state)) {
                return state;
            }
        }
        return null;
    }
}
