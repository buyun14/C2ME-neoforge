package dev.buyun.chunkbridge;

/** Per-object provenance. Never infer that a chunk is new from its contents. */
public interface NewGeneration {
    void bridge$created();
    boolean bridge$consume();
}
