package mod.beethoven92.betterendforge.core.asm;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.FieldNode;
import org.objectweb.asm.tree.InsnList;
import org.objectweb.asm.tree.InsnNode;
import org.objectweb.asm.tree.JumpInsnNode;
import org.objectweb.asm.tree.LabelNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;
import org.objectweb.asm.tree.VarInsnNode;
import org.objectweb.asm.tree.FieldInsnNode;

import net.minecraft.launchwrapper.IClassTransformer;

/**
 * 纯 ASM 版补丁，替代原先的 21 个 Mixin 类。
 * <p>
 * 方法/字段通过 {@link NameResolver} 按描述符解析，因此开发环境（MCP 名）与生产环境（SRG 名）都能命中，
 * SRG 候选名来自 mcp_stable-39-1.12 的 methods.csv / fields.csv。
 */
public class BetterEndTransformer implements IClassTransformer {

    private static final Logger LOGGER = LogManager.getLogger("BetterEndCore");

    private static final String HOOKS = "mod/beethoven92/betterendforge/core/hooks/Hooks";
    private static final String CLIENT_HOOKS = "mod/beethoven92/betterendforge/core/hooks/ClientHooks";
    private static final String DUCK = "mod/beethoven92/betterendforge/core/duck/";

    private static final String ITEM = "Lnet/minecraft/item/Item;";
    private static final String ITEM_STACK = "Lnet/minecraft/item/ItemStack;";
    private static final String ITEM_STACK_GET_ITEM = "()" + ITEM;
    private static final String ELYTRA_ITEM_DESC = "(" + ITEM_STACK + ")" + ITEM;
    private static final String GET_ITEM_HOOK = "(" + ITEM_STACK + ")" + ITEM;

    private interface Editor {
        void edit(ClassNode cn);
    }

    @Override
    public byte[] transform(String name, String transformedName, byte[] basicClass) {
        if (basicClass == null) {
            return null;
        }
        String className = transformedName != null ? transformedName : name;
        try {
            Editor editor = editorFor(className);
            if (editor == null) {
                return basicClass;
            }
            ClassReader reader = new ClassReader(basicClass);
            ClassNode cn = new ClassNode();
            reader.accept(cn, ClassReader.SKIP_FRAMES);
            editor.edit(cn);
            ClassWriter writer = new ClassWriter(ClassWriter.COMPUTE_FRAMES) {
                @Override
                protected String getCommonSuperClass(String type1, String type2) {
                    return "java/lang/Object";
                }
            };
            cn.accept(writer);
            return writer.toByteArray();
        } catch (Throwable t) {
            LOGGER.error("[BetterEnd] 无法注入 " + className + "，保留原类", t);
            return basicClass;
        }
    }

