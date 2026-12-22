# ADR 0005: Two widgets in Chiaro's dress (Phase 4)

- Status: accepted
- Date: 2026-09-25
- Amended: 21 Nov 2026 (owner; PLANNING.md §11 Phase 23, step 23.1): a card's tap names the page
  it opens, Today or the outing it shows (decision 8, below; `docs/adr/0008-goals-and-system-surfaces.md`,
  decision 8)

## Context

PLANNING.md §7 planned one Glance widget, resizable from 1×1 to 4×2. For Phase 4 the owner asked
for **two**, equal in their minimum and maximum size and adaptive in layout, styled after
Chiaro's widgets (typography, the card, and their settings: colour, opacity and the rest) so
that a Passo card beside a Chiaro card on one home screen reads as one ecosystem: one in the
style and spirit of Chiaro's «In parole» (words, small marks if needed), one with a graphic
part in the style of Chiaro's «Colpo d'occhio».

## Decisions

1. **Two cards, named after Chiaro's**: «A colpo d'occhio» / «At a glance» (`GlanceWidget`) and
   «In parole» / «In words» (`WordsWidget`). The glance card is Chiaro's with the ring where the
   weather glyph was: the picture the card is read by across a room. The words card is Chiaro's
   four ranks of type (hero Bold scaled to the grant, sentence 18 sp Medium, facts 16 sp, the
   footnote), with two marks at a line's size: a check before a met goal and a pause.
2. **One size spec for both**, checked by a test: default 4×1 (Chiaro's pair opens there), a
   minimum of one cell (`minResize*` 40 dp) and **no maximum**. A maximum in dp cannot mean "four
   cells": Launcher3 converts it to cells for every grid profile it supports and keeps the
   smallest answer, so a value that allows four cells in portrait refuses them where landscape
   cells are wide, and one that never refuses them is not a cap. Every layout instead has a form
   for any grant: the glance card is DOT (one cell), NARROW, WIDE, TALL or PANEL; the words card
   LINE, ROW, STACK or PANEL. The arithmetic is pure and pinned by `GlanceLayoutTest` and
   `WordsLayoutTest` at Chiaro's reference grants; what only the launcher's face can answer (a
   count's width, a sentence's lines) is measured with `Paint` / `StaticLayout` in the system
   face, which is the one the launcher draws in.
3. **Chiaro's card, value for value**: the 24 dp corner, 14 dp insets (6 above and below a
   one-row card), the grounds (light, dark, the phone's, or one of **Chiaro's seven colours**,
   hex for hex, in `WidgetPalette.kt`), the opacity slider in 5% steps, and **Chiaro's ink
   rule** (`widgetInk`, `WidgetInkTest`): white inks on a colour, the scheme's own on light or
   dark, and below 50% solidity the wallpaper's hint decides for the colour and the phone's card.
   The default was Chiaro's, a solid blue card, until 15 Nov 2026; since then it is the app's
   green (below). No sky ground: Passo has none to draw.
4. **Per-widget settings**, from the launcher's reconfigure flow (`configuration_optional`, so a
   card is placed at once): the real card at the top, drawn by the same composition the
   receiver runs through `GlanceRemoteViews`, with chips for every reference size and a line
   saying what that size carries; the background, colour and opacity; the content switches that
   mean something on that card (sentence and hours on the glance card, sentence, goal, distance
   and calories, and the day in figures on the words card); the ring's side on the glance card.
5. **The ring is a bitmap** (the §7 spike). The alternative was 21 vector levels at 5% steps plus
   a notch per level: the arc would stop at the nearest 5% and the notch would put "usual" up to
   400 steps away from where it is, for 40-odd drawables that still could not take the card's
   inks without a layer each. The bitmap is painted at the exact size shown, capped at 416 px a
   side (0.7 MB at most, about 50 KB for a one-row ring), one per card: far under the Android 17
   RemoteViews bitmap cap, which is sized to the screen.
6. **The day hour by hour is boxes**, as planned: 24 bars against the busiest hour, the hour
   under way in the ring's ink and the hours gone in the same ink lighter, the hours to come a
   baseline. Glance drops the eleventh child of a container silently, so the bars are four
   groups of six, and a group's first bar carries the label (00, 06, 12, 18).
7. **Push, never poll** (§7, §9): the service reports what happened through `WidgetUpdates`
   (declared in `:core:data`, bound by `:widget`) and `WidgetUpdatePolicy` in `:core:domain`
   decides: at once at screen-on (after the flush), at most once a minute while the screen stays
   on and only if the count moved, at once for a new day or a goal just reached, never with the
   screen off. Two events repaint with the screen off too, one repaint each: a change in tracking
   (a stopped service cannot repaint at the next screen-on) and a setting (only changed with
   someone in the app). `updatePeriodMillis` is 0.
