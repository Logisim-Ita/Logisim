# Logisim-ITA — FlatLaf / BadVision theme (circuit palette stage)

## Current implementation

- FlatLaf 3.6.1 remains the Swing Look and Feel for the BadVision option.
- Centralized BadVision palette based on the user's purple/lavender reference and Dracula charcoal.
- Dark canvas background and transparent, muted-purple grid dots.
- Idle wires use soft lavender; active logic-state colors remain supplied by Logisim's Value colors.
- Generic component outlines and selection handles use the BadVision palette.
- Shaped AND and OR gates receive solid purple fills with lavender outlines.
- NOT gate outline and rectangular body use the theme palette.
- Existing System, Nimbus, and Metal Look and Feels remain available.

## Palette

- Background: `#282A36`
- Panel: `#362D40`
- Alternate panel: `#453552`
- Deep violet: `#563E7F`
- BadVision purple: `#8A59B3`
- Lavender: `#D0C5D2`
- Gate fill: `#563E7F`
- Idle wire: `#C0B1CA`
- Grid dots: `#A088B2`

## Validation still required

Build with `mvn clean package`, then visually inspect the canvas, all gate shapes, TTL, arithmetic, memory, I/O, multiplexers, labels, selection handles, and dialogs. The current patch does not claim that every library component has been audited; some components have independent custom painters and need individual follow-up.
