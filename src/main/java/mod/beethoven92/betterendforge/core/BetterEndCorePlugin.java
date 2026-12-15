package mod.beethoven92.betterendforge.core;

import java.util.Map;

import net.minecraftforge.common.ForgeVersion;
import net.minecraftforge.fml.relauncher.IFMLLoadingPlugin;

/**
 * 纯 ASM coremod 入口，替代原先基于 Mixin / MixinBooter 的加载方式。
 * 通过 jar 清单的 FMLCorePlugin 声明，在开发环境由 -Dfml.coreMods.load 加载。
 */
@IFMLLoadingPlugin.Name("BetterEndCore")
@IFMLLoadingPlugin.MCVersion(ForgeVersion.mcVersion)
// 必须晚于 FML 的 DeobfuscatingTransformer(1000)，否则拿到的是未反混淆的 notch 名
@IFMLLoadingPlugin.SortingIndex(1001)
public class BetterEndCorePlugin implements IFMLLoadingPlugin {

    @Override
    public String[] getASMTransformerClass() {
        return new String[] { "mod.beethoven92.betterendforge.core.asm.BetterEndTransformer" };
    }

    @Override
    public String getModContainerClass() {
        return null;
    }

    @Override
    public String getSetupClass() {
        return null;
    }

    @Override
    public void injectData(Map<String, Object> data) {
    }

    @Override
    public String getAccessTransformerClass() {
        return null;
    }
}