8. **A count that is not moving says so** (`CountingState`): paused, stopped by the system, or
   without the permission, the card says it in the sentence's place ("Paused · tap to resume"),
   or in a footnote where there is no such place, and the ring goes quiet with a pause mark.
   Tapping a paused card opens the app asking it to resume (`TrackingControl.EXTRA_RESUME`): the
   foreground service is started from the activity, where Android allows it, and the reader sees
   it happen. An `ActionCallback` would have tried to start it from a broadcast.

   *Amended 21 Nov 2026 (owner; PLANNING.md §11 Phase 23, step 23.1):* a card's tap brought the
   app back on the page it was last left on, not on Today as §7 says: the launch intent alone
   restores the task as it was. It now asks for Today by name (`AppDoors.EXTRA_OPEN_TODAY`, in
   `widgetTapIntent`), a paused card for Today and the resume together, and a card that shows an
   outing under way for that outing's page (Phase 21).
9. **The same numbers as Today**: the model is `TodayOverview` over the stored minutes plus the
   service's buffer (`LiveSteps`), so the widget and the screen never tell two stories. The usual
   day is computed once per day, not at every repaint.
10. **Previews**: a static `previewLayout` of the default card for the picker, and on Android 15+
    the generated previews (`providePreview` from a seeded sample day), published once per app
    version because the platform rate-limits the call.
11. **Glance brings WorkManager**, which runs Glance's sessions, and asks only for 2.7.1 (2021):
    with nothing else pinning it, that is what shipped, and on the owner's phone both cards stayed
    on Glance's loading spinner (device report, 25 Sep 2026). WorkManager is now **pinned to 2.10.5**,
    Chiaro's version, the one proven under Glance widgets on that phone (and with it both cards
    draw there, confirmed by the owner the same day), and Glance stays on the
    latest stable (1.2.0, newer than Chiaro's 1.1.1: the owner asked for the most modern one). Its
    `WAKE_LOCK` (held by the job while a card is drawn) and `ACCESS_NETWORK_STATE` (nothing can
    leave the phone without `INTERNET`) stay as WorkManager declares them, as in Chiaro: the
    first version removed the second, the one change nothing on a phone had run with.
    **Since 11 Dec 2026 the pin is 2.12.0** (PLANNING §15, «After the new build environment:
    the code checked, and WorkManager 2.12.0»): the same two permissions and no other, read by
    the build's own gate; what a phone has to say of it is a box in PLANNING's «Open».
12. **A card never waits forever.** Glance keeps its loading spinner until `provideContent` is
    reached, so the read is bounded (10 s) and cannot throw: a failure is logged under the tag
    `PassoWidget` and drawn as a card that says the day could not be read, and the next repaint
    tries again (`guardedLoad`, `GuardedLoadTest`).
13. **Measured in the launcher's face, and never cut** (amendment of 5 Oct 2026, from the owner's
    Samsung). A card measures its text with the very appearance Glance sets it in (the theme's
    device-default family at the weight asked, `widgetPaint`), breaks lines as a `TextView` does,
    and budgets each line 6% wider than measured (`FACE_MARGIN`). What would still not fit is said
    in fewer words, made smaller (a count, the status footnote) or left out (the day's sentence,
    the goal, the eyebrow, the day in figures), never cut. `WidgetFitTest` pins it across every
    form, both languages and three text sizes, with every line drawn 5% wider.
14. **One type scale for the family's cards** (amendment of 13 Oct 2026, from the family's widget
    review). Chiaro's widgets grew a scale of six steps, each a role (caption 11, label 13, body
    16, title 22, display 30, hero 34), and the family's cards print in it so a fact or a label is
    one size on every card: `WidgetType.kt`, held by `WidgetTypeTest`. Here the status footnote
    went from 12 to 13, the words card's detail labels from 14 to 13 and the empty card's message
    from 14 and 12 to 16 and 13; sizes the grant decides are not steps. The words card's
    sentence stayed off the scale at 18 sp for the reason in decision 1 until the owner put it
    on too, the same day: 16 sp, sorted from the facts by weight and ink.
15. **The launcher's corner** (amendment of 13 Oct 2026, from the family's widget review). The card
    takes the radius the launcher gives its widgets (`system_app_widget_background_radius`, in
    `WidgetCard`, the settings preview and `widget_preview_card`) instead of decision 3's fixed
    24 dp: the same on stock Android 16, and the launcher's own wherever a phone sets another.

