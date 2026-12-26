# Changelog

All notable changes to Passo are documented here. The format follows
[Keep a Changelog](https://keepachangelog.com/en/1.1.0/); versions follow
[Semantic Versioning](https://semver.org/).

`release.yml` reads the section whose heading matches the tag being pushed (`## [1.0.0]` for
`v1.0.0`) and uses it as the body of the GitHub Release, so a version's entry is written
**before** its tag, and kept to what somebody arriving at that page wants to read.

## [Unreleased]

### Added

- **An automatic copy of your history.** Pick a folder in Settings, under Your data, and Passo
  writes your backup there once a day, while the phone charges. It keeps the last three and one for
  each of the two months before, tells you only if it stops, and needs no new permission. The file
  is not encrypted, and never holds your routes. Off until you turn it on.

### Changed

- **Today, tidier.** Behind your usual pace, it says first how many steps are left and how long a
  walk that is (the widgets too). The date, your streak and the settings stay in place while you
  scroll, the streak opens Insights, and the notes under the numbers are one short line.
- **Quieter lists and bars.** A walk found in your steps takes one line less, in History too, and a
  bar that only fills no longer wears a knob.
- **History reads as Today does.** A day has its distance, calories and active minutes in one row
  under its sentence. With nothing touched, a week or a month says its best day, a year its best
  month.
- **Settings say it shorter.** The privacy promise is one row that opens on the rest, About is three rows,
  the credits have a page of their own, and an arrow, ↗, marks what leaves Passo.
- **The guide opens on its chapters**, each a touch from what it says, in half the words. It now tells of
  intensity, the three notices, reading History, and Your year on foot.

### Fixed

- **The widgets' finishes without bands.** Glass had a greyish stripe a third of the way down, and
  every finish showed faint steps in its shading. The light now runs in one smooth curve and is
  painted at the card's own pixels.
- **No steps lost at a power-off after a silent sensor.** A step sensor that once failed to answer
  Passo was not asked again until the app restarted, so the last minutes before the phone was
  turned off could be lost.
- **Your year on foot, across New Year.** A way begun in one year and finished in the next now
  gives each year the distance walked in it.
- **Outings.** «The rest of the day» follows the day after midnight. The outing editor keeps your
  changes when you turn the phone, and Save touched twice makes one outing. An outing taken back
  after its longest time is not ended again at your next step. An outing's page opened over
  another's is no longer blank.
- **Your step.** «Measure your step» starts afresh each time you open it. The step that learns also
  learns on phones that report steps one by one.
- **First run.** A profile skipped, then gone back to and filled in, is kept.
- **A route saved over a longer file** no longer keeps the old file's end.
- **TalkBack says whether a switch is on.**
- **An outing's route and card.** The map keeps your zoom while the route grows, a gap in the
  satellites' signal is never drawn there and back, and a paused outing's minutes move.
- **A clock set back during an outing** no longer stops its time.
- **A city walk you have finished** says so wherever you open it from.
- **Backups.** An open outing's own signal is kept, and today's steps show at once.
- **History follows the day.** Left on today or this week, it moves on with it; left on an earlier
  page, it stays there.
- **Miles.** A goal of one mile reads «1.00 mi», not «0.99».
- **Outings, small cuts mended.** A label cut short on small phones in Italian, a distance parted from
  its unit, and an empty line on the card of an outing under way.
- **An outing just started comes into view** on a small phone or at a large text size too.
- **A shortcut to an outing you deleted**, still on the home screen, says so when touched.
- **Widget settings.** The preview shows the last seven days when you choose them.
- **The weekly summary** is no longer skipped when you reach your goal just before it comes.
- **A page of the year saved** while you turn the phone is no longer an empty file.
- **Words.** The year's closing line speaks of the days counted, Insights no longer says «0% more»,
  and in Italian the articles before a number («l'80%», «dall'8 dic») and the name of the
  Storico page are right.
- **Android's cloud copy is made only when it can be encrypted.** Without a screen lock there is
  nothing to encrypt it with, and now no copy goes to the cloud: the settings already said it was encrypted.
- **Settings and the guide say that Android's backup may skip a copy while Passo counts**, which is
  most of the time.

## [1.2.0] - 2026-12-09

**Measure a walk, if you ask.** Passo still counts every step on your phone and sends nothing;
now an outing can be measured with GPS and keep its route, every outing has a page of its own, an
outing can have no goal, and your step can be learnt from your walks.

Android 14 (API 34) or newer, with a hardware step counter. Installs over 1.1.0 with everything
kept. Check the download with the `.sha256` file beside the APK, and the signing certificate
against the fingerprint in the [README](https://github.com/fiorenzobrioni/passo#install).

### New

- **An outing measured with GPS, if you ask**: turn on «Measure with GPS» for an outing and its
  distance is measured instead of estimated, with your pace by the kilometre or the mile. Your
  steps and the satellites work together, so a stop, a bus or a tunnel adds nothing. Off by
  default.
- **A page for every outing**: how it went in one sentence, then its numbers; with GPS, its route
  on a map Passo draws itself, each kilometre's pace and the climb. Share the route as an image or
  a GPX file, or delete it and keep the numbers. «Your outings» lists them all, month by month.
- **An outing with no goal**: «Walk», first on the Outings page, counts until you stop it, with a
  mark each kilometre or every ten minutes and the shape of the walk on its card. Forget it, and
  it ends by itself at your last step.
- **Your step, learnt from your outings with GPS**: once a few agree, Passo offers the step they
  measured for every estimate, the days without GPS too. The step you used before is one touch
  away.
- **A finish for the widgets**: *Glow*, *Glass* or *Aurora*, a light drawn from the card's own
  colour, or flat as before.

### Better

- No outing ends a walk unasked: it asks «Still walking?» before its time is up, and an end can
  be taken back for a quarter of an hour.
- Every way in opens where it says: the tile, the widgets and the notifications open Today, the
  outing under way, or the week or the way they speak of.
- Today, History, Insights, Your year on foot and the Outings page, calmer and easier to read;
  city maps you can read at a glance.
- A new icon, two footprints on green, with the notifications, the tile and the shortcuts; four
  outings on a long press of the icon.
- The widgets wear green until you choose another, with ochre as a seventh colour, and keep up
  with their settings.

### Private and light

- Location, only for an outing you start with «Measure with GPS» on: by satellite only, never in
  the background, never for the day's count. Leave the switch off and you are never asked.
- Still no `INTERNET` permission: Passo sends nothing, and cannot. Your routes stay on the phone
  and are never in Android's cloud backup.
- An outing with GPS costs about 1 to 2% of a battery an hour, measured on a phone, and only
  while you walk. The day's distance, History and the ways stay your steps'.

The full development record is in
[docs/CHANGELOG-1.2.0.md](https://github.com/fiorenzobrioni/passo/blob/main/docs/CHANGELOG-1.2.0.md).

## [1.1.0] - 2026-11-02

**Walk somewhere.** Passo still counts every step on your phone and sends nothing; now your steps
can carry you along a long way or through a city, an outing can be a Japanese interval walk, and
your year can be told in pages.

Android 14 (API 34) or newer, with a hardware step counter. Installs over 1.0.0 with everything
kept. Check the download with the `.sha256` file beside the APK, and the signing certificate
against the fingerprint in the [README](https://github.com/fiorenzobrioni/passo#install).

### New

- **Ways**: ten long ways on five continents, from the Via Francigena to the Kumano Kodō and
  Kilimanjaro, walked from home with the distance of your days: stage by stage, a stamp for each,
  a notification at each, and the foot of Today saying how far the day carried you. No location.
- **City walks**: forty walks through as many cities, from Milan to Tokyo and Cairo, walked where
  you are in one outing or a few; each place told as your steps reach it, with a vibration and, if
  you like, a line in your headphones.
- **The Japanese interval walk**: 3 slow minutes and 3 fast ones, five sets or more, each change
  felt in your pocket; at the end, each fast interval against its pace.
- **Your year on foot**: a year told in pages, from Insights or History at any time, and in
  December on Today; share a page as an image if you like.
- **At a glance can show your week**: the last 7 days against the goal under the count.

### Better

- Goal notifications alert every day, and go by themselves at midnight; the evening reminder
  goes once you walk it, and never comes during an outing.
- An outing left running no longer keeps the phone awake; the phone does less at each unlock.
- Steps handed over in clumps land in the minutes they were walked in; nothing on the widgets is
  cut; removing a widget no longer closes Passo.
- Insights' streak card says since when; the interval walk has a mark of its own.

### Private and light

- Still no `INTERNET` permission, and no new permission of any kind.
- The ways, the cities and your year are computed on the phone, from your own steps.

The full development record is in
[docs/CHANGELOG-1.1.0.md](https://github.com/fiorenzobrioni/passo/blob/main/docs/CHANGELOG-1.1.0.md).

## [1.0.0] - 2026-10-01

**The first release.** Passo counts every step with the phone's own step counter, even if you
never open it, and keeps everything on the phone. No account, no ads, no tracking, and no
permission to use the internet at all.

Android 14 (API 34) or newer, with a hardware step counter. Check the download with the
`.sha256` file beside the APK, and the signing certificate against the fingerprint in the
[README](https://github.com/fiorenzobrioni/passo#install).

### What is in it

- **Today**: your steps against the goal, where a usual day stands by now, and one sentence on
  the day.
- **Your day**: a chart you read with a finger, plus distance, calories, active and brisk
  minutes, cadence. All estimates, and they say so.
- **History**: a day, week, month or year at a time, and a calendar of how close each day came.
- **Walks, found for you** in the steps already counted.
- **Outings**: a walk or run with a goal, with vibrations or a voice at the milestones.
- **Insights**: your streak, your records and your averages.
- **Measure your step**: walk a distance you know, no GPS.
- **Two widgets** and a **Quick Settings tile**.
- **Notifications**, each optional: goal reached, an evening reminder, a weekly summary.
- **Your data**: a backup to a file, CSV for spreadsheets, an import that never deletes.
- **The guide**, light and dark themes, two palettes, three typefaces.
- **For every reader**: TalkBack, text up to twice its size, foldables.
- **English and Italian**, through the system per-app language picker.

### Private and light

- No `INTERNET` permission: Passo cannot send anything.
- No Health Connect, Google Fit or Play services: the step counter is the only source.
- No timers with the screen off; about 1% of a day's battery.

The full development record is in
[docs/CHANGELOG-1.0.0.md](https://github.com/fiorenzobrioni/passo/blob/main/docs/CHANGELOG-1.0.0.md).
