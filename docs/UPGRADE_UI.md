# Cartography Table — Map Book upgrade UI

## Layout

Use the familiar three-part Cartography Table layout:

- Left: Map Book input slot.
- Center: next-tier material slot and a clear arrow/upgrade preview.
- Right: upgraded Map Book output preview.

Keep the screen compact and visually consistent with vanilla containers. Do not introduce a separate workstation block.

## Preview state

When a valid book and next-tier material are present, show:

- Current tier → target tier.
- Current capacity → target capacity (show “Unlimited” for Netherite).
- Number of maps already stored.
- A small material-colored border preview of the target book.

The preview is informational until the player takes/confirms the output. The book must not mutate merely because the preview is visible.

## Invalid states

Show a short reason when:

- The material does not match the next tier.
- The player attempts to skip a tier.
- The input is not a Map Book.
- Stored data cannot be decoded safely.

Invalid states must not consume input items or modify stored data.

## Success feedback

On success, play a short vanilla-style crafting/upgrade sound and briefly highlight the new border color. Avoid screen shake, full-screen flashes, or long blocking animations.

## Accessibility and usability

- Important state must not rely on color alone; include tier names and capacity text.
- Keep slot hitboxes aligned with vanilla inventory conventions.
- Support keyboard navigation and normal inventory interactions.
- Do not require a mouse-only confirmation action.