16. **A finish over the ground** (amendment of 30 Nov 2026, owner, from the family's design
    review of the widgets' backgrounds: "less flat, livelier, keeping a premium, clean design").
    A card's ground can be finished, per widget, on any background: **flat** (the default, and
    every card placed before), **Glow** (a light in the upper-left corner, fuller in colour,
    over a ground that deepens toward the lower right: the launcher icon's light, made a
    source), **Glass** (light from above, a one-dp thread along the top edge; along the foot,
    dark, on a light card) or **Aurora** (two hues washed in from opposite corners). Five were
    drawn and compared on a design canvas (Alone, a glow behind the ring, and Grana, a grain,
    were set aside). **A finish must be seen, and told from the others**: the first Glow and
    Aurora, gradients of a few points of lightness and hues turned by 14 to 36 degrees, could
    not be told from a flat card on the owner's phone (1 Dec 2026), nor from each other in the
    settings; each now has a shape of its own (a source, a pane, two hues) and moves the card's
    colour by at least 0.06 in OKLab (`WidgetFinishTest`). That is the reach of its palette, a
    colour that may stand in one corner only: what the whole card shows is measured on the
    painted bitmap, where every finish stands 0.03 from the flat card on average, pixel by
    pixel, and as far from each of the others, and Glow and Aurora 0.06 apart on a colour
    (`GroundPainterTest`; review of 1 Dec 2026).

    - **Computed, never a table.** `widgetGround` (`:core:designsystem`, `WidgetFinish.kt`) moves
      the card's colour in OKLCH and brings it back into sRGB by chroma, so the same rule serves
      the seven colours, both dresses' surfaces and the wallpaper's colours. Every colour painted
      keeps every ink the card writes with (the count, the quiet lines, the status) at 4.6:1 or
      more (`WidgetFinishTest`), the inks of the ground at full solidity, whatever the card's
      opacity: a finish is one picture, which the opacity only thins (computed for the inks of
      a see-through card, which bind nothing, it changed colours as the opacity crossed 50%,
      and no longer matched its tile). An ink the flat card itself carries under the bar is
      owed what the flat card gives it. White has 1 to 6 points of OKLCH lightness to give on the seven
      colours, so a finish is seen by other means: the dark side, which costs a light ink
      nothing, and colour (Glow's light is fuller, not paler; Aurora turns its hues by 45 to 50
      degrees, chroma half again). A warm colour turns toward red as it darkens (an ochre
      darkened in place goes olive, a terracotta brown); Aurora's turns stay off yellow-olive,
      and on the colours from red to green, where a turn either way could reach it, one corner
      turns (away from olive, a green's as far as a sea blue; a terracotta's toward amber,
      where a red has room before it) and the other is the card's own colour as a light, fuller
      and as light as the inks allow, so a green card stays green. An aurora deepens nothing:
      depth is Glow's shape, and with a deeper second corner the aurora on green, terracotta
      and ochre was Glow with a tint (0.05 from it, card for card, and on the default green
      the faintest of the three; 0.10 now). A white or dark card's tints take the dress's own
      hue, never grey (a white card deepening to grey reads as a shadow), the foot of a white
      pane of glass included.
    - **Painted, as the ring is** (`GroundPainter`): a `RemoteViews` takes no gradient built at
      run time. The ground is painted at the card's own pixels, each rounded up or down by chance
      (a grain), where the update's grounds fit in 3 MB together, else at a half or a third of
      them (amendment of 22 Dec 2026, below); the glass's thread, which must stay one pixel
      sharp, is painted at full size in a strip as tall as the launcher's corner, which it
      follows. A card carries the strip's two ends and a sliver of its run, stretched between
      them, three bitmaps in a row: the whole strip weighed more than the ground under it
      (about 275 KB against 110 KB on a four-by-two card, at 2.6 density and a 28 dp corner),
      and a sixth of it draws the same thread to within a level of alpha. Where a card reads
      right to left a row would set each end in the other's corner: there it carries the whole
      strip, which reads the same from both sides (`cardReadsRightToLeft`). A flat card is
      painted exactly as before, and so is a card at no opacity, which has no ground to finish.
    - **The notch's gap is cut, not painted** (`RingPainter`): its halo was the card's colour,
      which on a gradient would be a patch; the gap is now cleared from the ring's bitmap, so
      whatever ground the card has shows through, flat or finished.
    - **No bands** (amendment of 22 Dec 2026, owner: "I see bands"). Two causes. Glass was four
      stops joined by straight runs, the second paler in chroma than its neighbours: a greyish
      stripe a third of the way down and a corner in the slope. It is now one curve, straight in
      OKLab and eased at its ends (`smoothRun`), a touch fuller in colour and its foot at −0.12;
      the washes of Glow and Aurora fall off on a smoothstep (`falloff`). And the ground was
      painted at a quarter of the card's pixels with the platform's ordered dither, whose pattern,
      enlarged, came out as rows. It is now computed in floats and rounded once, with grain. The
      full size weighs about 1.8 MB on a four-by-two card at 2.6 density, where it was 110 KB: the
      cost accepted for it, only for a finished card and only when a card is redrawn. Android
      refuses, by crashing the app, an update whose bitmaps weigh more than a screen and a half, and
      Glance sends every size of a card in one, so `groundScale` shares 3 MB among them.
    - The settings offer it as a group of its own after the background: four tiles side by
      side, each the card's own ground so finished and large enough to show it, the name under
      it (four in a row from a 360 dp phone at the default text size, a tile keeping 64 dp
      times the text size; two over two beyond); a 44 by 30 dp swatch was
      too small to tell a gradient from a flat colour (`WidgetConfigScreen`). The ink rule
      (`widgetInk`) does not change: a finish never decides an ink.

