# Outings with GPS, the owner's measure (reported 9 Dec 2026)

The owner's report of 9 Dec 2026 on outings walked before 21 Nov 2026, the measures of Phase 15
(PLANNING.md §11 Phase 15, «On a device (owner), the measure»; `docs/adr/0016-location.md`) and
of Phase 13's outing with signals (`docs/adr/0013-interval-walks.md`), as the owner gave them,
in Italian, translated here. Not read from the diagnostics log and no `batterystats` taken: this
records what the owner saw and checked, and the one figure they gave.

## Setup

- Phone: a Samsung Galaxy S24 Ultra.
- Outings: several walks with «Measure with GPS» on, of 30 minutes, 1 hour and 2 hours.
- Headphones on, music playing, the outing's signals on: they broke into the music to be told.

## What the owner reported

| What | The owner's word |
|---|---|
| Battery with GPS on | **1 to 2% of the battery an hour**, at each length tried (30 min, 1 h, 2 h). "Excellent." |
| The signals | Told on the way, breaking into the music in the headphones. |
| The wake lock | No problem seen. |
| The distance | The route exported and checked afterwards on Google Maps; a known distance checked and right. |
| A stop | About 10 minutes still, to talk with a friend met on the way: the pause was not counted, and the receiver came back on after it. |

The owner closed the points of both measures on these words.

## What was not measured as a number

- **The battery an hour is one range, 1 to 2%, for all three lengths**, with GPS and signals and
  music together: not one figure per outing, and not the signals' wake on its own. How it was
  read (Passo's line on the system's battery page, or the phone's level) is not in the report.
- **The wake lock of §9.7 is in the figure**: the S24 Ultra is the phone of 4 and 5 Oct (owner,
  9 Dec 2026), whose step counter has no wake-up variant (`2026-10-04-interval-walk.md`), and on
  it an outing with signals or with GPS holds the wake lock; the 1 to 2% includes it. When it was
  taken and let go on these outings was not read from the log.
- **No delay of a signal was read from the log**: neither a kilometre's nor an interval walk's
  change. The owner heard them come; the 2 s ahead of 5 Oct (`2026-10-05-interval-walk.md`) is
  still the only timing measured.
- **The measured share** (the part of the distance from fixes, ADR 0016 decision 6) and the
  distances themselves were not given as figures: the known distance was right, the exported
  route followed the streets.
- **The receiver asleep at a stop and awake at the first step** was seen, not timed: the stop of
  about ten minutes was not counted, and the measure went on after it.

## What is written from it

- The outing editor's line under «Measure with GPS»: about 1 to 2% of the battery an hour, only
  while you walk. The CHANGELOG says the same, measured on a phone.
- PLANNING.md §9, rule 9: the figure, with this file. Rule 7: the wake lock's own cost is still
  the estimate it was (about 1 to 3% an hour), not measured apart; on this phone, which holds it,
  an outing with signals and GPS together came to 1 to 2%, the wake lock included, with no
  wake-lock problem seen.
