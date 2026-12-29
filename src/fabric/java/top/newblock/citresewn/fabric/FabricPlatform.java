package top.newblock.citresewn.fabric;

import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.entrypoint.EntrypointContainer;
import top.newblock.citresewn.platform.CITPlatform;
import top.newblock.citresewn.platform.ModEntrypoint;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Fabric implementation of the loader abstraction.
 */
public final class FabricPlatform extends CITPlatform {
    @Override
    public Path getConfigDir() {
        return FabricLoader.getInstance().getConfigDir();
    }

    @Override
    public boolean isModLoaded(String modId) {
        return FabricLoader.getInstance().isModLoaded(modId);
    }

    @Override
    public boolean isDevelopmentEnvironment() {
        return FabricLoader.getInstance().isDevelopmentEnvironment();
    }

    @Override
    public String getModVersion() {
        return FabricLoader.getInstance().getModContainer("citresewn")
                .orElseThrow(() -> new IllegalStateException("CIT Resewn is not a loaded mod"))
                .getMetadata()
                .getVersion()
                .getFriendlyString();
    }

    @Override
    public Set<String> getLoadedModIds() {
        return FabricLoader.getInstance().getAllMods().stream()
                .map(mod -> mod.getMetadata().getId())
                .collect(Collectors.toUnmodifiableSet());
    }

    @Override
    public <T> List<ModEntrypoint<T>> getEntrypoints(String key, Class<T> type) {
        List<ModEntrypoint<T>> entrypoints = new ArrayList<>();
        for (EntrypointContainer<T> container : FabricLoader.getInstance().getEntrypointContainers(key, type))
            entrypoints.add(new ModEntrypoint<>(container.getProvider().getMetadata().getId(), container.getEntrypoint()));
        return entrypoints;
    }
}
