# Map Book — functional specification

## 1. Purpose

The Map Book is a portable, tiered collection for filled maps. Its appearance remains consistent across tiers: the same book silhouette, cover, and map motif, with only a thin material-colored border changing.

## 2. Tiers and capacity

| Tier | Upgrade material | Capacity | Advancement |
|---|---|---:|---|
| Leather (base) | Leather | 9 | Cartographer |
| Copper | Copper Ingot | 18 | Growing Collection |
| Iron | Iron Ingot | 27 | Master Cartographer |
| Gold | Gold Ingot | 36 | Aren't it a bit addicted to exploring? |
| Diamond | Diamond | 45 | I didn't think anyone will get this advancement |
| Netherite | Netherite Ingot | Unlimited | Wat da hail u say? (hidden) |

The three humorous advancement names above are intentional and must be preserved exactly. The Netherite advancement is hidden.

“Unlimited” means the tier has no configured gameplay slot cap. The implementation must still respect practical storage, serialization, and memory limits; it must not claim literally infinite computer storage.

## 3. Upgrade station and interaction

All tier upgrades happen in the vanilla Cartography Table.

1. Place a Map Book in the input slot.
2. Place exactly the next tier's material in the upgrade slot.
3. Preview the current tier, target tier, and capacity change.
4. Confirm the upgrade.
5. Consume the required material and return the upgraded book.

Only the immediate next tier is accepted. Skipping tiers is not allowed. Invalid materials, wrong order, and full/invalid book data must produce a clear explanation and must not consume items.

## 4. Data preservation — hard requirement

An upgrade must preserve, byte-for-byte where practical and semantically in all cases:

- Every stored map and its map identity.
- Per-map custom name.
- Map zoom/scale metadata.
- Every waypoint, including name, color, dimension, and coordinates.
- Book ordering and any future metadata fields.

The upgrade must be atomic: either the full upgrade succeeds or the original book and input material remain unchanged. Never partially write the upgraded data.

## 5. Book UI

The book screen should provide:

- A paged grid of map entries.
- A readable map thumbnail and custom name per entry.
- Clear empty-slot indicators.
- A selected-map detail view with dimension and map scale.
- Quick navigation between stored maps.
- A warning before adding a duplicate map.
- A visible current tier and used/capacity count.

The UI must remain usable at common GUI scales and on smaller screens. Avoid oversized controls and unnecessary decorative buttons.

## 6. Texture requirements

Create six separate PNG item textures:

- `map_book_leather.png`
- `map_book_copper.png`
- `map_book_iron.png`
- `map_book_gold.png`
- `map_book_diamond.png`
- `map_book_netherite.png`

Each final texture must be at least **32×32 pixels**. Preferred initial target: exactly 32×32, nearest-neighbor pixel art.

Visual constraints:

- Identical book silhouette and cover artwork for all six tiers.
- Only a thin outer border changes material color and texture.
- Leather: warm brown, restrained stitching.
- Copper: orange-brown copper with subtle patina.
- Iron: cool gray metallic border.
- Gold: warm gold border.
- Diamond: restrained cyan/turquoise crystalline accents.
- Netherite: dark charcoal with muted purple-metal accents.
- No glow, gradients, or modern effects that clash with vanilla pixel art.

Textures must be checked at native resolution, not only enlarged previews.

## 7. Advancement criteria

- **Cartographer:** obtain/use the base Map Book.
- **Growing Collection:** upgrade to Copper.
- **Master Cartographer:** upgrade to Iron.
- **Aren't it a bit addicted to exploring?:** upgrade to Gold.
- **I didn't think anyone will get this advancement:** upgrade to Diamond.
- **Wat da hail u say?:** upgrade to Netherite; hidden until unlocked.

The exact trigger criteria for the first three can be tuned during implementation, but each tier advancement must be awarded only once and only after a successful upgrade.

## 8. Acceptance tests

- Every tier accepts only its immediate next material.
- Failed upgrades consume neither the book nor material.
- Successful upgrades preserve all book data.
- Capacity changes exactly as specified.
- Netherite has no configured slot cap, while serialization remains safe.
- All six textures are distinct, at least 32×32, and share the same silhouette.
- The Netherite advancement is hidden before unlock.
