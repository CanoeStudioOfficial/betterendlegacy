package mod.beethoven92.betterendforge.common.block;

import mod.beethoven92.betterendforge.common.block.template.EndCropBlock;
import mod.beethoven92.betterendforge.common.init.ModBlocks;
import mod.beethoven92.betterendforge.common.init.ModItems;
import net.minecraft.block.Block;
import net.minecraft.block.BlockCrops;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.world.IBlockAccess;

import java.util.ArrayList;
import java.util.List;

public class ShadowBerryBlock extends EndCropBlock {
    private static final AxisAlignedBB SHAPE = new AxisAlignedBB(1 / 16.0, 0, 1 / 16.0, 15 / 16.0, 8 / 16.0, 15 / 16.0);

    public ShadowBerryBlock() {
        super(Material.PLANTS, ModBlocks.SHADOW_GRASS);
    }

    @Override
    public AxisAlignedBB getBoundingBox(IBlockState state, IBlockAccess source, BlockPos pos) {
        return SHAPE;
    }

    @Override
    protected void addMatureDrops(net.minecraft.util.NonNullList<ItemStack> drops, int fortune) {
        drops.add(new ItemStack(ModItems.SHADOW_BERRY_RAW, 1 + RANDOM.nextInt(2), 0));
        drops.add(new ItemStack(this, 1 + RANDOM.nextInt(3), 0));
    }
}
