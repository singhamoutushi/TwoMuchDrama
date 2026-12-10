# Changes (poster and catalogue fixes)

1. **Home posters stayed blank.** The Home page uses the watchlist loaded at login. The catalogue download adds
   poster links to your tracked titles in MySQL, but the app never re-read them. `DashboardFrame` now reloads the
   watchlist when a download finishes, so posters appear without logging out.
2. **Posters failed for good after one error.** `PosterStore` now retries a failed online poster after 2 minutes.
   `HttpUtil.getBytes` retries up to 3 times on throttling (HTTP 429), server errors and network errors.
3. **Failures were invisible.** New `util/AppLog.java` writes problems to `logs/catalog.log`. The Discover banner now
   shows the real reason when a download pauses.
4. **Connection check at start-up.** If api.tvmaze.com or en.wikipedia.org cannot be reached, a message says which one
   and why.

Files changed: `DashboardFrame`, `CatalogSyncService`, `PosterStore`, `HttpUtil`; new: `AppLog`.

## Built-in 2000–2026 catalogue

- Added 1,474 K-Dramas and K-Movies (2000–2026) in `src/main/resources/catalog/korean_titles.tsv`, each with a poster link, plus `database/korean_titles_2000_2026.sql`.
- New `BuiltInCatalog` installs the list on start-up (existing databases included) and fills in missing posters, Korean titles and episode counts for the original sample titles.
- New `PosterResolver` turns the TVMaze and Wikipedia poster links into images. Any title without a stored link, including titles you add yourself, gets one automatically.
- When the online sync matches a built-in title, it replaces the poster link with the direct image URL and loads the synopsis.
- Removed all comments from the Java, SQL, XML and properties files.
