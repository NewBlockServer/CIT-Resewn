package top.newblock.citresewn.platform;

/**
 * Loader independent representation of a mod entrypoint.
 *
 * @param modId the id of the mod that declared the entrypoint
 * @param entrypoint the entrypoint instance
 * @param <T> the entrypoint type
 */
public record ModEntrypoint<T>(String modId, T entrypoint) {
}