    private Editor editorFor(String className) {
        switch (className) {
            // ---------------- 鞘翅相关：Redirect ItemStack.getItem() ----------------
            case "net.minecraft.entity.EntityLiving":
                return cn -> replaceGetItem(cn, "(Lnet/minecraft/item/ItemStack;)Lnet/minecraft/inventory/EntityEquipmentSlot;",
                        "getSlotForItemStack", "func_184640_d");

            case "net.minecraft.entity.EntityLivingBase":
                return cn -> {
                    replaceGetItem(cn, "()V", "updateElytra", "func_184616_r");
                    replaceGetItem(cn, "(" + ITEM_STACK + ")V", "playEquipSound", "func_184606_a_");
                };

            case "net.minecraft.entity.player.EntityPlayer":
                return cn -> replaceGetItem(cn, "(I" + ITEM_STACK + ")Z", "replaceItemInInventory", "func_174820_d");

            case "net.minecraft.client.entity.EntityPlayerSP":
                return cn -> replaceGetItem(cn, "()V", "onLivingUpdate", "func_70636_d");

            case "net.minecraft.network.NetHandlerPlayServer":
                return cn -> replaceGetItem(cn, "(Lnet/minecraft/network/play/client/CPacketEntityAction;)V",
                        "processEntityAction", "func_147357_a");

            case "net.minecraft.client.renderer.entity.layers.LayerElytra":
                return cn -> {
                    MethodNode mn = replaceGetItem(cn, "(Lnet/minecraft/client/entity/AbstractClientPlayer;FFFFFFF)V",
                            "doRenderLayer", "func_177141_a");
                    if (mn != null) {
                        replaceInvoke(mn, "net/minecraft/client/entity/AbstractClientPlayer",
                                "()Lnet/minecraft/util/ResourceLocation;", "getLocationElytra",
                                new MethodInsnNode(Opcodes.INVOKESTATIC, CLIENT_HOOKS, "elytraTexture",
                                        "(Lnet/minecraft/client/entity/AbstractClientPlayer;)Lnet/minecraft/util/ResourceLocation;", false));
                    }
                };

            // ---------------- duck 接口 ----------------
            case "net.minecraft.block.Block":
                return BetterEndTransformer::patchBlock;

            case "net.minecraft.tileentity.TileEntityFurnace":
                return BetterEndTransformer::patchFurnace;

            // ---------------- 紫颂植物 ----------------
            case "net.minecraft.block.BlockChorusFlower":
                return BetterEndTransformer::patchChorusFlower;

            case "net.minecraft.block.BlockChorusPlant":
                return BetterEndTransformer::patchChorusPlant;

            // ---------------- 末地尖塔 ----------------
            case "net.minecraft.world.gen.feature.WorldGenSpikes":
                return BetterEndTransformer::patchWorldGenSpikes;

            case "net.minecraft.world.gen.feature.WorldGenSpikes$EndSpike":
                return BetterEndTransformer::patchEndSpike;

            // ---------------- 末地城 ----------------
            case "net.minecraft.world.gen.structure.StructureEndCityPieces$CityTemplate":
                return BetterEndTransformer::patchEndCityTemplates;

            // ---------------- 末影人 / 区块发送 / 箱子 / 工作台 ----------------
            case "net.minecraft.entity.monster.EntityEnderman":
                return BetterEndTransformer::patchEnderman;

            case "net.minecraft.server.management.PlayerChunkMapEntry":
                return BetterEndTransformer::patchPlayerChunkMapEntry;

            case "net.minecraft.tileentity.TileEntityChest":
                return BetterEndTransformer::patchTileEntityChest;

            case "net.minecraft.inventory.ContainerWorkbench":
                return BetterEndTransformer::patchContainerWorkbench;

            // ---------------- 客户端天空渲染 ----------------
            case "net.minecraft.client.renderer.RenderGlobal":
                return BetterEndTransformer::patchRenderGlobal;

            default:
                return null;
        }
    }

    // ------------------------------------------------------------------
    // 通用工具
    // ------------------------------------------------------------------

    /** 把目标方法里所有 ItemStack#getItem() 调用替换成 Hooks.elytraItem(ItemStack)。 */
    private MethodNode replaceGetItem(ClassNode cn, String desc, String... names) {
        MethodNode mn = NameResolver.findMethod(cn, desc, names);
        if (mn == null) {
            LOGGER.warn("[BetterEnd] 未找到方法 {} {}", cn.name, String.join("/", names));
            return null;
        }
        for (AbstractInsnNode insn = mn.instructions.getFirst(); insn != null; insn = insn.getNext()) {
            if (insn.getOpcode() != Opcodes.INVOKEVIRTUAL) {
                continue;
            }
            MethodInsnNode mi = (MethodInsnNode) insn;
            if ("net/minecraft/item/ItemStack".equals(mi.owner) && ITEM_STACK_GET_ITEM.equals(mi.desc)) {
                mn.instructions.set(mi, new MethodInsnNode(Opcodes.INVOKESTATIC, HOOKS, "elytraItem",
                        GET_ITEM_HOOK, false));
            }
        }
        return mn;
    }

    private void replaceInvoke(MethodNode mn, String owner, String desc, String hookName, MethodInsnNode replacement) {
        for (AbstractInsnNode insn = mn.instructions.getFirst(); insn != null; insn = insn.getNext()) {
            if (insn.getOpcode() != Opcodes.INVOKEVIRTUAL) {
                continue;
            }
            MethodInsnNode mi = (MethodInsnNode) insn;
            if (owner.equals(mi.owner) && desc.equals(mi.desc) && hookName.equals(mi.name)) {
                mn.instructions.set(mi, replacement);
            }
        }
    }

    private static void addInterface(ClassNode cn, String internalName) {
        if (!cn.interfaces.contains(internalName)) {
            cn.interfaces.add(internalName);
        }
    }

    // ------------------------------------------------------------------
    // Block：@Invoker("setSoundType")
    // ------------------------------------------------------------------

