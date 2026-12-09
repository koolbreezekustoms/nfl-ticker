# NFL Ticker for Android — setup guide

One app for **Android phones, tablets and Google TV**. Live scores, standings, injuries, fantasy and highlights for any team, with a field graphic during games.

It adds two icons:

- **NFL Ticker**: one tap opens the full-screen scoreboard.
- **Ticker Banner**: one tap turns on a thin scrolling banner that floats over every app (YouTube, Netflix, games). Tap it again to turn it off.

You build the app **once** (Part 1). After that, you and your friends just tap a download link.

---

## Part 1: Build the app once (about 10 minutes, free, on any computer)

GitHub turns this folder into the app file for you. Nothing gets installed on your computer.

1. Go to **github.com** and create a free account (skip this if you have one).
2. Click **+** (top right), then **New repository**. Name it `nfl-ticker`, choose **Public**, and click **Create repository**.
   - Public lets phones download the app without signing in. Nothing personal is in these files.
3. On the new page, click **uploading an existing file**.
4. Open the unzipped `NFL Ticker Share App - Android` folder, select **everything inside it** (including the `.github` folder), drag it onto the page, and click **Commit changes**.
   - If you can't see `.github`, turn on hidden items in File Explorer: **View → Show → Hidden items**.
5. Click the **Actions** tab. If it asks, enable workflows. **Build NFL Ticker app** runs for about 4 minutes. A green check means it's done.
6. Your app's download link is now:

   **`https://github.com/koolbreezekustoms/nfl-ticker/releases/latest/download/nfl-ticker.apk`**

   Put your GitHub name in it. **This link is what you send to friends.**

If the build shows a red X, open it, copy the error text, and send it to Claude.

---

## Part 2: Install on an Android phone or tablet (about 2 minutes)

1. Open the download link on the phone (text it to yourself).
2. Chrome downloads `nfl-ticker.apk`. Tap **Open**.
3. If it says installing from this source isn't allowed, tap **Settings**, turn on **Allow from this source**, and go back.
4. Tap **Install**. If Play Protect warns about an unknown app, tap **More details → Install anyway**. It warns because the app isn't from the Play Store.
5. Tap the **NFL Ticker** icon, pick your team, and the scoreboard opens. From then on it's one tap.
6. For the floating banner, tap the **Ticker Banner** icon. The first time, it asks you to allow **Display over other apps**: switch it on and go back. The banner starts. Tap the icon again to turn it off, or use **Turn off** in the notification.

Settings (team, banner position and height) are under the **⚙** button in the corner of the scoreboard.

---

## Part 3: Install on a Google TV (about 10 minutes)

Works on Google TV Streamer, Chromecast with Google TV, onn 4K boxes and other Android TV devices. It doesn't work on TVs running VIDAA, Roku or Tizen.

1. **Turn on developer mode:** Settings → System → About → select **Android TV OS build** 7 times.
2. Install **Downloader** (by AFTVnews) from the Google TV app store.
3. Settings → Apps → Security & restrictions → **Unknown sources** → turn on **Downloader**.
4. Open Downloader, type your download link, and select **Go**, then **Install**.
5. Open **NFL Ticker**, pick your team, and the scoreboard opens.
6. Open **Ticker Banner** for the banner over your shows. If the "draw over other apps" switch doesn't appear, do the computer step below once.

### Computer step (only if the TV hides the overlay switch)

1. On the TV: Settings → System → **Developer options** → turn on **USB debugging**. Note the TV's IP address under Settings → Network & Internet (it looks like `192.168.1.42`).
2. On a Windows computer, download **Android SDK Platform-Tools** for Windows from developer.android.com and unzip it.
3. Open the `platform-tools` folder, type `powershell` in the address bar, and press Enter.
4. Run these, using your TV's address:

   ```
   .\adb connect 192.168.1.42
   .\adb shell appops set app.scoreticker SYSTEM_ALERT_WINDOW allow
   ```

   Choose **Always allow** on the TV the first time, then run the first line again.

---

## Updating later

When Claude sends you a new version, upload the changed files to the same GitHub project. It rebuilds by itself, and the **same download link** gets the new version.

Each GitHub build is signed with a fresh key, so Android won't install a new build over the old one. **Uninstall the old NFL Ticker first, then install the new one** and pick your team again. Nobody else can push a fake "update" onto your phone, because no one holds that key.

## Safety notes

- The app only talks to ESPN and Sleeper for scores, ESPN for team logos, and Google Fonts. It has no ads, no account and no tracking, and it never reads your files, contacts or messages.
- "Display over other apps" is used only to draw the banner. The banner can't be tapped, so it can't catch your taps or typing in other apps.
- Android warns because the app isn't from the Play Store. Only install from **your own** GitHub link.
