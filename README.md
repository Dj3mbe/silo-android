# BK app config

The BK app reads `bk-config.json` once each time it opens. Nothing here is part of the app's code.

- `support_url`: where the Help QR code (TV) and Get help (phone) point. Must start with `https://`.
- `announcement`: `null` shows nothing. To show a message, replace `null` with:

```json
{
  "id": "xmas-2026",
  "text": "Merry Christmas from BK",
  "icon": "tree",
  "from": "2026-12-25",
  "to": "2026-12-25",
  "seconds": 60,
  "repeat": "once"
}
```

- `id`: any unique name. A new id counts as a new message.
- `text`: one short line, up to about 55 characters.
- `icon`: `tree`, `gift`, `maintenance`, `info` or `none`.
- `from` / `to`: dates (year-month-day) in each viewer's own calendar, both included.
- `seconds`: how long it shows, 5 to 600.
- `repeat`: `once` (first launch only on each device) or `every_launch`.

- `whats_new`: notes shown once after an update, keyed by release name. Leave it out, or use `{}`, for none:

```json
"whats_new": {
  "BK Dec 10 v1": [
    "New Help page in Settings. Scan the code to reach us on Discord.",
    "Live AI subtitles now follow your subtitle size and style."
  ]
}
```

  The key must match the GitHub release name exactly. Up to 12 lines, about 120 characters each; 7 or more show as two pages (builds before BK Dec 24 v2 show the first 6). Each device shows the note for the release it updates to, once. A new install shows nothing. Add the note before unticking the release.

The file can take a few minutes to update for everyone after an edit.