    private static void patchBlock(ClassNode cn) {
        String desc = "(Lnet/minecraft/block/SoundType;)Lnet/minecraft/block/Block;";
        MethodNode setSoundType = NameResolver.findMethod(cn, desc, "setSoundType", "func_149672_a");
        if (setSoundType == null) {
            LOGGER.warn("[BetterEnd] Block#setSoundType 未找到，跳过 duck 接口注入");
            return;
        }
        addInterface(cn, DUCK + "BlockAccessor");
        if (NameResolver.findMethod(cn, desc, "invokeSetSoundType") != null) {
            return;
        }
        MethodNode mn = new MethodNode(Opcodes.ACC_PUBLIC, "invokeSetSoundType", desc, null, null);
        mn.instructions.add(new VarInsnNode(Opcodes.ALOAD, 0));
        mn.instructions.add(new VarInsnNode(Opcodes.ALOAD, 1));
        mn.instructions.add(new MethodInsnNode(Opcodes.INVOKEVIRTUAL, cn.name, setSoundType.name, desc, false));
        mn.instructions.add(new InsnNode(Opcodes.ARETURN));
        cn.methods.add(mn);
    }

    // ------------------------------------------------------------------
    // TileEntityFurnace：9 个 @Accessor / @Invoker 成员
    // ------------------------------------------------------------------

    private static void patchFurnace(ClassNode cn) {
        FieldNode burnTime = NameResolver.findField(cn, "I", "furnaceBurnTime", "field_145956_a");
        FieldNode itemBurnTime = NameResolver.findField(cn, "I", "currentItemBurnTime", "field_145963_i");
        FieldNode cookTime = NameResolver.findField(cn, "I", "cookTime", "field_174906_k");
        FieldNode totalCookTime = NameResolver.findField(cn, "I", "totalCookTime", "field_174905_l");
        FieldNode stacks = NameResolver.findField(cn, "Lnet/minecraft/util/NonNullList;", "furnaceItemStacks", "field_145957_n");
        MethodNode canSmelt = NameResolver.findMethod(cn, "()Z", "canSmelt", "func_145948_k");
        if (burnTime == null || itemBurnTime == null || cookTime == null || totalCookTime == null
                || stacks == null || canSmelt == null) {
            LOGGER.warn("[BetterEnd] TileEntityFurnace 成员解析失败，跳过 duck 接口注入");
            return;
        }
        addInterface(cn, DUCK + "TileEntityFurnaceAccessor");
        String owner = cn.name;
        addIntGetter(cn, owner, "getFurnaceBurnTime", burnTime.name);
        addIntSetter(cn, owner, "setFurnaceBurnTime", burnTime.name);
        addIntSetter(cn, owner, "setCurrentItemBurnTime", itemBurnTime.name);
        addIntGetter(cn, owner, "getCookTime", cookTime.name);
        addIntSetter(cn, owner, "setCookTime", cookTime.name);
        addIntGetter(cn, owner, "getTotalCookTime", totalCookTime.name);
        addIntSetter(cn, owner, "setTotalCookTime", totalCookTime.name);

        String stacksDesc = "()Lnet/minecraft/util/NonNullList;";
        if (NameResolver.findMethod(cn, stacksDesc, "getFurnaceItemStacks") == null) {
            MethodNode getter = new MethodNode(Opcodes.ACC_PUBLIC, "getFurnaceItemStacks", stacksDesc, null, null);
            getter.instructions.add(new VarInsnNode(Opcodes.ALOAD, 0));
            getter.instructions.add(new FieldInsnNode(Opcodes.GETFIELD, owner, stacks.name, stacks.desc));
            getter.instructions.add(new InsnNode(Opcodes.ARETURN));
            cn.methods.add(getter);
        }

        if (NameResolver.findMethod(cn, "()Z", "invokeCanSmelt") == null) {
            MethodNode invoker = new MethodNode(Opcodes.ACC_PUBLIC, "invokeCanSmelt", "()Z", null, null);
            invoker.instructions.add(new VarInsnNode(Opcodes.ALOAD, 0));
            invoker.instructions.add(new MethodInsnNode(Opcodes.INVOKEVIRTUAL, owner, canSmelt.name, "()Z", false));
            invoker.instructions.add(new InsnNode(Opcodes.IRETURN));
            cn.methods.add(invoker);
        }
    }

    private static void addIntGetter(ClassNode cn, String owner, String name, String field) {
        String desc = "()I";
        if (NameResolver.findMethod(cn, desc, name) != null) {
            return;
        }
        MethodNode mn = new MethodNode(Opcodes.ACC_PUBLIC, name, desc, null, null);
        mn.instructions.add(new VarInsnNode(Opcodes.ALOAD, 0));
        mn.instructions.add(new FieldInsnNode(Opcodes.GETFIELD, owner, field, "I"));
        mn.instructions.add(new InsnNode(Opcodes.IRETURN));
        cn.methods.add(mn);
    }

