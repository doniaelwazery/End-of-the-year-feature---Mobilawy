# Lottie animations

Lottie versions of the Wrap-up's graphic animations. They have the same timing and curves as the prototype.
The iOS and Android apps do not use them yet: their animations are still coded natively.

**No background colour inside.** Every file is transparent. The app sets the screen colour behind it.

**No user data inside.** There are no text layers, images or fonts in these files. The app draws every name, number and label as live text on top. The only lettering is the printed label on the oil jar, drawn as shapes.

| File | Screen | Length | Play | Colour the app puts behind it |
|---|---|---|---|---|
| `car_night_drive.json` | Your car | 7.5 s | once | gradient, top to bottom: `#000B33`, `#0A2A78` at 45%, `#0C479D` |
| `oil_pour.json` | Oil changes | 7.7 s | once | `#F2AC33` |
| `odometer_gauge.json` | Odometer | 7.5 s | once | red gradient, 143°: `#F24A3F`, `#D72027` at 55%, `#B5161C` |
| `points_to_money_back.json` | Earned points: falling points and blank note | 7.5 s | once | above y 396: `#1A5FC4` to `#0A3878`; below: `#FE000C` to `#B0000A` |
| `points_to_money_slot.json` | Earned points: machine slot | 7.5 s | once | same screen |
| `points_to_wallet.json` | Earned points, option 1: cash drops into a wallet | 7.5 s | once | same screen |
| `points_to_jar.json` | Earned points, option 2: points saved in a jar | 7.5 s | once | above y 568: `#1A5FC4` to `#0A3878`; below: `#FE000C` to `#B0000A` |
| `ranking_suspense_background_loop.json` | "You ranked…" | 3.2 s | loop | `#001033` |
| `ranking_top_background_loop.json` | Top % | 3.67 s | loop | `#F2AC33` |
| `confetti.json` | Top % | 4 s | once | same screen |
| `new_year_fireworks_loop.json` | 2027 wish | 3.6 s | loop | blue gradient, top to bottom: `#1A5FC4` to `#0A3878` |

## How to use them

- Every file is a full screen: 375 × 812, 60 fps. Show it full screen, scaled the same way as the live text on top of it.
- Start each file when its story opens. Pause it when the story is paused.
- Delays are already inside the files. Start `confetti` with the Top % story, not later.
- With "reduce motion" on, show the last frame of the files that play once (skip `confetti`) and the first frame of the backgrounds. Skip the fireworks.

## Layer order

- **Earned points:** `points_to_money_back`, then the live text, then `points_to_money_slot` on top. The amount must come out from under the slot.
- **Earned points, options 1 and 2:** one file each (`points_to_wallet` or `points_to_jar`), then the live text on top. They show no money amount. The team has not picked one yet; the pick replaces the two `points_to_money` files.
- **Top %:** `ranking_top_background_loop`, then the badge and live text, then `confetti` on top.
- **Your car:** the Lottie file, then the live plate, "Primary car" tag and the two stat cards on top.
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

- The odometer needle and arc always stop at the same place. They are decoration and do not show the user's reading. The oil gauge and the pile of points in the jar work the same way.
- The oil jar is always Mobil 1 FS 5W-40, 4L, for every user. It is an illustration and does not show the oil the user bought.
- In `oil_pour`, the cap comes off first and the oil starts at 2.65 s. Start the live number at 3.15 s and count for 2 s, in step with the gauge. The native apps still have the older jug and timing.
- The suspense glow uses soft gradients in place of the prototype's blur, which Lottie players on phones do not support.
- `confetti` and `new_year_fireworks_loop` have the most moving pieces. Test them on a low-end Android phone.
- Checked in the web player (lottie-web 5.12.2). Not yet tested with lottie-ios or lottie-android.
