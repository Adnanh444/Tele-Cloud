# Changelog

## 1.3.9

**Reinstalling the app no longer uploads the whole phone a second time**

* Cause: the app's index of the cloud lives in its own database, and uninstalling deletes it. On a
  fresh install the index is empty while the channel still holds everything, so the first backup
  looked at the phone, recognised nothing, and queued **every file as new** — a second copy of the
  whole device in Telegram.
* Now the backup checks the index first: if it is empty while a drive is already set up, the index is
  rebuilt from the channel **before** the phone is scanned. Home shows "Rebuilding" while that runs,
  and only files the channel does not already hold are queued.
* This covers every way a backup starts — the hourly sweep, the media-trigger burst, instant backup
  and a manual run — because they all enter through the same call.

## 1.3.8

**Why uploads sat there doing nothing, and why an uploaded file could still be listed**

* **The queue now really is ordered by direction.** 1.3.5 only reordered one query; the queue is
  claimed through a different one (`nextQueuedOf`), which still had no direction in its sort. That
  is now fixed in both, so `DOWNLOAD → RESTORE → BACKUP → UPLOAD` is what actually runs.
* **Transfers says why nothing is moving** instead of sitting silent. One line above the list when
  every queued row is waiting:
  * "the queue is paused"
  * "there is no connection"
  * "waiting for Wi-Fi — mobile data is not allowed"
  * "backups wait for the charger"
  These are the four silent stops in the code; all of them looked identical to the user.
* Usual culprits these expose: **Settings → mobile data allowed** switched off (then no transfer runs
  at all on mobile data), and **"Only while charging" / "Only on Wi-Fi"** holding every backup.
* **A queued upload whose file is already in the cloud is closed, not sent again.** If the reply
  arrived but the row was never closed (process killed, worker cancelled, OEM freeze), the file was
  already stored while the row stayed queued — it looked stuck and would have been uploaded twice.
  Such a row is now marked completed instead.

## 1.3.7

**Build fix**

* The "Downloading" and "Uploading" section titles were resolved inside a `LazyListScope` call,
  which is not a composable context, so the build stopped with "@Composable invocations can only
  happen from the context of a @Composable function". The two titles are now resolved once, beside
  the other section titles.

## 1.3.6

**Build fix**

* `FileRepositoryImpl` used `SafeLog` and a `TAG` it never imported or declared, so the build stopped
  with "Unresolved reference 'SafeLog'". Both are now in place.
* The copy check that 1.3.4 added also ran on the caller's thread, which is the main thread when a
  preview opens: on a full library that is thousands of file lookups on the UI thread. It now runs
  on the IO dispatcher, and a failure inside it can no longer surface as a crash.

## 1.3.5

**A download no longer waits behind an upload**

* The queue is now ordered by direction: **DOWNLOAD, then RESTORE, then BACKUP, then UPLOAD**. A
  download asked for during a running backup is served as soon as any slot frees, instead of sitting
  behind thousands of uploads.
* **Transfers shows them separately**: a "Downloading" section and an "Uploading" section, each with
  its own count, instead of one mixed Active list.
* **"All folders" switch fixed.** Ticking folders one call at a time lost most of them: each call read
  the same snapshot and wrote the whole set back, so the last one won. It is now a single write.
* A file downloaded from the cloud is **not uploaded again**: its own row already carries the device
  path, and the backup scan skips any path it already owns, with a name + size + SHA-256 match as a
  second net for copies that were saved under a different name.

## 1.3.4

**Download now appears on its own after a photo is deleted from the phone**

* Cause: the app trusted its own database. A row says "this file has a copy on the phone"; when the
  photo is deleted from the phone's gallery, nothing tells the app, so the row kept the dead path and
  the preview still believed the copy was there — Download stayed hidden. "Free up space" only seemed
  to fix it because that was the one action that looked at the phone.
* Now the copies the database believes in are checked against the phone when a preview opens, when the
  gallery is refreshed and when Storage is opened, and the ones that are gone are forgotten
  (at most once every 20 seconds). Download then shows itself.