17. **A card's settings are carried out by the process, and the card settles as they close**
    (amendment of 1 Dec 2026, owner: after a change to a card's settings or to its size, "it
    does not always update the widget at once; often I wait many seconds, or the wake from
    standby. Is the redraw code right or not?"). Read against the source of Glance 1.2.0, not
    tried on a phone here. Every choice was already saved and repainted as it was made, and that
    much was right. What was not robust:

    - **The save and the repaint ran in the settings screen's own scope**, which ends with the
      screen: a choice followed at once by «Done» or back could be saved and never repainted,
      or not saved at all. They are now the process's work (`SettingsWork`,
      `PassoWidgets.applyLook`): the saves one at a time in the order asked, each followed by
      its repaint, off the main thread, and no save waiting for a repaint (the first draft
      queued the two as one piece; reread on 1 Dec 2026, before the sister apps took it).
    - **Nothing repainted as the screen closed.** One request that did not get through left
      the card as it was until the tracking service's next repaint, which comes at the next
      screen-on or within a minute of counted steps: what the owner saw. The card is now
      repainted once more as the reader leaves (`onPause`: «Done», back, the home gesture), if
      the visit changed it.
    - **A repaint that fails is caught and says nothing.** Left so for now: asked how a log
      would be kept from growing, before deciding. The answer given: one line to the system's
      own log, a ring kept in memory and never a file, and only when a repaint fails.

    What this does not reach, and the owner is told. A card is drawn by a Glance session, a
    WorkManager job that lives 45 seconds: a new one takes a second or a few to draw, and Glance
    takes a session whose job is only queued for one that is running, hands it the request and
    draws nothing until the job runs (`SessionManager.isSessionRunning`: RUNNING or ENQUEUED).
    A resize is all Glance's: with `SizeMode.Exact` every new size is a new composition, by the
    same road, and no line of Passo asks for it.

## Consequences

- PLANNING.md §7 describes the two cards; the single-widget table is superseded.
- The acceptance checks that need a phone (two launchers, light and dark, a repaint within about
  5 s of the screen coming on, no repaint while it is off) were run and passed by the owner on
  25 Sep 2026.
- Chiaro's card colours and ink rule are copied, not shared: a change there is carried here by
  hand, as the schemes are (ADR 0004).

**Amended 2 Nov 2026** (owner): «At a glance»'s bars can show the last seven days instead of
today's hours, chosen per card (`WidgetLook.panel`): seven boxes on the world's scale with a
hairline at today's goal, under the same ink rule (PLANNING.md §15, «The last seven days on At a
glance»).

**Amended 14 Nov 2026** (owner): the two cards swap names, so that «In parole» is the same card in
the whole family. The ring card (`GlanceWidget`) is now «In words» / «In parole», the card in type
alone (`WordsWidget`) «At a glance» / «Colpo d'occhio»; what each card shows does not change, and
neither do the code's names: a card placed on a home screen is bound to its receiver's class
name, so renaming `GlanceWidgetReceiver` or `WordsWidgetReceiver` would remove it from every phone.
Above, the names are the ones of the time.

**Amended 15 Nov 2026** (owner): the names swap back, for the whole family's sake the other way:
«At a glance» / «A colpo d'occhio» is the card with a picture (Chiaro's glyph card, the ring here
and on the budget's card, the dial on the clock's), «In words» / «In parole» the card in type
alone. The ring card (`GlanceWidget`) is «At a glance» again and the code's names agree with the
cards' once more. «At a glance» is declared first and opens at 4×1 (the launcher's list sorts by
name, and «A colpo d'occhio» / «At a glance» sorts first). A new card wears the app's own colour,
green, where it wore blue; a card placed before that and never configured takes green too, since
its colour was the default and not a choice. The colours are seven, with the family's ochre.
