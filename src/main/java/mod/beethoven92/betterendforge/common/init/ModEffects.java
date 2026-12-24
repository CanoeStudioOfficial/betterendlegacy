package mod.beethoven92.betterendforge.common.init;

import mod.beethoven92.betterendforge.BetterEnd;
import mod.beethoven92.betterendforge.common.potion.EndVeilEffect;
import net.minecraft.init.Items;
import net.minecraft.init.PotionTypes;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.potion.PotionHelper;
import net.minecraft.potion.PotionType;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

@Mod.EventBusSubscriber(modid = BetterEnd.MOD_ID)
public class ModEffects 
{

	public static final Potion END_VEIL = new EndVeilEffect();

	public static final PotionType END_VEIL_TYPE = new PotionType(new PotionEffect(END_VEIL, 3600));
	public static final PotionType LONG_END_VEIL_TYPE = new PotionType("end_veil", new PotionEffect(END_VEIL, 9600));

	@SubscribeEvent
	public static void registerPotions(RegistryEvent.Register<Potion> evt)
	{
		evt.getRegistry().register(END_VEIL.setRegistryName(new ResourceLocation(BetterEnd.MOD_ID, "end_veil")));
	}

	@SubscribeEvent
	public static void registerPotionTypes(RegistryEvent.Register<PotionType> evt)
	{
		evt.getRegistry().register(END_VEIL_TYPE.setRegistryName(new ResourceLocation(BetterEnd.MOD_ID, "end_veil")));
		evt.getRegistry().register(LONG_END_VEIL_TYPE.setRegistryName(new ResourceLocation(BetterEnd.MOD_ID, "long_end_veil")));
	}

	public static void registerBrewing()
	{
		PotionHelper.addMix(PotionTypes.AWKWARD, ModItems.ENDER_DUST, END_VEIL_TYPE);
		PotionHelper.addMix(END_VEIL_TYPE, Items.REDSTONE, LONG_END_VEIL_TYPE);
		PotionHelper.addMix(PotionTypes.AWKWARD, net.minecraft.item.Item.getItemFromBlock(ModBlocks.MURKWEED), PotionTypes.NIGHT_VISION);
	}
}