    private static void addIntSetter(ClassNode cn, String owner, String name, String field) {
        String desc = "(I)V";
        if (NameResolver.findMethod(cn, desc, name) != null) {
            return;
        }
        MethodNode mn = new MethodNode(Opcodes.ACC_PUBLIC, name, desc, null, null);
        mn.instructions.add(new VarInsnNode(Opcodes.ALOAD, 0));
        mn.instructions.add(new VarInsnNode(Opcodes.ILOAD, 1));
        mn.instructions.add(new FieldInsnNode(Opcodes.PUTFIELD, owner, field, "I"));
        mn.instructions.add(new InsnNode(Opcodes.RETURN));
        cn.methods.add(mn);
    }

    // ------------------------------------------------------------------
    // BlockChorusFlower
    // ------------------------------------------------------------------

    private static void patchChorusFlower(ClassNode cn) {
        String self = cn.name;

        MethodNode canPlace = NameResolver.findMethod(cn, "(Lnet/minecraft/world/World;Lnet/minecraft/util/math/BlockPos;)Z",
                "canPlaceBlockAt", "func_176196_c");
        if (canPlace != null) {
            InsnList code = new InsnList();
            code.add(new VarInsnNode(Opcodes.ALOAD, 1));
            code.add(new VarInsnNode(Opcodes.ALOAD, 2));
            code.add(new MethodInsnNode(Opcodes.INVOKESTATIC, HOOKS, "chorusFlowerCanPlace",
                    "(Lnet/minecraft/world/World;Lnet/minecraft/util/math/BlockPos;)Z", false));
            LabelNode skip = new LabelNode();
            code.add(new JumpInsnNode(Opcodes.IFEQ, skip));
            code.add(new InsnNode(Opcodes.ICONST_1));
            code.add(new InsnNode(Opcodes.IRETURN));
            code.add(skip);
            canPlace.instructions.insert(code);
        }

        MethodNode tick = NameResolver.findMethod(cn,
                "(Lnet/minecraft/world/World;Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/block/state/IBlockState;Ljava/util/Random;)V",
                "updateTick", "func_180650_b");
        if (tick != null) {
            InsnList code = new InsnList();
            code.add(new VarInsnNode(Opcodes.ALOAD, 0));
            code.add(new VarInsnNode(Opcodes.ALOAD, 1));
            code.add(new VarInsnNode(Opcodes.ALOAD, 2));
            code.add(new VarInsnNode(Opcodes.ALOAD, 3));
            code.add(new MethodInsnNode(Opcodes.INVOKESTATIC, HOOKS, "chorusFlowerTick",
                    "(" + "L" + self + ";" + "Lnet/minecraft/world/World;Lnet/minecraft/util/math/BlockPos;"
                            + "Lnet/minecraft/block/state/IBlockState;)Z", false));
            LabelNode skip = new LabelNode();
            code.add(new JumpInsnNode(Opcodes.IFEQ, skip));
            code.add(new InsnNode(Opcodes.RETURN));
            code.add(skip);
            tick.instructions.insert(code);
        }

        MethodNode die = NameResolver.findMethod(cn, "(Lnet/minecraft/world/World;Lnet/minecraft/util/math/BlockPos;)V",
                "placeDeadFlower", "func_185605_c");
        if (die != null) {
            InsnList code = new InsnList();
            code.add(new VarInsnNode(Opcodes.ALOAD, 0));
            code.add(new VarInsnNode(Opcodes.ALOAD, 1));
            code.add(new VarInsnNode(Opcodes.ALOAD, 2));
            code.add(new MethodInsnNode(Opcodes.INVOKESTATIC, HOOKS, "chorusFlowerDie",
                    "(L" + self + ";Lnet/minecraft/world/World;Lnet/minecraft/util/math/BlockPos;)V", false));
            code.add(new InsnNode(Opcodes.RETURN));
            die.instructions.clear();
            die.instructions.add(code);
            die.tryCatchBlocks.clear();
            die.localVariables = null;
        }

        String boxDesc = "(Lnet/minecraft/block/state/IBlockState;Lnet/minecraft/world/IBlockAccess;Lnet/minecraft/util/math/BlockPos;)Lnet/minecraft/util/math/AxisAlignedBB;";
        MethodNode box = NameResolver.findMethod(cn, boxDesc, "getBoundingBox", "func_185496_a");
        InsnList boxCode = new InsnList();
        boxCode.add(new VarInsnNode(Opcodes.ALOAD, 1));
        boxCode.add(new MethodInsnNode(Opcodes.INVOKESTATIC, HOOKS, "chorusFlowerBounds",
                "(Lnet/minecraft/block/state/IBlockState;)Lnet/minecraft/util/math/AxisAlignedBB;", false));
        boxCode.add(new InsnNode(Opcodes.ARETURN));
        if (box == null) {
            MethodNode added = new MethodNode(Opcodes.ACC_PUBLIC, "getBoundingBox", boxDesc, null, null);
            added.instructions.add(boxCode);
            cn.methods.add(added);
        } else {
            box.instructions.clear();
            box.instructions.add(boxCode);
            box.tryCatchBlocks.clear();
            box.localVariables = null;
        }

        MethodNode survive = NameResolver.findMethodAnyDesc(cn, "canSurvive", "func_185606_b");
        if (survive != null) {
            replaceGetBlockCalls(survive);
        }
    }

