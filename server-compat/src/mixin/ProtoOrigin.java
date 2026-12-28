package dev.buyun.chunkbridge.mixin;

import dev.buyun.chunkbridge.NewGeneration;
import net.minecraft.world.level.chunk.ProtoChunk;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(ProtoChunk.class)
abstract class ProtoOrigin implements NewGeneration {
    @Unique private volatile boolean bridge$fresh;

    @Override public void bridge$created() { bridge$fresh = true; }

    @Override public boolean bridge$consume() {
        boolean fresh = bridge$fresh;
        bridge$fresh = false;
        return fresh;
    }
}
