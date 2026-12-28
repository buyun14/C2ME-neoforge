# SolarBridge 0.1.1

Experimental dedicated server add-on for [C2ME NeoForge #114](https://github.com/RelativityMC/C2ME-neoforge/issues/114). This branch keeps stock C2ME installed. The add-on builds independently of Gradle and the Fabric patch stack.

## Build and operate

Tested on Linux with JDK 25, Minecraft 26.3, NeoForge 26.3.0.119, C2ME 0.4.2-alpha.0.110+26.3, Unbound 0.18.4 and GeckoLib 5.5.7. Requires unzip. Use absolute paths to both installed jars.

```sh
bash server-compat/build.sh "$SERVER" "$C2ME_JAR" "$UNBOUND_JAR"
```

Back up the world and first test a disposable copy with your complete mod list. With the server stopped, add only `server-compat/build/solarbridge-26.3-0.1.1.jar` to mods alongside the original jars. Set one JVM option before the launcher arguments.

* `-Dsolarbridge.mode=audit` (default) counts candidates and saves as usual.
* `-Dsolarbridge.mode=skip` skips eligible saves. Existing files are never pruned.
* `-Dsolarbridge.mode=off` disables registration. Remove the jar while stopped to remove the mixins.

Check SolarBridge at startup and the eligible, skipped and faulted counters at clean shutdown. Counts are unload decisions, including repeated generation. They are not unique disk slots. A policy exception disables further decisions. Mixin targets are version-specific and a mismatch may prevent startup. Remove the add-on before upgrades. Removing it restores normal future writes. Skipped intermediates may regenerate at a CPU cost.

Version 0.1.1 also accepts Unbound through 0.19.0. The persistence results below are for 0.18.4. Keep audit mode on newer versions until separately verified.

## Boundary

C2ME's ReadFromDisk.asyncSave bypasses the vanilla ChunkMap.save hook. UnloadHook consults a dimension policy after the POI flush and before consuming the dirty flag. The generic hook handles provenance and cancellation. SolarPolicy owns the Unbound checks. This API is local to the add-on.

Only plain dirty ProtoChunk instances marked by the empty generation factory qualify, once, on the server thread with error recovery disabled. Normal disk loads, full chunks and wrappers retain C2ME behavior. This is not a corruption detector. Only four observed generation stages in unbound:solar_system qualify. Check section metadata and palettes, attachments, ticks, entities, structures, upgrade and post-processing data, inhabited time and both Unbound keep predicates. No region scan, chunk request or extra disk read is scheduled by the hook. Other mods can still store unrecognized state. Test custom generators and ship behavior before rollout.

## Reproduce on two disposable fresh worlds

Use seed 8123461 and view and simulation distances 3 with the versions above. Run once in audit and once in skip. Prefix each command below with `execute in unbound:solar_system run `. Wait for generation before editing and confirm all three changes.

```text
forceload add 0 0
forceload add 6144 6144 6207 6207
forceload add 22528 0 22655 127
forceload add 10240 10240
setblock 10240 0 10240 minecraft:diamond_block
setblock 10241 0 10240 minecraft:chest
setblock 6160 0 6160 minecraft:gold_block
forceload remove all
```

After pending writes settle, copy each solar region directory before further edits. Run `python3 server-compat/tests/compare.py AUDIT_REGION SKIP_REGION` on these trusted zlib snapshots only. The digest compares non-air block positions and states, not all NBT.

| Mode | MCA slots | Allocated bytes on tmpfs | Non-air chunks | Non-air blocks |
| --- | ---: | ---: | ---: | ---: |
| audit | 3265 | 13508608 | 20 | 9317 |
| skip | 20 | 139264 | 20 | 9317 |

The 3245 omitted records were empty structure_starts (2752), biomes (200), terrain (162) and initialize_light (131). This sample measures initial region growth only.

For persistence testing, force-load the chunks containing (22576,96), (6160,6160) and (10240,10240). Confirm chondrite at (22586,-101,103), gold and chest. Remove the gold and clear x=22576..22591, z=96..111 in four 96-block-high bands from y=-192 through 191. Unload all, reload and restart. Expect air at both mined positions and the chest still present. Never run these destructive test commands in a live world.
