package dev.buyun.chunkbridge.mixin;

import com.ishland.c2me.rewrites.chunksystem.common.ChunkLoadingContext;
import com.ishland.c2me.rewrites.chunksystem.common.Config;
import dev.buyun.chunkbridge.Bridge;
import dev.buyun.chunkbridge.NewGeneration;
import io.reactivex.rxjava3.core.Completable;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ProtoChunk;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(targets = "com.ishland.c2me.rewrites.chunksystem.common.statuses.ReadFromDisk", remap = false)
abstract class UnloadHook {
    // C2ME also uses this factory for recovery. Do not optimize when that option is on.
    @Inject(method = "createEmptyProtoChunk", at = @At("RETURN"), require = 1)
    private void bridge$new(ChunkLoadingContext context, CallbackInfoReturnable<ProtoChunk> ci) {
        if (!Config.recoverFromErrors && ci.getReturnValue() instanceof NewGeneration fresh)
            fresh.bridge$created();
    }

    // Run after C2ME's POI flush. Do not duplicate its save call or reroute to vanilla.
    @Inject(method = "asyncSave", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/chunk/ChunkAccess;tryMarkSaved()Z"),
            cancellable = true, require = 1, allow = 1)
    private void bridge$unload(ChunkLoadingContext context, ChunkAccess chunk,
                               CallbackInfoReturnable<Completable> ci) {
        if (chunk.getClass() != ProtoChunk.class || !(chunk instanceof NewGeneration fresh)
                || !fresh.bridge$consume() || !chunk.isUnsaved()) return;
        var level = ((MapAccess)(Object)context.tacs()).bridge$level();
        if (Bridge.skip(level, (ProtoChunk)chunk)) {
            chunk.tryMarkSaved();
            ci.setReturnValue(Completable.complete());
        }
    }
}
