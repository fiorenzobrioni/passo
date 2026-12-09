# PLANNING, archive 06: towards 1.2.0, the decisions log, §15, 21 Nov to 9 Dec 2026

> Frozen on 9 Dec 2026, at 1.2.0's preparation: a closed part of the plan, moved here from
> `PLANNING.md` without changing a line. Not edited. The live plan is
> [`PLANNING.md`](../../PLANNING.md); the index of every title is [`README.md`](README.md). Here:
> the log from archive 05 to 1.2.0 prepared: the plan archived with the phases done, Phase 20
> dropped, the widgets' finish (Glow, Glass, Aurora) built, reviewed and checked on the phone, a
> card's settings carried out by the process, the CI through Google's mirror, the figures of the
> two measures written, and 1.2.0 prepared. No phase was done in this period: Phases 15, 16, 17,
> 21 and 23 are in archive 05, and 9, the location's introduction («Phases 15 to 20»), 18, 19,
> 20 and 22 stay in `PLANNING.md` §11. The log goes on in `PLANNING.md` §15.

---

## 15. Decisions log: 21 Nov to 9 Dec 2026

- **21 Nov 2026.** **The plan archived, with the phases done** (owner: "yes, archive, commit and
  open the PR"). `docs/planning/05-phases-15-17-21-23.md`: the log had passed 1,000 lines with
  the phone checks up to Phase 23 (archive 05, «The phone checks up to Phase 23 done»), and the
  phases a phone has proved go with it, as «How it is made» says: 15, 16, 17, 21 and 23. §11
  keeps Phase 9, the location's introduction («Phases 15 to 20»), 18, 19 (dropped), 20 and 22.
  «Open» read again: what was ticked stays as it was; the figures of the two measures stay open,
  Phase 15's before any release. Where «State», a box or a phase left here named an entry of
  that log or a phase moved, it now names archive 05. The index is run again; CLAUDE.md says
  where the phases are.
- **22 Nov 2026.** **Phase 20 dropped** (owner, after it was built on a branch, PR #79: "it
  would complicate the app, its code and its pages, too much against the real benefit of the
  feature"). The PR is closed unmerged: nothing of it reaches `main`,
  whose `passo.db` stays at version 11, so no migration is undone and no backup changes. §11's
  Phase 20 section gives way to a note, as 19's did, the number kept; «State» and the
  location's introduction name 18 next, which the owner will weigh before it starts. CLAUDE.md,
  VISION and ADR 0016 (its status, and decision 16) say the same. The archives stay as they
  are: where 04 and 05 name Phase 20 (archive 05, «Phase 20 reviewed: the usual round alone»,
  and the entries that planned 21 and 23 for it to reuse), this entry closes it. What 21 and
  23 built for it (the still route, Your outings) stands on its own.
- **30 Nov 2026.** **A finish for the widgets' ground** (owner: "a setting for a gradient
  background or another effect that makes it less flat and livelier, keeping a premium, clean
  design", then, of the proposals, "we keep Light, Aurora and Glass", "they apply to every
  background, a new card starts flat", "go, start with Passo"). Proposed on a design canvas, five
  finishes on the seven colours and the two surfaces: Glow (the launcher icon's rule, upper left
  light, lower right deep), a glow behind the ring, Aurora (two neighbouring hues in the
  corners), Glass (light from above and a thread along the top edge) and a grain. The first
  Glow and the glow behind the ring were too timid (owner: "I can't tell them from the original"): white on the
  seven colours has only 1 to 6 points of OKLCH lightness to give before the quiet ink drops
  under 4.5:1, so the depth was taken on the dark side, which costs a light ink nothing. After
  the review (mine, asked by the owner: "how do you honestly see them?"), Glow darkens less and
  turns a warm colour toward red rather than brown, a white or dark card deepens toward the
  dress's hue rather than grey, and Aurora's turns stay off yellow-olive (green toward teal,
  ochre toward amber, terracotta toward crimson) and lend the white and dark cards the dress's
  hue. Built: `WidgetFinish` and `widgetGround` in `:core:designsystem` (OKLCH, the inks kept at
  4.6:1, `WidgetFinishTest`), `GroundPainter` in `:widget` (the ground at a quarter of the
  pixels, the thread at full size), `WidgetLook.finish` stored per widget (`finish_<id>`), the
  «Finish» group in the widget's settings, and the ring's notch cut rather than painted. English
  names: Flat, Glow, Glass, Aurora (Glow, because «Light» is already a background); Italian:
  Piatta, Luce, Vetro, Aurora. The settings' README picture regenerated (the new group); the
  widgets' picture is unchanged (flat cards; the notch differs by two levels in 152 pixels, not
  committed). ADR 0005, decision 16. The sister apps follow, one at a time.

- **1 Dec 2026.** **The widgets' Glow and Aurora made distinct** (owner, after the APK of PR #81
  on the phone: "Glass is fine; Light and Aurora are not incisive, you can hardly tell them from
  the solid, so the four options look almost the same, in the settings too. If you agree, make
  them visually different, keeping a premium, clean look"). Agreed, and measured: the first
  Glow and Aurora moved the card's colour by 0.03 to 0.05 in OKLab, a few points of lightness
  (white on the seven colours allows 1 to 6 before the quiet ink drops under 4.5:1) and hues
  turned by 14 to 36 degrees; only Glass had a mark of its own, its thread. Each now has a shape
  of its own, compared first on the seven colours, the two surfaces and the settings' tiles:
  **Glow** is a source, a light in the upper-left corner made fuller in colour (chroma ×1.55)
  over a ground that deepens toward the lower right (−0.13 in OKLCH lightness); **Aurora** washes
  two hues in from opposite corners, turned by 45 and 50 degrees at chroma ×1.45, and from
  orange to green one corner turns away from olive while the other keeps the colour, deeper and
  fuller, so a green card stays green and a terracotta one is not turned pink. On the white and
  dark cards the tints take the dress's hue, stronger. `WidgetGround`'s corner tints became
  washes (a colour from a corner, its ellipse and alphas). `WidgetFinishTest` now asks that every
  finish move the card by 0.06 or more on every ground (three times what an eye tells apart side
  by side) and that Glow's light be fuller than the card. The settings show the four as tiles
  side by side, large enough to show a gradient (two over two at a large text size), where a
  44 by 30 dp swatch could not. ADR 0005, decision 16, describes them as they now are; the
  settings' README picture regenerated.

- **1 Dec 2026.** **The finishes reviewed: the aurora two lights, and the small things** (owner:
  "a review of the implementations, of the code, its correctness and any bugs, and of how the
  new backgrounds are drawn: whether you find them right or whether they can be better and more
  incisive, keeping a premium, clean design", then "apply the new Aurora, the glass's foot and
  points 1 to 3, and fix in the best way every small thing you found, to keep the app premium
  and cared for in every detail"). No bug that stops a merge. Measured on the gallery's own
  pictures, pixel by pixel against the flat card (OKLab, the content left out): Glow 0.06 on
  every colour, Glass 0.04, **Aurora 0.034 on the default green and 0.037 on ochre**, the
  faintest of the three where it is called the liveliest, and 0.05 from Glow, the two the owner
  could hardly tell apart. The cause: from orange to green its second corner was the card's own
  colour made deeper, «deeper and fuller» where sRGB has no fuller green or ochre to give, so on
  those cards the aurora was Glow with a tint. What changed:
  - **Aurora, two lights.** First tried as proposed in the review (the turned corner further, a
    green's to a sea blue, and the other deeper still, 0.10): 0.055 from the flat card, but 0.04
    and 0.03 from Glow, nearer to it than before, since depth in the lower right is Glow's own
    shape. So the second corner is now the card's own colour as a light, fuller and as light as
    the inks allow (Glow's source, in the opposite corner), and an aurora deepens nothing: 0.10
    from Glow on green, terracotta and ochre, 0.04 to 0.05 from the flat card, the level of
    blue's. A terracotta's first corner turns toward amber, where a red has room before olive,
    rather than away from it to a rose no warm card has, and its own light leans to red. The
    other colours, the surfaces and Glow are as they were: the gallery's flat and Glow pictures
    are the same pixel for pixel.
  - **The foot of a white pane of glass** takes the app's hue (it was the surface's own grey a
    tenth darker, #DADEE3, a shadow; ADR 0005 already said «never grey» of Glow).
  - **The glass's thread in three pieces**: the strip painted at full width weighed more than
    the ground under it (about 275 KB against 110 KB on a four-by-two card, at 2.6 density and
    a 28 dp corner), which the quarter-size ground was there to avoid. A card now carries the
    strip's two ends and a sliver of its run, stretched between them: a sixth of the weight, the
    same thread to within a level of alpha. Where a card reads right to left (the phone's
    language, or the app's) a row is laid out from the right and would set each end in the
    other's corner, turned the wrong way (seen so in a card composed in Arabic, before it
    reached a phone): there the card carries the whole strip, which reads the same from both
    sides.
  - **One picture at every opacity.** A finish was computed for the inks the card wrote with,
    and a see-through card bound none: at 49% a Glow's light jumped (+0.035 to +0.12 of
    lightness on azure) under the reader's finger, and no longer matched its tile. It is now
    computed for the inks of the ground at full solidity, whatever the opacity, which only thins
    it. At no opacity a card has no finish (it sent bitmaps of nothing at every repaint).
  - **An ink under the bar is owed what the flat card gives it** (`Shades`): one such ink used
    to free every colour of every ink. No dress has such a card; a wallpaper's scheme may.
  - **The settings' tiles**: keyed by what they paint, not by the dress (with wallpaper colours
    on, its schemes are new objects at every composition and all four were repainted each
    time); four in a row from a 360 dp phone (a tile keeps 64 dp at the default text size, was
    72, which a 360 dp phone missed by two), two over two at a larger text.
  - **Tests**: `GroundPainterTest`, on the painted bitmap (every finish 0.03 from the flat card
    on average, and from each of the others; Glow and Aurora 0.06 apart on a colour; one picture
    at every opacity; the thread's pieces against the whole strip, and their weight); in
    `WidgetFinishTest` the aurora never deepens a colour and turns no hue to olive, whatever
    the colour, the glass's foot, the ink that is owed; in `WidgetConfigScreenTest` every finish
    has its tile, a tile is picked and kept, one row at 360 dp, two over two at twice the text.
    `WidgetFinishTest`'s 0.06 is now said for what it is, the reach of the palette, a colour
    that may stand in one corner only.
  - The settings' README picture is 916 dp tall, not 852: it was cut through the tiles, with
    none of their names. ADR 0005, decision 16, as it now is. Glow's own tweak (the colour held
    for a third of the diagonal) was tried on a mock and set aside: too little to see.

- **1 Dec 2026.** **The finishes checked on the phone** (owner, on the APK of PR #81's last
  commit: "I tried the APK and everything is fine", then, asked whether that covered the first
  box's own checks too, the thread on the Samsung's corner, the ring's notch and the repaint
  when the screen comes on: "it covers the original box's items too"). The box is ticked. The
  same review goes to the sister apps, one branch each.

- **1 Dec 2026.** **A card's settings: carried out by the process, and settled as they close**
  (owner: "when I change a widget, in its size or in its settings (colour, opacity, finish), and
  leave with Done or with back, it does not always update the widget at once. Often I have to
  wait many seconds, or the wake from standby. Is the current redraw code right or not?", asked
  as a check with no change to the code; then, of the three changes proposed: "fine. The one I
  know is needed but would rather not have, or at least not writing endless logs never cut, is
  the error log: tell me how you would do it, otherwise we skip it in this phase. Start from
  Passo and launch the CI, so I try the APK before the others"). Read, not reproduced: no phone
  was at hand. The road is right as far as it goes: every choice is saved and repainted as it
  is made, and a resize is Glance's own. Against the source of Glance 1.2.0, three things in
  Passo were not robust, and two are changed (ADR 0005, decision 17): the save and the repaint
  ran in the screen's scope and were cut short with it (now `SettingsWork`, the process's, one
  at a time and in order; `SettingsWorkTest`), and nothing repainted as the screen closed (now
  once more at `onPause`, if the visit changed the card). A request lost either way left the
  card as it was until the tracking service's next repaint, at the next screen-on or within a
  minute of counted steps: the owner's "many seconds, or the wake from standby". The third, a
  failed repaint that says nothing, waits for the owner's word on the log. Not reached by any
  of this, and said so: the second or few a new Glance session takes to draw, a session whose
  job is queued and taken for running, and a resize, which no line of Passo asks for. The
  sister apps follow once this one is tried.

- **1 Dec 2026.** **The CI goes through Google's mirror, and runs once for a push** (owner,
  after a run of PR #81 stopped on Maven Central's 429 before a test had started: "do those
  changes, so we close that annoying problem at the root. Do it for all the repos"). Twice in
  one day in the family: Robolectric's Android image on a sister's run, then here
  `nativeruntime-dist-compat-1.0.19.jar` (`2bc11cd`, the pull request's run; the push's run of
  the same commit was not touched). Two changes to the workflows. **Every Gradle run asks
  Google's mirror of Maven Central first**: `gradle/google-maven-mirror.init.gradle.kts`,
  written for the cloud sandbox, is copied into Gradle's `init.d` by a step of `android-ci.yml`
  and of `release.yml`, so no command can forget it. Tried here before the push: one
  resolution, refreshed, sent 364 requests to the mirror and none to `repo.maven.apache.org`,
  with the flag and from `init.d` alike, and the mirror serves the jar that failed. **Only
  `main` runs on a push**: a branch with a pull request open ran twice for every push, once
  for each event, and the two fetched the same jars at the same moment. A branch with no pull
  request is run by hand (`workflow_dispatch`, already there). What changes for a branch's
  APK: the pull request's run builds it, on the branch merged with `main` as it stands.
  CLAUDE.md says both.

- **1 Dec 2026.** **The card's settings on the phone, and the work reread** (owner, on the APK
  of `b393669`, a Samsung S24 Ultra on One UI 9.5: "the redraw is not instant, but better than
  before"; of the log, "not for now"; then "replicate the widgets' fix on the other four apps,
  first reviewing how you did it in Passo, to check it and correct what is imprecise"). The
  box is ticked on those words: the card follows its settings without the wait for a
  screen-on, and what is left is the second or few a Glance session takes to draw, which no
  line of Passo decides (ADR 0005, decision 17). Of a resize nothing was said. The reread
  found two things of mine to put right, in `SettingsWork` and `PassoWidgets`. A save and its
  repaint were queued as one piece, so a slow repaint kept the next choice unsaved, where
  before every save went by itself: now only the saves take turns, and the repaint as the
  screen closes waits for them alone. And the repaint ran on the main thread, with its calls
  to the system as the reader left: now off it, as every other repaint is. `SettingsWorkTest`
  pins both. A failed repaint still says nothing: no log for now, the owner's word. Carrying it
  to the sister apps found a third: the order of the saves leaned on the caller being on the
  main thread, on a scope that starts at once, which one of the apps' process scope is not. A
  piece of work now takes its turn in the caller's own thread before it is dispatched
  (`CoroutineStart.UNDISPATCHED`), so the order of the calls is the order of the saves on any
  dispatcher, and a test says so.

- **1 Dec 2026.** **The reread settings' work tried on the phone** (owner, on the APK of
  `9b3721c`: "all tried, but for Saldo", and "close the open points of the tests of all the
  apps, apart from Saldo"). The box of a card's settings was ticked on the APK before the reread
  (`b393669`); the three corrections that followed it are tried with this one, and nothing of
  this work is open here. The sister apps took the reread form and were tried the same day,
  all but the one the owner cannot try now. The pull request is ready for the owner's merge.

- **9 Dec 2026.** **The figures of the two measures, written** (owner, of the outings with GPS
  walked before 21 Nov 2026, in Italian: "I did several walks with GPS on a Samsung Galaxy S24
  Ultra, and the consumption with GPS on was only 1–2% of the battery an hour (outings of 30
  minutes, 1 hour and 2 hours tried). Excellent. Walks with headphones listening to music and
  with signals on (they interrupted the music to give me a signal). No wake-lock problem seen.
  GPS distances checked afterwards on Maps by exporting the route. One day I stopped about 10
  minutes to talk with a friend met on the way: the pause was not counted and it came back on
  after the pause. The known distance was checked and was right. I close all these points").
  The report is `docs/battery/2026-12-09-outings-with-gps.md`, in the owner's words, beside the
  interval walks of 4 and 5 Oct; one figure was given, and none is written that was not.
  - **Phase 15's**: about 1 to 2% of a battery an hour, with GPS, for outings of 30 minutes, 1
    and 2 hours. The editor's line under «Measure with GPS» says it («About 1 to 2% of the
    battery an hour, only while you walk», «Circa l’1–2% della batteria all’ora, solo mentre
    cammini»; `editor_gps_costs`, which `PlanEditorScreenTest` reads), and so do §9's rule 9,
    ADR 0016's decision 10 and the CHANGELOG's «What GPS costs» («Measured on a phone»). The
    receiver asleep at a stop and back after it, and the known distance, were seen and checked,
    not timed or written as figures.
  - **Phase 13's**: the signals were told over music, through the headphones, on those outings,
    and no wake-lock problem was seen. §9's rule 7 keeps «about 1 to 3% of a battery an hour»,
    now said to be an estimate not measured on its own, with the owner's 1 to 2% for signals
    and GPS together beside it; the notes that say «about 1 to 3%» (the editor's, a city walk's,
    the guide's) stay as they are, the measure inside them.
  - **Not measured, and said so in the file**: no signal's delay was read from the log (the 2 s
    ahead of 5 Oct is still the only timing), nor whether the wake lock of §9.7 was held; the
    measured share and the distances were not given as numbers; the battery is one range for
    all three lengths, not one per outing, and how it was read is not in the report.
  The box «The figures of the two measures, written» is closed on the owner's word. Nothing in
  the code changes but the editor's line and its test.

- **9 Dec 2026.** **1.2.0, prepared** (owner, 9 Dec 2026: "prepare release 1.2.0"; the version
  approved by the owner). **1.2.0, a minor**: everything since 1.1.0 is new or mended, and
  nothing the reader has breaks (the database migrates by itself from 1.1.0's schema 6 to 11,
  tested from 1.0.0's 3 in `UpgradeFromFirstReleaseTest`; the routes have a database of their
  own, made at the first route). One permission is added, location, asked only in context for
  an outing with «Measure with GPS» on (§10, ADR 0016), which semantic versioning does not
  count as a break. `passo.versionName` is 1.2.0 (`versionCode` 10200). As for 1.0.0 and 1.1.0,
  the release notes are a short section in `CHANGELOG.md` (what is new, what is better, still
  private and light, with the figure of an outing with GPS), which `release.yml` takes as the
  release's page (checked with its own `awk`), and the entry-by-entry record of the period moved
  to `docs/CHANGELOG-1.2.0.md`. VISION says Phases 15, 16 and 17 go out in 1.2.0; «State» and
  CLAUDE.md say it is prepared, «released» waiting for the tag. The plan archived at the
  release, as «How it is made» says (archive 06: the log from 21 Nov 2026 to this entry; no
  phase was done in the period, so none moves). «Open» keeps Phase 7's Baseline Profiles, R8
  full mode and startup check, which are work, not a check, and gains the update from 1.1.0 to
  1.2.0 on a phone. To publish: merge this branch into `main` (CI green), install 1.1.0 and
  update over it on a phone (Open), then tag `v1.2.0` on `main` and push the tag:
  `release.yml` checks the tag against the version, runs the gates, signs the APK with the
  release key and publishes it with its SHA-256 and the R8 mapping.