## 1.3.3

**Counts you can check, folder by folder**

* **"In the cloud, by kind"** under Settings, Storage: photos, videos, audio, documents and other,
  each with its file count and its size, and the total number of files. This is the cloud side on its
  own, so photos and videos no longer have to be worked out from one combined number.
* **Every backup folder now says how much of it is uploaded**: "1,108 uploaded · 96 missing", next to
  the folder's own photo and video counts. The missing ones are therefore named by folder instead of
  only as a total.
* The uploaded figure counts the upload records written for that folder in the active channel, so it
  does not include files uploaded from a different phone.

## 1.3.2

* **Backup folders: only what the phone actually has.** The fixed DCIM / Pictures / Movies rows are
  gone; the list is the detected folders, each with its own photo and video counts.
* **One "All folders" switch** at the top of that list turns every detected folder on or off at once.
* **A tick in the top-right corner of a thumbnail** means the picture is in the channel. Nothing is
  drawn when it is not, so the tick is the whole signal — larger and darker than the old faint mark.

## 1.3.1

* **No double upload when folder choices overlap.** The list of photos was collected before anything
  was uploaded, so picking `DCIM` and also `DCIM/Camera` put the same photo in the queue twice — one
  photo, two uploads, an inflated count. Only the outermost folder is used now, and each file path is
  remembered once as a second guard.
* **Hidden folders inside a selected folder are skipped too.** The earlier fix only filtered the folder
  list; walking `DCIM` still descended into dot-folders, caches and anything marked `.nomedia`.
  `Android/data` and `Android/obb` are skipped as well.

## 1.3.0

**People is gone, and deleting now works the way Google Photos does**

* **People removed completely** — screen, scan job, its three tables (database 24 drops them) and the
  two face models (5.3 MB) that shipped inside the APK.
* **Delete is one button.** No three-way question any more: the cloud copy goes to **Trash for 60 days**
  and the phone copy goes to **the phone's own Trash** (Android 11+ shows its confirmation), so it can
  be recovered from the gallery's Recycle bin too. Files Android does not index have no Trash to go to,
  so those are removed from the device — the cloud copy is still in Trash.
* **Trash retention is 60 days by default**, with 60 added to the picker.
* **Hidden folders are no longer backed up** — dot-folders, `Android/data`, `Android/obb` and caches.
  Those are the files a gallery never shows, and uploading them is how a library grew to hold more
  pictures than the phone has.
* **Lighter:** the face models (5.3 MB) plus `media3-exoplayer-hls` and `media3-session` are gone, and
  the cache ceiling drops from 1024 MB to 256 MB.

## 1.2.9

* Settings, Storage: the two numbers now name themselves — "On this phone" and "In the app (everything
  ever uploaded)" — and the line under them states which side holds more, so a gap of a few thousand
  reads as what it is instead of looking like a counting bug.

## 1.2.8

**Counts now mean one thing each**

* The number next to a channel was Telegram's own document count, which is not the app's file count:
  it leaves out photos and videos sent as media, and it includes everything ever uploaded to that
  chat, from any phone. That is why a phone with 5 000 pictures could show 8 000. Until the app has
  counted a channel itself, it now says "not counted yet" instead of showing that number.
* Every count in the app is now the same rule: everything that is not in the Trash. The storage
  breakdown used to leave out hidden and archived files while the file count did not, so the two
  numbers disagreed.
* Settings, Storage: **"This phone and this app"** shows the phone's own photo and video counts next to
  the app's, and tapping it counts the phone again. Two numbers side by side, so a gap can be seen
  instead of guessed at.

## 1.2.7

**Why groups came out random, and what changed**

* Earlier groups were decided one photo at a time while the scan ran: each new face joined the group
  whose average it was close enough to, or opened a new one. One wrong join moved that group's average
  towards the wrong face and pulled more faces in after it. That is why groups looked random.
