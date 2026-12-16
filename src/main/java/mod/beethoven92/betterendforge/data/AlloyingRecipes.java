package mod.beethoven92.betterendforge.data;

import mod.beethoven92.betterendforge.BetterEnd;
import mod.beethoven92.betterendforge.common.init.ModBlocks;
import mod.beethoven92.betterendforge.common.init.ModItems;
import mod.beethoven92.betterendforge.common.recipes.AlloyingRecipe;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.Ingredient;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.registry.ForgeRegistries;

import java.util.ArrayList;
import java.util.function.Consumer;

public class AlloyingRecipes {
    private static ArrayList<AlloyingRecipe> recipes;

    public static void init() {
        recipes = new ArrayList<>();
        registerRecipes(recipes::add);
    }

    public static AlloyingRecipe findRecipe(ItemStack in1, ItemStack in2, World world) {
        for (AlloyingRecipe recipe : recipes) {
            InventoryCrafting inventoryCrafting = new InventoryCrafting(new Container()
            {
                public boolean canInteractWith(EntityPlayer playerIn)
                {
                    return false;
                }
            }, 9, 1);
            inventoryCrafting.setInventorySlotContents(0, in1);
            inventoryCrafting.setInventorySlotContents(1, in2);
            if (recipe.matches(inventoryCrafting, world)) {
                return recipe;
            }
        }
        return null;
    }

    private static ResourceLocation rl(String s) {
        return new ResourceLocation(BetterEnd.MOD_ID, s);
    }

    public static void registerRecipes(Consumer<AlloyingRecipe> consumer) {
        java.util.List<ItemStack> goldInputs = new ArrayList<>();
        goldInputs.add(new ItemStack(Blocks.GOLD_ORE));
        addRetroStack(goldInputs, "retrofuturelushcave", "deepslate_gold_ore", true);
        addRetroStack(goldInputs, "retrofuturelushcave", "raw_gold", false);
        Ingredient goldIngredient = Ingredient.fromStacks(goldInputs.toArray(new ItemStack[0]));
        consumer.accept(
                new AlloyingRecipe(
                        rl("additional_gold"), "",
                        goldIngredient,
                        goldIngredient,
                        new ItemStack(Items.GOLD_INGOT, 3),
                        3.0f, 350
                )
        );

        java.util.List<ItemStack> ironInputs = new ArrayList<>();
        ironInputs.add(new ItemStack(Blocks.IRON_ORE));
        addRetroStack(ironInputs, "retrofuturelushcave", "deepslate_iron_ore", true);
        addRetroStack(ironInputs, "retrofuturelushcave", "raw_iron", false);
        Ingredient ironIngredient = Ingredient.fromStacks(ironInputs.toArray(new ItemStack[0]));
        consumer.accept(
                new AlloyingRecipe(
                        rl("additional_iron"), "",
                        ironIngredient,
                        ironIngredient,
                        new ItemStack(Items.IRON_INGOT, 3),
                        2.1f, 350
                )
        );
        consumer.accept(
                new AlloyingRecipe(
                        rl("additional_thallasium"), "",
                        Ingredient.fromItem(Item.getItemFromBlock(ModBlocks.THALLASIUM.ore)),
                        Ingredient.fromItem(Item.getItemFromBlock(ModBlocks.THALLASIUM.ore)),
                        new ItemStack(ModBlocks.THALLASIUM.ingot, 3),
                        2.1f, 350
                )
        );
        consumer.accept(
                new AlloyingRecipe(
                        rl("terminite_ingot"), "",
                        Ingredient.fromItem(ModItems.ENDER_DUST),
                        Ingredient.fromItem(Items.IRON_INGOT),
                        new ItemStack(ModBlocks.TERMINITE.ingot, 1),
                        4.5f, 600
                )
        );
        consumer.accept(
                new AlloyingRecipe(
                        rl("terminite_ingot_thallasium"), "",
                        Ingredient.fromItem(ModItems.ENDER_DUST),
                        Ingredient.fromItem(ModBlocks.THALLASIUM.ingot),
                        new ItemStack(ModBlocks.TERMINITE.ingot, 1),
                        4.5f, 600
                )
        );
        Item copperIngot = retroItem("retrofuturelushcave", "copper_ingot");
        Item rawCopper = retroItem("retrofuturelushcave", "raw_copper");
        Item copperOre = retroItem("retrofuturelushcave", "copper_ore");
        Item deepslateCopperOre = retroItem("retrofuturelushcave", "deepslate_copper_ore");
        if (copperIngot != null)
        {
            java.util.List<ItemStack> copperInputs = new ArrayList<>();
            if (copperOre != null) copperInputs.add(new ItemStack(copperOre));
            if (deepslateCopperOre != null) copperInputs.add(new ItemStack(deepslateCopperOre));
            if (rawCopper != null) copperInputs.add(new ItemStack(rawCopper));
            if (!copperInputs.isEmpty())
            {
                Ingredient copperIngredient = Ingredient.fromStacks(copperInputs.toArray(new ItemStack[0]));
                consumer.accept(
                        new AlloyingRecipe(
                                rl("additional_copper"), "",
                                copperIngredient,
                                copperIngredient,
                                new ItemStack(copperIngot, 3),
                                3.0f, 350
                        )
                );
            }
        }

        Item netheriteScrap = retroItem("retrofuturenetherupdate", "netherite_scrap");
        Item ancientDebris = retroItem("retrofuturenetherupdate", "ancient_debris");
        if (netheriteScrap != null && ancientDebris != null)
        {
            Ingredient debrisIngredient = Ingredient.fromItem(ancientDebris);
            consumer.accept(
                    new AlloyingRecipe(
                            rl("additional_netherite"), "",
                            debrisIngredient,
                            debrisIngredient,
                            new ItemStack(netheriteScrap, 3),
                            6.0f, 1000
                    )
            );
        }

        Item netheriteIngot = retroItem("retrofuturenetherupdate", "netherite_ingot");
        Item aeterniumSecond = netheriteIngot != null ? netheriteIngot : Items.DIAMOND;
        consumer.accept(
                new AlloyingRecipe(
                        rl("aeternium_ingot"), "",
                        Ingredient.fromItem(ModBlocks.TERMINITE.ingot),
                        Ingredient.fromItem(aeterniumSecond),
                        new ItemStack(ModItems.AETERNIUM_INGOT, 1),
                        netheriteIngot != null ? 4.5f : 2.5f,
                        netheriteIngot != null ? 850 : 450
                )
        );

        consumer.accept(
                new AlloyingRecipe(
                        rl("thallasium_ingot"), "",
                        Ingredient.fromItem(Item.getItemFromBlock(ModBlocks.THALLASIUM.ore)),
                        Ingredient.fromStacks(ItemStack.EMPTY),
                        new ItemStack(ModBlocks.THALLASIUM.ingot, 1),
                        0.0f, 100
                )
        );
    }

    public static ArrayList<AlloyingRecipe> getRecipes() {
        return recipes;
    }

    private static Item retroItem(String namespace, String path) {
        Item item = ForgeRegistries.ITEMS.getValue(new ResourceLocation(namespace, path));
        return item == null ? null : item;
    }

    private static void addRetroStack(java.util.List<ItemStack> list, String namespace, String path, boolean block) {
        Item item;
        if (block) {
            net.minecraft.block.Block b = ForgeRegistries.BLOCKS.getValue(new ResourceLocation(namespace, path));
            item = b == null ? null : Item.getItemFromBlock(b);
        } else {
            item = retroItem(namespace, path);
        }
        if (item != null && item != Items.AIR) {
            list.add(new ItemStack(item));
        }
    }
}
