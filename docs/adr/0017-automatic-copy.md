# ADR 0017: The automatic copy, in a folder the reader picks

- Status: accepted (owner, 26 Dec 2026)
- Date: 2026-12-26
- Amends: ADR 0007 (what Passo relies on beside Android's backup), ADR 0011 (a second way the
  backup file is written)

## Context

The step history is the one thing a new phone cannot rebuild. Android's backup may never take it:
it passes over an app with a foreground service, and Passo's runs all day (ADR 0007). The export
(ADR 0011) is dependable and has to be remembered. A reader who loses the phone, and did neither,
loses the history. The owner asked for the automatic copy Saldo has, on Passo's own rules:
battery first, no permission more, nothing sent.

## Decisions

1. **The same file as the export**, `BackupCodec`'s JSON, written in a folder picked once with the
   system's picker (the Storage Access Framework): no storage permission, and Passo still sends
   nothing. A folder that belongs to a sync app is that app's to send. Any copy comes back through
   «Import a backup», which merges and never deletes. Off until the reader turns it on.
2. **Never the routes.** ADR 0016, decision 9: a file with places in it is asked for each time,
   and a copy nobody looks at is not the place to change that. The row says so to a reader who has
   routes.
3. **One job a day, only while the phone charges** (WorkManager, periodic, `requiresCharging`, no
   network asked for). It costs the battery nothing, needs no alarm and no wake lock of Passo's
   own, and is queued only while the copy is on. It is the only periodic job Passo has: the rule
   of PLANNING.md §9.3 is about tracking, which a worker cannot do. WorkManager is the library
   Glance already brings, with the permissions already on the allowlist. Rejected: the tracking
   service at midnight, which would add to its work with the screen off; the app being opened,
   which a pedometer's reader may not do for weeks.
4. **Nothing new to say, nothing written**: the copy's content has a fingerprint, without when it
   was written and without the diagnostics log. The folder is looked at every day all the same.
5. **A good copy is never put at risk.** Each is a new file, read back to the byte; one that is
   not whole is deleted, and only then are the older ones thinned out. Passo deletes only files
   this installation wrote, by their address: a new phone pointed at the old one's folder leaves
   the old copies alone.
6. **Three days and three months**: the newest of each of the last three days with a copy, and of
   each of the last three months, five files at the most. Every copy holds the whole history, a
   few MB a year, so more would weigh and say nothing more; the months are for a mistake seen late.
7. **Not encrypted**, as the export is not, and said on the row before it is turned on. A
   passphrase would need one kept on the phone, one asked for by the import, and a history lost
   with it; the file holds steps, outings, height and weight, and no place.
8. **It speaks only when it stops**: a folder that is gone at once, a copy not taken after three
   days, then again only after thirty, on a quiet channel made the day it is needed. Settings say
   it for as long as it stands, over the rows, with the folder's picker. A copy that worked is a
   line in Settings, never a notification.
9. **Its state is this phone's** (`auto_backup`, a DataStore file of its own): the folder's
   permission does not travel, so neither the reader's file nor Android's backup carries it.

## Consequences

- A folder on the phone's own storage outlives a mistake or an uninstall and not the phone: the
  folder's row says it. Not every cloud app offers its folders to the picker, and that is not
  Passo's to change; a folder a sync app watches does the same.
- A copy is as late as the last time the phone charged.
- The history is encoded in memory, as the export is: some tens of MB after many years.
- After an uninstall the copies stay and the list of them does not: a new installation starts its
  own, and the old files are the reader's to delete.