    // ------------------------------------------------------------------
    // BlockChorusPlant
    // ------------------------------------------------------------------

    private static void patchChorusPlant(ClassNode cn) {
        String self = cn.name;

        String placementDesc = "(Lnet/minecraft/world/World;Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/util/EnumFacing;FFFI"
                + "Lnet/minecraft/entity/EntityLivingBase;Lnet/minecraft/util/EnumHand;)Lnet/minecraft/block/state/IBlockState;";
        InsnList placementCode = new InsnList();
        placementCode.add(new VarInsnNode(Opcodes.ALOAD, 0));
        placementCode.add(new VarInsnNode(Opcodes.ALOAD, 1));
        placementCode.add(new VarInsnNode(Opcodes.ALOAD, 2));
        placementCode.add(new MethodInsnNode(Opcodes.INVOKESTATIC, HOOKS, "chorusPlantPlacement",
                "(L" + self + ";Lnet/minecraft/world/World;Lnet/minecraft/util/math/BlockPos;)Lnet/minecraft/block/state/IBlockState;", false));
        placementCode.add(new InsnNode(Opcodes.ARETURN));
        MethodNode placement = NameResolver.findMethod(cn, placementDesc, "getStateForPlacement", "func_180642_a");
        if (placement == null) {
            MethodNode added = new MethodNode(Opcodes.ACC_PUBLIC, "getStateForPlacement", placementDesc, null, null);
            added.instructions.add(placementCode);
            cn.methods.add(added);
        } else {
            placement.instructions.clear();
            placement.instructions.add(placementCode);
            placement.tryCatchBlocks.clear();
            placement.localVariables = null;
        }

        String placedDesc = "(Lnet/minecraft/world/World;Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/block/state/IBlockState;"
                + "Lnet/minecraft/entity/EntityLivingBase;" + ITEM_STACK + ")V";
        InsnList placedCode = new InsnList();
        placedCode.add(new VarInsnNode(Opcodes.ALOAD, 1));
        placedCode.add(new VarInsnNode(Opcodes.ALOAD, 2));
        placedCode.add(new MethodInsnNode(Opcodes.INVOKESTATIC, HOOKS, "chorusPlantPlaced",
                "(Lnet/minecraft/world/World;Lnet/minecraft/util/math/BlockPos;)V", false));
        placedCode.add(new InsnNode(Opcodes.RETURN));
        MethodNode placed = NameResolver.findMethod(cn, placedDesc, "onBlockPlacedBy", "func_180633_a");
        if (placed == null) {
            MethodNode added = new MethodNode(Opcodes.ACC_PUBLIC, "onBlockPlacedBy", placedDesc, null, null);
            added.instructions.add(placedCode);
            cn.methods.add(added);
        } else {
            placed.instructions.clear();
            placed.instructions.add(placedCode);
            placed.tryCatchBlocks.clear();
            placed.localVariables = null;
        }

        MethodNode survive = NameResolver.findMethodAnyDesc(cn, "canSurviveAt", "func_185608_b");
        if (survive != null) {
            replaceGetBlockCalls(survive);
        }

        MethodNode actual = NameResolver.findMethod(cn,
                "(Lnet/minecraft/block/state/IBlockState;Lnet/minecraft/world/IBlockAccess;Lnet/minecraft/util/math/BlockPos;)Lnet/minecraft/block/state/IBlockState;",
                "getActualState", "func_176221_a");
        if (actual != null) {
            replaceGetBlockCalls(actual);
        }
    }

    /** 把方法内所有 IBlockState#getBlock() 调用替换成 Hooks.endGroundBlock(IBlockState)。 */
    private static void replaceGetBlockCalls(MethodNode mn) {
        for (AbstractInsnNode insn = mn.instructions.getFirst(); insn != null; insn = insn.getNext()) {
            if (insn.getOpcode() != Opcodes.INVOKEVIRTUAL) {
                continue;
            }
            MethodInsnNode mi = (MethodInsnNode) insn;
            if ("net/minecraft/block/state/IBlockState".equals(mi.owner) && "()Lnet/minecraft/block/Block;".equals(mi.desc)) {
                mn.instructions.set(mi, new MethodInsnNode(Opcodes.INVOKESTATIC, HOOKS, "endGroundBlock",
                        "(Lnet/minecraft/block/state/IBlockState;)Lnet/minecraft/block/Block;", false));
            }
        }
    }

