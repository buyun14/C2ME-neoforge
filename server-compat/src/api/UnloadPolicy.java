package dev.buyun.chunkbridge.api;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.chunk.ProtoChunk;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/** One policy per dimension. Called on the server thread, after POI flush and before tryMarkSaved.
 * Implementations must be read-only and must not load chunks or perform IO.
 * DEFAULT always leaves serialization to C2ME. Never use SKIP for meaningful world state.
 */
@FunctionalInterface
public interface UnloadPolicy {
    enum Decision { DEFAULT, SKIP }
    Decision decide(ServerLevel level, ProtoChunk chunk);

    static void register(String dimension, UnloadPolicy policy) {
        if (Registry.POLICIES.putIfAbsent(dimension, policy) != null)
            throw new IllegalStateException("Duplicate chunk save policy for " + dimension);
    }

    static UnloadPolicy forLevel(ServerLevel level) {
        return Registry.POLICIES.get(level.dimension().identifier().toString());
    }
}

final class Registry {
    static final Map<String, UnloadPolicy> POLICIES = new ConcurrentHashMap<>();
    private Registry() {}
}
