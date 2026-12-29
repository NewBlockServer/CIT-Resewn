package top.newblock.citresewn.neoforge;

import net.neoforged.fml.ModList;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforgespi.language.IModInfo;
import top.newblock.citresewn.platform.CITPlatform;
import top.newblock.citresewn.platform.ModEntrypoint;

import java.nio.file.Path;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * NeoForge implementation of the loader abstraction.
 */
public final class NeoForgePlatform extends CITPlatform {
    @Override
    public Path getConfigDir() {
        return FMLPaths.CONFIGDIR.get();
    }

    @Override
    public boolean isModLoaded(String modId) {
        ModList modList = ModList.get();
        if (modList == null)
            return false;

        if (modList.isLoaded(modId))
            return true;

        // Fabric mod ids commonly use dashes where NeoForge uses underscores (and vice versa).
        return modId.indexOf('-') >= 0
                ? modList.isLoaded(modId.replace('-', '_'))
                : modId.indexOf('_') >= 0 && modList.isLoaded(modId.replace('_', '-'));
    }

    @Override
    public boolean isDevelopmentEnvironment() {
        return !FMLEnvironment.isProduction();
    }

    @Override
    public String getModVersion() {
        ModList modList = ModList.get();
        if (modList == null)
            return "unknown";

        return modList.getModContainerById("citresewn")
                .map(container -> container.getModInfo().getVersion().toString())
                .orElse("unknown");
    }

    @Override
    public Set<String> getLoadedModIds() {
        ModList modList = ModList.get();
        if (modList == null)
            return Set.of();

        return modList.getMods().stream()
                .map(IModInfo::getModId)
                .collect(Collectors.toUnmodifiableSet());
    }

    @Override
    public <T> List<ModEntrypoint<T>> getEntrypoints(String key, Class<T> type) {
        // NeoForge has no equivalent of Fabric's arbitrary entrypoint keys. Addons should use the
        // public API classes directly instead.
        return List.of();
    }
}
