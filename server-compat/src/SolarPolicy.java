package dev.buyun.chunkbridge;

import dev.buyun.chunkbridge.api.UnloadPolicy;
import me.moltea.unbound.space.aboard.Aboard;
import me.moltea.unbound.space.freighter.FreighterDecks;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.chunk.ProtoChunk;
import net.minecraft.world.level.chunk.status.ChunkStatus;

/** Only newly generated, incomplete solar terrain. Full chunks and disk loads never reach this policy. */
final class SolarPolicy implements UnloadPolicy {
    @Override public Decision decide(ServerLevel level, ProtoChunk chunk) {
        var status = chunk.getPersistedStatus();
        if (status != ChunkStatus.STRUCTURE_STARTS && status != ChunkStatus.BIOMES
                && status != ChunkStatus.TERRAIN && status != ChunkStatus.INITIALIZE_LIGHT)
            return Decision.DEFAULT;
        if (chunk.getInhabitedTime() != 0 || chunk.hasAttachments()
                || chunk.getBelowZeroRetrogen() != null || chunk.getBlendingData() != null
                || !chunk.getUpgradeData().isEmpty() || !chunk.getAllStarts().isEmpty()
                || !chunk.getAllReferences().isEmpty() || !chunk.getEntities().isEmpty()
                || !chunk.getBlockEntities().isEmpty() || !chunk.getBlockEntityNbts().isEmpty()
                || chunk.getBlockTicks().count() != 0 || chunk.getFluidTicks().count() != 0)
            return Decision.DEFAULT;
        for (var list : chunk.getPostProcessing())
            if (list != null && !list.isEmpty()) return Decision.DEFAULT;
        for (var section : chunk.getSections())
            if (!section.hasOnlyAir() || section.maybeHas(state -> !state.isAir())) return Decision.DEFAULT;
        if (FreighterDecks.keeps(level, chunk.getPos()) || Aboard.keeps(level, chunk.getPos()))
            return Decision.DEFAULT;
        return Decision.SKIP;
    }
}
