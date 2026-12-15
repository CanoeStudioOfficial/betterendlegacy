package mod.beethoven92.betterendforge.core.asm;

import java.util.List;

import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.FieldNode;
import org.objectweb.asm.tree.MethodNode;

/**
 * Resolves members of a class by descriptor, trying the MCP name (development environment) first and the
 * pre-generated SRG names (production environment, taken from mcp_stable-39-1.12 methods.csv / fields.csv)
 * afterwards. This keeps the bytecode patches working in both environments without a runtime remapper.
 */
public final class NameResolver {

    private NameResolver() {}

    public static MethodNode findMethod(ClassNode cn, String desc, String... names) {
        for (MethodNode mn : cn.methods) {
            if (!mn.desc.equals(desc)) {
                continue;
            }
            for (String name : names) {
                if (mn.name.equals(name)) {
                    return mn;
                }
            }
        }
        return null;
    }

    public static MethodNode findMethodAnyDesc(ClassNode cn, String... names) {
        for (MethodNode mn : cn.methods) {
            for (String name : names) {
                if (mn.name.equals(name)) {
                    return mn;
                }
            }
        }
        return null;
    }

    public static FieldNode findField(ClassNode cn, String desc, String... names) {
        for (FieldNode fn : cn.fields) {
            if (!fn.desc.equals(desc)) {
                continue;
            }
            for (String name : names) {
                if (fn.name.equals(name)) {
                    return fn;
                }
            }
        }
        return null;
    }

    /**
     * Finds the only field of the given descriptor, ignoring the name. Used for members whose SRG name is
     * ambiguous in the MCP csv (the descriptor is unique inside the class).
     */
    public static FieldNode findSingleField(ClassNode cn, String desc) {
        FieldNode found = null;
        for (FieldNode fn : cn.fields) {
            if (fn.desc.equals(desc)) {
                if (found != null) {
                    return null;
                }
                found = fn;
            }
        }
        return found;
    }

    public static boolean containsName(List<String> names, String value) {
        for (String name : names) {
            if (name.equals(value)) {
                return true;
            }
        }
        return false;
    }
}