* They also joined at 0.72, a number measured on *copies of one photograph*. On real photographs the
  right number does not exist at all for the old pipeline: photos of one person scored 0.46 on average
  and strangers up to 0.72, so every decision was a coin toss. The old pipeline is gone.
* Faces are now lined up on the eyes first (BlazeFace reports them, they were being ignored). Measured
  on four people, twenty-four different photographs: same person **0.68** on average, strangers **0.00**,
  worst stranger pair **0.40**.
* Grouping now happens once, over the whole set, and is repeated until it settles: **assign at 0.45,
  merge groups at 0.50**. On that set it produced seven groups for four people, none mixed. A hard
  person can still be split into two groups, which is the safe direction to be wrong in.
* Database 23 drops the old faces, so the next scan rebuilds everything with the new pipeline.
* A rebuild button (two arrows, top right of People) re-sorts the faces already on the phone in
  seconds without reading any photo again.

## 1.2.6

**Why People grouped nothing, and the fix**

* The detector's boxes were wrong twice over, which is why every crop was a nose and a chin and no two
  faces ever matched. Measured against MediaPipe's own boxes on six photographs:
  * the regressors were being multiplied by the anchor size; they are already the box in input pixels,
    so every box came out a third to a half of the real face;
  * the photo was stretched to a square. On a 4:3 picture that made a box 35 % too wide and pushed it
    off the face. It is now letterboxed, and the boxes match the reference within a few pixels.
* With the pipeline corrected the measured separation is: same face under brightness, rotation, scale
  and 4:3 crops **0.80–1.00**, two different people **0.23–0.66**. The 0.72 threshold sits in the gap.
