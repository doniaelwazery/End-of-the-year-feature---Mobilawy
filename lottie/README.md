# Lottie animations

Lottie versions of the Wrap-up's graphic animations. They have the same timing and curves as the prototype.
The iOS and Android apps do not use them yet: their animations are still coded natively.

**No user data inside.** There is no text, number, image or font in these files. The app draws every name, number and label as live text on top.

| File | Screen | Length | Play | Background |
|---|---|---|---|---|
| `oil_pour.json` | Oil changes | 6.8 s | once | transparent, on `#F2AC33` |
| `odometer_gauge.json` | Odometer | 7.5 s | once | transparent, on the red gradient |
| `points_to_money_back.json` | Earned points: falling points and blank note | 7.5 s | once | transparent, on the blue and red halves |
| `points_to_money_slot.json` | Earned points: machine slot | 7.5 s | once | transparent |
| `ranking_suspense_background_loop.json` | "You ranked…" | 3.2 s | loop | included |
| `ranking_top_background_loop.json` | Top % | 3.67 s | loop | included |
| `confetti.json` | Top % | 4 s | once | transparent |
| `new_year_fireworks_loop.json` | 2027 wish | 3.6 s | loop | transparent, on the blue gradient |

## How to use them

- Every file is a full screen: 375 × 812, 60 fps. Show it full screen, scaled the same way as the live text on top of it.
- Start each file when its story opens. Pause it when the story is paused.
- Delays are already inside the files. Start `confetti` with the Top % story, not later.
- With "reduce motion" on, show the last frame of the files that play once (skip `confetti`) and the first frame of the backgrounds. Skip the fireworks.

## Layer order

- **Earned points:** `points_to_money_back`, then the live text, then `points_to_money_slot` on top. The amount must come out from under the slot.
- **Top %:** `ranking_top_background_loop`, then the badge and live text, then `confetti` on top.
- **All others:** the Lottie file, then the live text on top.

## The amount on the note

The note moves, so the live amount has to move with it. The note is 295 × 156 at x 40, y 432, and turns around its centre. Hide anything above y 398.

| Time | Vertical offset | Rotation | Curve to the next step |
|---|---|---|---|
| 2.75 s | -204 | 0° | `.3, 0, .3, 1` |
| 3.17 s | -142 | 0° | still |
| 3.26 s | -142 | 0° | `.3, 0, .3, 1` |
| 3.59 s | -78 | 0° | still |
| 3.68 s | -78 | 0° | `.34, 1.4, .64, 1` |
| 4.25 s | 0 | -3° | end |

## Good to know

- The odometer needle and arc always stop at the same place. They are decoration and do not show the user's reading. The oil gauge works the same way.
- The jug shows only the brand word. The product name and grade are left out because they can differ per user.
- The suspense glow uses soft gradients in place of the prototype's blur, which Lottie players on phones do not support.
- `confetti` and `new_year_fireworks_loop` have the most moving pieces. Test them on a low-end Android phone.
- Checked in the web player (lottie-web 5.12.2). Not yet tested with lottie-ios or lottie-android.
