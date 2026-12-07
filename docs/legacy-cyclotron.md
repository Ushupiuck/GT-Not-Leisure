# Temporary COMET compatibility (GTNH 2.10 development)

GT5-Unofficial [#6166](https://github.com/GTNewHorizons/GT5-Unofficial/pull/6166) removed the controller crafting recipe; [#8649](https://github.com/GTNewHorizons/GT5-Unofficial/pull/8649) removed the machine and its recipe map. GTNL temporarily restores them using ID 828, the original internal name, original multiblock layout, and original map name. Existing particle items and casings remain supplied by GT5-Unofficial.

The machine config setting `enableLegacyCyclotron` defaults to true during the 2.10 development period. Switch it to false and restart after installing official GTNH 2.10. There is deliberately no automatic detection based on individual mod version numbers, which do not reliably identify a stable modpack release.

The controller remains registered in retirement mode, preserving old world blocks and item stacks. No new Cyclotron processing or controller crafting recipes are loaded in that mode. An IV centrifuge recipe is available in both modes to recover the IV hull, two coils, four Incoloy-020 plates, one Tantalloy-61 gear and eight Incoloy MA956 screws. The Large Hadron Collider is not changed. Keep the compatibility controller registered until saved-world migration is no longer required.

If an older GT5 build supplies its own Cyclotron and recipe map, GTNL uses that map and does not register a duplicate controller or restore upstream recipes over it.

The restored machine and recipe implementation is adapted from GT5-Unofficial (LGPL-3.0), with upstream attribution preserved in the source files. See the source at the removal PR linked above.