    // ------------------------------------------------------------------
    // WorldGenSpikes
    // ------------------------------------------------------------------

    private static void patchWorldGenSpikes(ClassNode cn) {
        MethodNode generate = NameResolver.findMethod(cn,
                "(Lnet/minecraft/world/World;Ljava/util/Random;Lnet/minecraft/util/math/BlockPos;)Z",
                "generate", "func_180709_b");
        if (generate == null) {
            LOGGER.warn("[BetterEnd] WorldGenSpikes#generate 未找到");
            return;
        }
        FieldNode spike = NameResolver.findSingleField(cn, "Lnet/minecraft/world/gen/feature/WorldGenSpikes$EndSpike;");
        FieldNode invulnerable = NameResolver.findField(cn, "Z", "crystalInvulnerable", "field_186145_a");
        FieldNode beam = NameResolver.findField(cn, "Lnet/minecraft/util/math/BlockPos;", "beamTarget", "field_186147_c");
        if (spike == null || invulnerable == null || beam == null) {
            LOGGER.warn("[BetterEnd] WorldGenSpikes 字段解析失败，跳过");
            return;
        }

        InsnList code = new InsnList();
        code.add(new VarInsnNode(Opcodes.ALOAD, 1));
        code.add(new VarInsnNode(Opcodes.ALOAD, 2));
        code.add(new VarInsnNode(Opcodes.ALOAD, 3));
        code.add(new VarInsnNode(Opcodes.ALOAD, 0));
        code.add(new FieldInsnNode(Opcodes.GETFIELD, cn.name, spike.name, spike.desc));
        code.add(new VarInsnNode(Opcodes.ALOAD, 0));
        code.add(new FieldInsnNode(Opcodes.GETFIELD, cn.name, invulnerable.name, "Z"));
        code.add(new VarInsnNode(Opcodes.ALOAD, 0));
        code.add(new FieldInsnNode(Opcodes.GETFIELD, cn.name, beam.name, beam.desc));
        code.add(new MethodInsnNode(Opcodes.INVOKESTATIC, HOOKS, "spikeGenerate",
                "(Lnet/minecraft/world/World;Ljava/util/Random;Lnet/minecraft/world/gen/feature/WorldGenSpikes$EndSpike;Z"
                        + "Lnet/minecraft/util/math/BlockPos;)V", false));
        code.add(new InsnNode(Opcodes.ICONST_0));
        code.add(new InsnNode(Opcodes.IRETURN));
        generate.instructions.insert(code);
    }

    private static void patchEndSpike(ClassNode cn) {
        MethodNode getHeight = NameResolver.findMethod(cn, "()I", "getHeight", "func_186149_d");
        FieldNode height = NameResolver.findField(cn, "I", "height", "field_186158_d");
        if (getHeight == null || height == null) {
            LOGGER.warn("[BetterEnd] EndSpike#getHeight/height 未解析到，跳过");
            return;
        }
        InsnList code = new InsnList();
        code.add(new MethodInsnNode(Opcodes.INVOKESTATIC,
                "mod/beethoven92/betterendforge/common/world/generator/GeneratorOptions",
                "isDirectSpikeHeight", "()Z", false));
        LabelNode skip = new LabelNode();
        code.add(new JumpInsnNode(Opcodes.IFNE, skip));
        code.add(new VarInsnNode(Opcodes.ALOAD, 0));
        code.add(new VarInsnNode(Opcodes.ALOAD, 0));
        code.add(new FieldInsnNode(Opcodes.GETFIELD, cn.name, height.name, "I"));
        code.add(new MethodInsnNode(Opcodes.INVOKESTATIC, HOOKS, "spikeHeight",
                "(Lnet/minecraft/world/gen/feature/WorldGenSpikes$EndSpike;I)I", false));
        code.add(new InsnNode(Opcodes.IRETURN));
        code.add(skip);
        getHeight.instructions.insert(code);
    }

    // ------------------------------------------------------------------
    // StructureEndCityPieces$CityTemplate
    // ------------------------------------------------------------------

