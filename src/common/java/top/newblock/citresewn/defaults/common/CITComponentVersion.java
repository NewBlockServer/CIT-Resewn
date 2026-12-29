package top.newblock.citresewn.defaults.common;

/**
 * Exposes a monotonically increasing mutation version on {@code PatchedDataComponentMap}
 * so CIT caches can detect component changes in O(1) without hashing every component.
 */
public interface CITComponentVersion {
    int citresewn$getVersion();
}
