# FoodUtils

A quality-of-life RuneLite plugin that displays consumable values directly on inventory items.

---

## ✨ Features

- Calculates how much you will actually gain based on current stats
- Supports both food and potion effects
- Handles special cases like anglerfish, brews, and multi-effect items
- Customizable display, positioning, and colors

---

## 🖼️ Examples

*At 90/99 HP, a shark shows +9/20 in Both mode. You can use 9 of its 20 healing points.*

| Base | Effective | Both |
|------|----------|------|
| ![Base](Images/BaseHp.png) | ![Effective](Images/EffectiveHP.png) | ![Both](Images/BothHp.png) |

---

## 🧰 Menu

<div align="center">
  <img src="Images/Menu2-11.png" alt="FoodUtils settings in RuneLite" width="250">
</div>

---

## ⚖️ Mixed Consumables

Some items both heal and boost stats.

You can choose how these are displayed:

- **Heal mode** - shows healing values
- **Boost mode** - shows stat boosts

Boost mode picks the largest usable base boost. Ties favor the larger current gain.
HP-only items and bluefin keep their food display.

## What the colors mean

| Default color | Meaning |
|---|---|
| White | You can use the full benefit. |
| Red | You can use some of the benefit, but part of it would be wasted. |
| Gray | You would gain nothing. |
| Gold | Restoration happens over time. |

You can customize all four colors in FoodUtils settings.

**Why can a Super combat potion show `+19/19` in red?** The number shows one
stat's boost. The color accounts for all supported boosts in the dose. If Attack
is already fully boosted, you can still gain all 19 levels in both Strength and
Defence. The wasted Attack boost turns the label red.

## Reading special values

| Example | Meaning |
|---|---|
| `+1~3` | Purple sweets can heal 1 to 3 HP. |
| `+1~2/3` | With 2 HP missing, the effective range is 1 to 2 out of a possible 3. |
| `+0~30` | At 99 HP level, a regular kebab can give no healing or as much as 30. |
| `~66` | Prayer regeneration schedules 66 points over eight minutes. Actual benefit depends on future Prayer use. |

A question mark indicates the most likely heal for a super kebab. For random
heals, the waste color means the highest roll would be capped.

---

## 🍖 Delayed Heal Foods

Some foods heal in two stages rather than all at once. Hunter meats heal an initial amount immediately, then heal again after 7 ticks (4.2 seconds).

The plugin correctly accounts for both stages and shows the full value. You can configure how the heal is displayed:

| Mode | Shows |
|------|-------|
| Base | Immediate heal only |
| Delayed | Delayed heal only |
| Dual | Both portions (e.g. +13-10) |

Single-portion modes color just that portion. Dual mode uses the combined heal
unless multicolor is enabled. The second heal assumes no intervening damage or
healing. Eating a second Hunter meat replaces the pending heal.

## Checking the numbers

FoodUtils reads [RuneLite Item Stats](https://github.com/runelite/runelite/blob/runelite-parent-1.13.10/runelite-client/src/main/java/net/runelite/client/plugins/itemstats/ItemStatChanges.java) locally. The following OSRS Wiki tables explain the main special cases.

- [Anglerfish](https://oldschool.runescape.wiki/w/Anglerfish) and [haddock](https://oldschool.runescape.wiki/w/Haddock) have different overheal caps.
- [Strawberries](https://oldschool.runescape.wiki/w/Strawberry) heal 3 at 50 HP. [Watermelon slices](https://oldschool.runescape.wiki/w/Watermelon_slice) gain a point at levels 20, 40, 60 and 80, where the Wiki table differs from RuneLite 1.13.10.
- [Hunter meats](https://oldschool.runescape.wiki/w/Hunter_meat) heal in two stages. [Kebabs](https://oldschool.runescape.wiki/w/Kebab) and [purple sweets](https://oldschool.runescape.wiki/w/Purple_sweets) have variable outcomes. The [food table](https://oldschool.runescape.wiki/w/Food/All_food) gives the likely value for super kebabs.
- [Ancient brews](https://oldschool.runescape.wiki/w/Ancient_brew) and [forgotten brews](https://oldschool.runescape.wiki/w/Forgotten_brew) can restore Prayer above its base level. [Prayer regeneration](https://oldschool.runescape.wiki/w/Prayer_regeneration_potion) works over time.

---

## 🐛 Bugs and Suggestions

If you notice any bugs or have suggestions, feel free to use the Issues link in the top right and I'll work on it when I have time.

---

## 🚀 Version

**v1.22**
- Fixed the amount and color shown for instant Prayer restores. With 90/99 Prayer, a dose worth 33 points shows +9/33 in Both mode and uses the waste color.
- Corrected anglerfish, strawberries, watermelon slices, overhealing, and Hunter meat colors.
- Added variable healing ranges and whole-dose colors for multi-stat potions.
- Combined food and potion rendering so mixed items share one calculation and one set of exclusions.
- Switched to the standard RuneLite Plugin Hub build.

**v1.21**
- Added support for hunter meats with two-stage delayed healing (immediate + 7 tick delay)
- Added dual/split display mode for delayed heal foods with optional per-portion coloring
- Added prayer regeneration potion support (gradual restore shown with ~ prefix in gold)
- Fixed hunter meat heal totals - previously only the first heal stage was shown
- Fixed strawberry heal formula (was using incorrect rounding)
- Added basket of strawberries support (all 5 dose variants)
- Added Armadyl brew, Guthix rest, and Haddock support
- Blocked TOA-specific items and Menaphite remedy to avoid misleading display values
- Blocked Bluefin tuna from potion overlay (food item, not a potion)

**v1.2.0**
- Added potion boost overlay
- Added mixed consumable handling
- Switched food handling to RuneLite item stat system
- Improved overlay accuracy