    private static void patchEndCityTemplates(ClassNode cn) {
        MethodNode marker = NameResolver.findMethod(cn,
                "(Ljava/lang/String;Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/world/World;Ljava/util/Random;"
                        + "Lnet/minecraft/world/gen/structure/StructureBoundingBox;)V",
                "handleDataMarker", "func_186175_a");
        if (marker == null) {
            LOGGER.warn("[BetterEnd] handleDataMarker 未找到");
            return;
        }
        InsnList code = new InsnList();
        code.add(new VarInsnNode(Opcodes.ALOAD, 3));
        code.add(new VarInsnNode(Opcodes.ALOAD, 2));
        code.add(new VarInsnNode(Opcodes.ALOAD, 1));
        code.add(new MethodInsnNode(Opcodes.INVOKESTATIC, HOOKS, "skipDataMarker",
                "(Lnet/minecraft/world/World;Lnet/minecraft/util/math/BlockPos;Ljava/lang/String;)Z", false));
        LabelNode skip = new LabelNode();
        code.add(new JumpInsnNode(Opcodes.IFEQ, skip));
        code.add(new InsnNode(Opcodes.RETURN));
        code.add(skip);
        marker.instructions.insert(code);
    }

    // ------------------------------------------------------------------
    // EntityEnderman
    // ------------------------------------------------------------------

    private static void patchEnderman(ClassNode cn) {
        MethodNode attack = NameResolver.findMethod(cn, "(Lnet/minecraft/entity/player/EntityPlayer;)Z",
                "shouldAttackPlayer", "func_70821_d");
        if (attack == null) {
            LOGGER.warn("[BetterEnd] EntityEnderman#shouldAttackPlayer 未找到");
            return;
        }
        InsnList code = new InsnList();
        code.add(new VarInsnNode(Opcodes.ALOAD, 1));
        code.add(new MethodInsnNode(Opcodes.INVOKESTATIC, HOOKS, "endermanShouldAttack",
                "(Lnet/minecraft/entity/player/EntityPlayer;)Z", false));
        LabelNode skip = new LabelNode();
        code.add(new JumpInsnNode(Opcodes.IFEQ, skip));
        code.add(new InsnNode(Opcodes.ICONST_0));
        code.add(new InsnNode(Opcodes.IRETURN));
        code.add(skip);
        attack.instructions.insert(code);
    }

    // ------------------------------------------------------------------
    // PlayerChunkMapEntry
    // ------------------------------------------------------------------

    private static void patchPlayerChunkMapEntry(ClassNode cn) {
        FieldNode chunk = NameResolver.findField(cn, "Lnet/minecraft/world/chunk/Chunk;", "chunk", "field_187286_f");
        if (chunk == null) {
            chunk = NameResolver.findSingleField(cn, "Lnet/minecraft/world/chunk/Chunk;");
        }
        if (chunk == null) {
            LOGGER.warn("[BetterEnd] PlayerChunkMapEntry#chunk 未解析到");
            return;
        }
        injectChunkDecoration(cn, chunk, "(Lnet/minecraft/entity/player/EntityPlayerMP;)V", "sendToPlayer", "func_187278_c");
        injectChunkDecoration(cn, chunk, "()Z", "sendToPlayers", "func_187272_b");
        injectChunkDecoration(cn, chunk, "()V", "update", "func_187280_d");
    }

    private static void injectChunkDecoration(ClassNode cn, FieldNode chunk, String desc, String... names) {
        MethodNode mn = NameResolver.findMethod(cn, desc, names);
        if (mn == null) {
            LOGGER.warn("[BetterEnd] PlayerChunkMapEntry 方法 {} 未找到", String.join("/", names));
            return;
        }
        InsnList code = new InsnList();
        code.add(new VarInsnNode(Opcodes.ALOAD, 0));
        code.add(new FieldInsnNode(Opcodes.GETFIELD, cn.name, chunk.name, chunk.desc));
        code.add(new MethodInsnNode(Opcodes.INVOKESTATIC, HOOKS, "chunkDecoration",
                "(Lnet/minecraft/world/chunk/Chunk;)V", false));
        mn.instructions.insert(code);
    }

    // ------------------------------------------------------------------
    // TileEntityChest#isChestAt（原 @At("RETURN") + setReturnValue）
    // ------------------------------------------------------------------

    private static void patchTileEntityChest(ClassNode cn) {
        MethodNode mn = NameResolver.findMethod(cn, "(Lnet/minecraft/util/math/BlockPos;)Z", "isChestAt", "func_174912_b");
        if (mn == null) {
            LOGGER.warn("[BetterEnd] TileEntityChest#isChestAt 未找到");
            return;
        }
        for (AbstractInsnNode insn = mn.instructions.getFirst(); insn != null; ) {
            AbstractInsnNode next = insn.getNext();
            if (insn.getOpcode() == Opcodes.IRETURN) {
                InsnList code = new InsnList();
                code.add(new VarInsnNode(Opcodes.ALOAD, 0));
                code.add(new VarInsnNode(Opcodes.ALOAD, 1));
                code.add(new MethodInsnNode(Opcodes.INVOKESTATIC, HOOKS, "isChestAt",
                        "(Lnet/minecraft/tileentity/TileEntityChest;Lnet/minecraft/util/math/BlockPos;)Z", false));
                code.add(new InsnNode(Opcodes.IRETURN));
                mn.instructions.insertBefore(insn, code);
                mn.instructions.remove(insn);
            }
            insn = next;
        }
    }