* No charger, no battery condition: a scan starts when he taps it.
* People can be **renamed** (pencil in a person's screen); new groups are named "Person 1", "Person 2".
* Faces are smaller: four across, 60 dp, with the name and the photo count underneath.
* The faces stored by the broken build are thrown away on upgrade (database 22), so the next scan
  starts clean instead of inheriting groups that never matched.
* A scan of a large library is no longer cut short: one run is capped by the system, so the worker
  hands itself back until the last photo is looked at. The progress bar now counts only photos that
  actually exist on the phone, which is what the scan can read.
* A strip of small round faces (52 dp, one line, scrolls sideways) sits at the top of Gallery; the first
  circle opens the full list.

## 1.2.5

* The person icon in Gallery did nothing when tapped: the Gallery destination was never given the
  callback, so the button called an empty default. It now opens People, from Gallery and from inside
  an album too.

## 1.2.4

* Build fix for the face reader: the TensorFlow Lite runtime here has no `getOutputDetails`, so the two
  detector outputs are told apart by their tensor shape instead of by name, and the companion
  constants are declared before the anchors that read them.

## 1.2.3

**People — face groups, on the device**

* Two models ship inside the APK: BlazeFace (225 KB, Apache-2.0) finds the face, MobileFaceNet
  (5.0 MB, MIT) turns it into 192 numbers. No network, no Play Services, works in airplane mode.
* A photo is grouped with a person when the cosine similarity to that person's mean face is 0.72 or
  more. Before this code was written the same pipeline was measured outside the app: the same portrait
  under brightness and scale jitter scored 0.968, two different people 0.54–0.57.
* The scan is resumable, runs only while charging, and marks each photo as looked at, so an interrupted
  run continues where it stopped.
* Gallery → the person icon opens **People**: round thumbnails, one per person, with their photo count.
  Open one to see every photo of them, **delete them all** (through the normal Trash rules) and the
  round picture disappears once the group is empty. The portrait button sets the best face as the
  thumbnail.
* Deleting a photo drops its face with it, so groups never point at something that is gone.
* New tables, database 21, with a migration; nothing is rebuilt from scratch.

## 1.2.2

* **Find duplicate files** — Settings → Storage. Scans the index for files that were uploaded twice
  (same name, same size), keeps one copy — the one already on the phone, otherwise the oldest — and
  deletes the extras from Telegram and the index in one confirmed step. This is also what makes the
  file count honest again after an index rebuild.
* Everything from 1.2.1 and 1.2.0 stays in.

## 1.2.1

* **Delete rewritten as one path, and it now reports what it did.** "Both" and "Phone only" did
  nothing because the phone-side delete was gated on the file being marked `BACKED_UP`, which after an
  index rebuild is often not the case even though the copy is in the channel. The gate is gone; the
  only rule left is the one that matters: a file whose only copy is on the phone is never deleted from
  the phone and never trashed, and the app tells you how many it left alone.
  The result is a plain message — *Moved 5 to Trash, removed 5 phone copies* — instead of silence.
* **A quiet backed-up mark on every thumbnail** whose copy is already in the channel.

## 1.2.0

This is 1.1.9 plus the background backup work, so install this one instead of 1.1.9.

**Background backup**

* **The CPU is held awake while uploading.** WorkManager only keeps the device awake while it lets
  the worker run; a screen-off phone could still have the CPU pulled away mid-upload. The transfer
  worker now holds a partial wake lock for the duration, with a three hour cap so nothing can stick.
* **No more silent ten-minute cut.** Uploads need a foreground slot; if the system refuses one the
  worker used to run blind and get stopped. It now falls back to an untyped foreground service and,
  if that also fails, retries later instead of half-uploading a file.
* **A queue watchdog every fifteen minutes.** A queued row only moves when something kicks the queue.
  If that single kick was ever lost — process killed between enqueue and run, an aggressive OEM
  freeze, expedited quota used up — the queue would sit still until the app was opened. The watchdog
  checks for queued rows and kicks again, so a stuck queue repairs itself.

**Everything from 1.1.9 stays**

* Delete asks Both / Cloud only / Phone only, always through Trash.
* Share works for files that exist only in the cloud.
* Failed rows from deleted files are cleaned up when Home opens; **Clear failed** clears the rest.
* Permanent upload errors are abandoned instead of retried.
* Favourite sync with the phone gallery.

## 1.1.9

* **Delete now asks which copy goes.** Select files, tap Delete, and choose **Both**, **Cloud only**
  or **Phone only**. Cloud deletions always land in Trash (30 days, or until the trash is emptied),
  never a permanent delete. A removed phone copy is never the last copy: the Telegram copy stays put,
  so it can be downloaded again. **Cloud only** also records the file as excluded, because otherwise
  the next scan would see it on the phone and upload it straight back.
* **Share works for files that exist only in the cloud.** Tapping Share on a file that is not on the
  phone downloads it first, then opens the share sheet. The download stays as an ordinary local copy.
* **Failed uploads stop retrying forever.** A queue row with no file, no index entry or no local path
  can never succeed, so it is abandoned instead of being retried. This is what left rows failing
  again and again after an index rebuild.
* **Leftovers from deleted files are cleaned up automatically.** A file deleted from the phone left a
  FAILED record behind, and nothing ever cleared it — Home kept showing "7 failed" and offered to back
  up files that no longer exist. Opening Home now repairs that list: rows whose copy is in the channel
  are marked backed up, rows that were never uploaded are dropped, and the queue rows that belong to
  them go with them. No button to press.
* **Clear failed** in the Transfers menu drops the remaining failed rows in one tap. Files untouched.
* **The main buttons are visible instead of buried in the ⋮ menu.** Files and the gallery both show
  Select all, Share and Delete in the selection bar; move, copy, rename and the rest stay in ⋮.

## 1.0.14 — a stuck queue clears itself

* **Fixed the one-item-stuck-in-the-queue bug.** If the app was killed in the middle of an upload, the
  transfer stayed marked as running. The queue can never claim a running item again, but it still
  counted as active — so one row sat in the list forever and everything behind it looked stuck.
  Stale running rows (progress not moving for 15 minutes) are now put back in the queue when the
  queue starts and when the Transfers screen is opened.
* **A file deleted from the phone no longer blocks anything.** If the source file is gone, the
  transfer is now abandoned immediately (marked cancelled, with the reason kept) instead of being
  retried several times and failing again.
* **The crash dialog is gone** at the user's request. Nothing interrupts startup any more.
* **Favourites now talk to the phone's gallery.** Starring a photo or video in the app sets the
  device's own favourite flag (`IS_FAVORITE`, Android 11+), so it shows as favourite in the system
  gallery too. Settings → Storage → *Import favourites from the phone gallery* pulls the other way:
  photos the gallery already marks as favourite get starred here.

## 1.0.13 — clean up Google Takeout leftovers

* **New: Settings → Backup → "Clean up Google Takeout sidecars".** A Takeout export writes a small
  `.supplemental-metadata.json` next to every photo; with the "Other" file type enabled those were
  backed up too, one extra message per photo. The new row counts them, then deletes them from the
  index and from Telegram in bulk. Photos and videos are never touched.
* Turning a file type off stops new uploads but cannot cancel what is already queued — the cleanup
  row handles that backlog as well, because it cancels each queued transfer before deleting.

## 1.0.12 — your app, your name

* **About screen no longer credits or links the upstream project.** The "Upstream project" row is
  gone, and the licence line now reads simply "Apache License 2.0". Legal attribution is kept in the
  `NOTICE` file, where the licence requires it.
* README rewritten as a user guide with screenshots, install steps, restore instructions,
  troubleshooting and a table of where data lives.
* Changelog now describes every release a user can actually install.

## 1.0.11 — the app opens again

* **Fixed a launch crash that made 1.0.8 and 1.0.9 unusable on upgraded installs.** 1.0.8 removed
  four database tables without increasing the database version, so Room refused to open the file
  ("cannot verify the data integrity"). The database is now version 20 with a real migration from
  19; the index, settings and login survive the update.
* Crash reporting: an uncaught exception is written to `files/crash/last.txt` and to
  `Downloads/MemoraCloud/memora-crash.txt`, and shown in a dialog on the next start.
* If a future release ever ships a schema change without a migration again, the app resets its
  index once instead of becoming permanently unable to start.

## 1.0.8 — restore, and much less

* **Restore from Telegram** (Settings → Account): choose a scope, see how many files that is and how
  many are missing from this device, then queue the download. Skips files already on the device by
  default. Restored files go to `Downloads/MemoraCloud`.
* Removed the on-device photo tagging and face grouping experiments, their tables, model and
  dependencies.
* Removed text/tag search; search is by file name.
* Update checker no longer fails with HTTP 403: it reads the release metadata from the release page
  instead of the rate-limited API.
* English-only build: unused translations removed.

## 1.0.0 — Part 1

Identity and delivery groundwork, no new end-user features.

* Rebranded to **Memora Cloud** (developer Adnan): launcher label in all shipped locales, About
  screen, notification strings, default download folder, channel titles and cloud markers.
* New application id and Kotlin package: `com.adnan.memoracloud`.
* New launcher icon set (adaptive foreground, monochrome, round, notification glyph) at 5 densities.
* Database and Room schema directory renamed to `MemoraCloudDatabase` / `memoracloud.db`
  (all 17 schema versions and migration tests kept).
* Version reset to 1.0.0 (versionCode 1); CI can override both.
* Update checker now targets `github.com/Adnanh444/Tele-Cloud`.
* Android-only GitHub Actions: `Build` (debug artifact) and `Release` (signed APK, signature
  verification, `SHA256SUMS.txt`, `update.json`, GitHub Release).
* One-time helpers: `Import source archive` (upload the ZIP from a phone) and
  `Generate signing keystore`.
* Removed upstream desktop/website CI jobs, upstream screenshots and issue templates.
* Docs: architecture audit, feature status, mobile setup, signing and release guide, NOTICE.

Inherited from TeleDrive 1.5.0: Telegram-backed storage and channel management, cloud manifest and
index snapshot recovery, SHA-256 duplicate protection, WorkManager backup with resume/retry,
folder selection, Wi-Fi/charging/mobile-data rules, gallery and file browser with streaming preview,
trash, encryption, biometric app lock and proxy support.
