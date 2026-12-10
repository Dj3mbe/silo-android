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

The file can take a few minutes to update for everyone after an edit.
