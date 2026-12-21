# Data contract (version 2)

One JSON object per user per year. Both apps decode the same JSON. Unknown fields are ignored, so the backend can add fields without breaking older app versions.

Full examples: [`shared/samples/wrapped_full.json`](../shared/samples/wrapped_full.json) (heavy user) and [`wrapped_minimal.json`](../shared/samples/wrapped_minimal.json) (light user who joined this year).

## Rules

- **Optional means optional.** If you leave out a section (or send `null`), its story is skipped. A `0` also hides the story and its box on the summary.
- Send numbers as plain integers (no formatting, no currency signs). The apps format them for the user's locale.
- Names (`firstName`, car, fuel grade, service names) are shown as sent. Send them already translated for the user's language.
- Money is in whole units of `currency` (e.g. `250` = EGP 250). It only shows in the Loyalty story, never on the shared image.

## Fields

| Field | Type | Required | Notes |
|---|---|---|---|
| `schemaVersion` | int | no | Currently `2`. |
| `year` | int | **yes** | e.g. `2026`. |
| `currency` | string | **yes** | Shown before amounts, e.g. `"EGP"`. |
| `user.firstName` | string | **yes** | Used in greetings and on the shared image. |
| `user.memberSince` | `{year, month}` | no | Month 1–12. Same year as `year` shows "You joined this year". |
| `car.make`, `car.model` | string | yes, if `car` is sent | On the licence plate, and "KM on your Changan Benni". |
| `car.year` | int | no | Model year. |
| `car.isPrimary` | bool | no | Shows the "Primary car" badge. |
| `car.garageCount` | int | no | Cars in the garage. |
| `car.driverCount` | int | no | People who share this car. |
| `car.driverInitials` | string[] | no | One letter each. Up to 3 are drawn. |
| `fuel.fills` | int | yes, if `fuel` is sent | Number of fill-ups with `grade` in the year. |
| `fuel.grade` | string | no | e.g. `"Super 95"`. Without it the copy says "fuel fill-ups". |
| `fuel.peakMonth` | int 1–12 | no | Month with the most fill-ups (chip). |
| `fuel.quizOptions` | int[3] | no | Quiz answers: 3 different numbers, one of them `fills`. If missing or invalid, the apps generate them. |
| `oil.changes` | int | yes, if `oil` is sent | Oil changes in the year. |
| `oil.pointsEarned` | int | no | Points earned from them. |
| `oil.quizOptions` | int[3] | no | Same rules, one of them `changes`. |
| `odometer.km` | int | yes, if `odometer` is sent | The **latest reading** the user logged, not the distance driven this year. |
| `roadside.requests` | int | yes, if `roadside` is sent | |
| `roadside.completed` | int | no | Chip: "2 of 2 completed". |
| `roadside.top` | `{name, count}[]` | no | Most requested first. The first is on the card, the second on a chip. |
| `loyalty.pointsEarned` | int | yes, if `loyalty` is sent | Points earned in the year. |
| `loyalty.cashback` | int | yes, if `loyalty` is sent | The money value of **those same points** (e.g. 1,520 points = EGP 250). The story shows one turning into the other, so the two must match. If either is 0, the story is skipped. |
| `rank.topPercent` | int 1–100 | no | "Top 5%". Only shown when ≤ 25 by default. The copy says it is based on fill-ups, points and oil changes: rank by those. |
| `wishes` | `{en, ar}[]` | no | New year wishes; one is picked at random. Without it the four built-in ones are used. `ar` is optional. |
| `shareLink` | URL string | no | Added to the share text. |

## Changes from version 1

- `fuel.litres`, `fillUps`, `favoriteGrade` and `roadTrip` became `fuel.fills` and `fuel.grade`.
- New: `user.memberSince`, `car`, `odometer`, `roadside`, `wishes`, `oil.pointsEarned`, `oil.quizOptions`.
- Removed: `tier`, `offers`, `services`, `loyalty.coins`, `user.cardName` and the other oil details.

## Privacy

The shared image contains the user's first name and four numbers. It never includes money, phone numbers, car plates or location history. Keep it that way if you change the share card.
