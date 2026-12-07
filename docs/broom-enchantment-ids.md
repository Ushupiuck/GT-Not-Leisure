# Broom enchantment IDs (GTNH fork)

GTNH enables the expanded enchantment registry in EndlessIDs (0–32767).
New GTNL configurations use IDs 2300–2303 rather than the crowded vanilla range.

For a configuration that still uses 230–233 and has never successfully registered
the broom enchantments or saved items with them, edit `config/GTNotLeisure/item.cfg`:

```properties
I:landSkillsEnchantmentId=2300
I:airSkillsEnchantmentId=2301
I:hoveringEnchantmentId=2302
I:seabreezeEnchantmentId=2303
```

Existing explicit IDs are preserved. Do not change enchantment IDs that have
already been used in a save without planning a migration of enchanted-item NBT.
The client and server configuration must agree. If a collision persists, the
startup error now identifies each occupied ID and its enchantment class and
suggests four currently free IDs. Other mods may register later; these are
diagnostic suggestions, not a guarantee of final availability.

Installations without an expanded registry must explicitly configure four
unused IDs within the vanilla range instead.
