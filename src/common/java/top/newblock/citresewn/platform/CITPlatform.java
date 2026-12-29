package top.newblock.citresewn.platform;

import java.nio.file.Path;
import java.util.List;
import java.util.ServiceLoader;
import java.util.Set;

/**
 * Abstraction over the mod loader CIT Resewn is running on.
 *
 * <p>The implementation is discovered through {@link ServiceLoader}, which allows the shared code to run
 * on both Fabric and NeoForge without a compile time dependency on either loader. If no service file is
 * present (for example in some development setups) the known implementations are tried reflectively.</p>
 */
public abstract class CITPlatform {
    private static final String[] FALLBACK_IMPLEMENTATIONS = {
            "top.newblock.citresewn.fabric.FabricPlatform",
            "top.newblock.citresewn.neoforge.NeoForgePlatform"
    };

    private static volatile CITPlatform instance;

    /**
     * Explicitly sets the platform implementation. Usually the service loader discovers it instead.
     * @param platform the platform implementation
     */
    public static void set(CITPlatform platform) {
        instance = platform;
    }

    public static CITPlatform get() {
        CITPlatform platform = instance;
        if (platform == null) {
            synchronized (CITPlatform.class) {
                platform = instance;
                if (platform == null) {
                    platform = find();
                    if (platform == null)
                        throw new IllegalStateException("Could not find a CIT Resewn platform implementation for this mod loader");
                    instance = platform;
                }
            }
        }
        return platform;
    }

    private static CITPlatform find() {
        for (CITPlatform platform : ServiceLoader.load(CITPlatform.class, CITPlatform.class.getClassLoader()))
            return platform;

        for (String className : FALLBACK_IMPLEMENTATIONS) {
            try {
                return (CITPlatform) Class.forName(className, true, CITPlatform.class.getClassLoader())
                        .getDeclaredConstructor()
                        .newInstance();
            } catch (ClassNotFoundException ignored) {
                // Try the next loader.
            } catch (ReflectiveOperationException e) {
                throw new IllegalStateException("Could not instantiate CIT Resewn platform " + className, e);
            }
        }

        return null;
    }

    /**
     * @return the loader's config directory
     */
    public abstract Path getConfigDir();

    /**
     * @param modId the mod id to look for
     * @return whether a mod with the given id is loaded
     */
    public abstract boolean isModLoaded(String modId);

    /**
     * @param modIds candidate mod ids
     * @return whether any of the given mods is loaded
     */
    public final boolean isAnyModLoaded(String... modIds) {
        for (String modId : modIds)
            if (isModLoaded(modId))
                return true;
        return false;
    }

    /**
     * @return whether the game is running in a development environment
     */
    public abstract boolean isDevelopmentEnvironment();

    /**
     * @return CIT Resewn's version as declared by the loader
     */
    public abstract String getModVersion();

    /**
     * @return the ids of all loaded mods
     */
    public abstract Set<String> getLoadedModIds();

    /**
     * Looks up the loader's entrypoints for the given key.
     *
     * @param key the entrypoint key
     * @param type the entrypoint type
     * @param <T> the entrypoint type
     * @return the loaded entrypoints, never null
     */
    public abstract <T> List<ModEntrypoint<T>> getEntrypoints(String key, Class<T> type);
}
