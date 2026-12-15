package mod.beethoven92.betterendforge.core.duck;

import net.minecraft.item.ItemStack;
import net.minecraft.util.NonNullList;

/**
 * Duck interface injected into {@code TileEntityFurnace} by
 * {@link mod.beethoven92.betterendforge.core.asm.BetterEndTransformer}.
 * Replaces the former Mixin {@code @Accessor} / {@code @Invoker} declarations.
 */
public interface TileEntityFurnaceAccessor {

    int getFurnaceBurnTime();

    void setFurnaceBurnTime(int newValue);

    void setCurrentItemBurnTime(int newValue);

    int getCookTime();

    void setCookTime(int newValue);

    int getTotalCookTime();

    void setTotalCookTime(int newValue);

    NonNullList<ItemStack> getFurnaceItemStacks();

    boolean invokeCanSmelt();
}
