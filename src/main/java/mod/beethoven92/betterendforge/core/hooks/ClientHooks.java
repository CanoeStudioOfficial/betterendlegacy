package mod.beethoven92.betterendforge.core.hooks;

import mod.beethoven92.betterendforge.WorldRendererHelper;
import mod.beethoven92.betterendforge.client.ClientOptions;
import mod.beethoven92.betterendforge.common.init.ModItems;
import net.minecraft.client.entity.AbstractClientPlayer;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.util.ResourceLocation;

/**
 * Client only counterparts of {@link Hooks}. This class must never be loaded on a dedicated server.
 */
public final class ClientHooks {

    private ClientHooks() {}

    public static ResourceLocation elytraTexture(AbstractClientPlayer player) {
        if (player.getItemStackFromSlot(EntityEquipmentSlot.CHEST).getItem() == ModItems.ARMORED_ELYTRA) {
            return new ResourceLocation(mod.beethoven92.betterendforge.BetterEnd.MOD_ID, "textures/entity/elytra_armored.png");
        }
        if (player.getItemStackFromSlot(EntityEquipmentSlot.CHEST).getItem() == ModItems.CRYSTAL_ELYTRA) {
            return new ResourceLocation(mod.beethoven92.betterendforge.BetterEnd.MOD_ID, "textures/entity/elytra_crystalite.png");
        }
        return player.getLocationElytra();
    }

    public static void initWorldRenderer() {
        WorldRendererHelper.init();
    }

    /** @return true when the vanilla sky rendering has to be cancelled */
    public static boolean renderSkyEnd(int cloudTickCounter) {
        WorldRendererHelper.renderSkyEnd(cloudTickCounter);
        return ClientOptions.isCustomSky();
    }
}
