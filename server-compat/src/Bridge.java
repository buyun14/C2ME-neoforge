package dev.buyun.chunkbridge;

import dev.buyun.chunkbridge.api.UnloadPolicy;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.chunk.ProtoChunk;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.LongAdder;

@Mod("solarbridge")
public final class Bridge {
    private static final Logger LOG = LoggerFactory.getLogger("SolarBridge");
    private static final LongAdder eligible = new LongAdder();
    private static final LongAdder skipped = new LongAdder();
    private static final AtomicBoolean faulted = new AtomicBoolean();
    private static final String MODE = System.getProperty("solarbridge.mode", "audit");

    public Bridge() {
        boolean active = "skip".equals(MODE) || "audit".equals(MODE);
        if (active) UnloadPolicy.register("unbound:solar_system", new SolarPolicy());
        LOG.info("SolarBridge 0.1.0 mode={}", active ? MODE : "off");
        NeoForge.EVENT_BUS.addListener(this::stopped);
    }

    public static boolean skip(ServerLevel level, ProtoChunk chunk) {
        if (faulted.get() || !level.getServer().isSameThread()) return false;
        try {
            var policy = UnloadPolicy.forLevel(level);
            if (policy == null || policy.decide(level, chunk) != UnloadPolicy.Decision.SKIP) return false;
            eligible.increment();
            if (!"skip".equals(MODE)) return false;
            skipped.increment();
            return true;
        } catch (RuntimeException | LinkageError error) {
            if (faulted.compareAndSet(false, true))
                LOG.warn("Disabling policy after error. Using C2ME saves.", error);
            return false;
        }
    }

    private void stopped(ServerStoppedEvent event) {
        LOG.info("SolarBridge mode={} eligible={} skipped={} faulted={}", MODE,
                eligible.sumThenReset(), skipped.sumThenReset(), faulted.get());
    }
}
