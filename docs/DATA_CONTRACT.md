# Data contract

One JSON object per user per year. Both apps decode the same JSON. Unknown fields are ignored, so the backend can add fields without breaking older app versions.

Full examples: [`shared/samples/wrapped_full.json`](../shared/samples/wrapped_full.json) (heavy user) and [`wrapped_minimal.json`](../shared/samples/wrapped_minimal.json) (light user).

## Rules

- **Optional means optional.** If you leave out a section (or send `null`), its story is skipped. Don't send zeros or made-up values to fill gaps.
- Send numbers as plain integers (no formatting, no currency signs). The apps format them for the user's locale.
- Names (`firstName`, tier names, service names, offer titles) are shown as sent. Send them already translated for the user's language.
- Money is in whole units of `currency` (e.g. `1800` = EGP 1,800).

## Fields

| Field | Type | Required | Notes |
|---|---|---|---|
| `schemaVersion` | int | no | Currently `1`. |
| `year` | int | **yes** | e.g. `2026`. |
| `currency` | string | **yes** | Shown before amounts, e.g. `"EGP"`. |
| `user.firstName` | string | **yes** | Used in greetings. |
| `user.cardName` | string | no | Name printed on the tier card. Falls back to `firstName`. |
| `fuel.litres` | int | yes, if `fuel` is sent | Total litres for the year. `0` hides fuel and the quiz. |
| `fuel.fillUps` | int | no | Number of fill-ups (chip). |
| `fuel.favoriteGrade` | string | no | e.g. `"Mobil 92"` (chip). |
| `fuel.peakMonth` | int 1–12 | no | Month with the most fuel (chip). |
| `fuel.roadTrip` | object | no | `{ "count": 6, "from": "Cairo", "to": "Aswan" }`. A fun comparison: litres ≈ this many trips. Computed by the backend. |
| `fuel.quizOptions` | int[3] | no | Quiz answers. Must contain `litres` and 3 different positive values. If missing or invalid, the apps generate them. |
| `oil.changes` | int | yes, if `oil` is sent | |
| `oil.product` | string | no | e.g. `"Mobil Super 3000"`. |
| `oil.viscosity` | string | no | e.g. `"5W-30"`. |
| `oil.litres` | int | no | Litres of oil. |
| `oil.avgKmBetweenChanges` | int | no | |
| `oil.months` | int[] | no | Months (1–12) of each change, for the timeline. |
| `services.visits` | int | yes, if `services` is sent | Service-centre visits. |
| `services.spent` | int | no | Total spent on services. |
| `services.top` | `{name, count}[]` | yes, if `services` is sent | Most-used services, most-used first. Up to 4 are shown. |
| `loyalty.pointsEarned` | int | yes, if `loyalty` is sent | |
| `loyalty.pointsRedeemed` | int | no | |
| `loyalty.coins` | int | yes, if `loyalty` is sent | |
| `loyalty.cashback` | int | yes, if `loyalty` is sent | Money back to the wallet. |
| `tier.current` | `{code, name}` | yes, if `tier` is sent | `code` is one of `bronze`, `silver`, `gold`, `platinum` (picks card colours; unknown codes look gold). `name` is shown. |
| `tier.next` | `{code, name}` | no | Leave out when the user is at the top tier. |
| `tier.progress`, `tier.target` | int | no | e.g. `75` of `100` points to the next tier. Without both, no progress bar is shown. |
| `offers.redeemed` | int | yes, if `offers` is sent | |
| `offers.saved` | int | no | Money saved with offers. |
| `offers.top` | `{title, badge, uses}[]` | no | Up to 3 coupons. `badge` is the big text (`"50%"`, `"FREE"`). The most-used one is "your go-to". |
| `rank.topPercent` | int 1–100 | no | "Top 5% of Mobilawy drivers". Only shown when ≤ 25 by default. Define the ranking on the backend (e.g. by litres or visits) and keep the copy in `rank.basis` in line with it. |
| `shareLink` | URL string | no | Added to the share text. |

## Privacy

The share image contains the user's first name and their stats. It never includes phone numbers, card numbers or location history. Keep it that way if you change the share card.