    // ------------------------------------------------------------------
    // ContainerWorkbench#canInteractWith
    // ------------------------------------------------------------------

    private static void patchContainerWorkbench(ClassNode cn) {
        MethodNode mn = NameResolver.findMethod(cn, "(Lnet/minecraft/entity/player/EntityPlayer;)Z",
                "canInteractWith", "func_75145_c");
        FieldNode world = NameResolver.findField(cn, "Lnet/minecraft/world/World;", "world", "field_75161_g");
        FieldNode pos = NameResolver.findField(cn, "Lnet/minecraft/util/math/BlockPos;", "pos", "field_75162_c");
        if (world == null) {
            world = NameResolver.findSingleField(cn, "Lnet/minecraft/world/World;");
        }
        if (pos == null) {
            pos = NameResolver.findSingleField(cn, "Lnet/minecraft/util/math/BlockPos;");
        }
        if (mn == null || world == null || pos == null) {
            LOGGER.warn("[BetterEnd] ContainerWorkbench 成员解析失败，跳过");
            return;
        }
        LabelNode skip = new LabelNode();
        InsnList code = new InsnList();
        code.add(new VarInsnNode(Opcodes.ALOAD, 0));
        code.add(new FieldInsnNode(Opcodes.GETFIELD, cn.name, world.name, world.desc));
        code.add(new VarInsnNode(Opcodes.ALOAD, 0));
        code.add(new FieldInsnNode(Opcodes.GETFIELD, cn.name, pos.name, pos.desc));
        code.add(new VarInsnNode(Opcodes.ALOAD, 1));
        code.add(new MethodInsnNode(Opcodes.INVOKESTATIC, HOOKS, "canInteractWorkbench",
                "(Lnet/minecraft/world/World;Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/entity/player/EntityPlayer;)Ljava/lang/Boolean;", false));
        code.add(new InsnNode(Opcodes.DUP));
        code.add(new JumpInsnNode(Opcodes.IFNULL, skip));
        code.add(new MethodInsnNode(Opcodes.INVOKEVIRTUAL, "java/lang/Boolean", "booleanValue", "()Z", false));
        code.add(new InsnNode(Opcodes.IRETURN));
        code.add(skip);
        code.add(new InsnNode(Opcodes.POP));
        mn.instructions.insert(code);
    }

    // ------------------------------------------------------------------
    // RenderGlobal（客户端）
    // ------------------------------------------------------------------

    private static void patchRenderGlobal(ClassNode cn) {
        MethodNode init = NameResolver.findMethod(cn, "(Lnet/minecraft/client/Minecraft;)V", "<init>");
        if (init != null) {
            for (AbstractInsnNode insn = init.instructions.getFirst(); insn != null; insn = insn.getNext()) {
                if (insn.getOpcode() == Opcodes.RETURN) {
                    InsnList code = new InsnList();
                    code.add(new MethodInsnNode(Opcodes.INVOKESTATIC, CLIENT_HOOKS, "initWorldRenderer", "()V", false));
                    init.instructions.insertBefore(insn, code);
                }
            }
        }

        MethodNode sky = NameResolver.findMethod(cn, "()V", "renderSkyEnd", "func_180448_r");
        FieldNode cloudTick = NameResolver.findField(cn, "I", "cloudTickCounter", "field_72773_u");
        if (sky == null || cloudTick == null) {
            LOGGER.warn("[BetterEnd] RenderGlobal#renderSkyEnd/cloudTickCounter 未解析到");
            return;
        }
        LabelNode skip = new LabelNode();
        InsnList code = new InsnList();
        code.add(new VarInsnNode(Opcodes.ALOAD, 0));
        code.add(new FieldInsnNode(Opcodes.GETFIELD, cn.name, cloudTick.name, "I"));
        code.add(new MethodInsnNode(Opcodes.INVOKESTATIC, CLIENT_HOOKS, "renderSkyEnd", "(I)Z", false));
        code.add(new JumpInsnNode(Opcodes.IFEQ, skip));
        code.add(new InsnNode(Opcodes.RETURN));
        code.add(skip);
        sky.instructions.insert(code);
    }
}
