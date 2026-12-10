# TwoMuchDrama 🎬

> *Too many dramas, never enough time.*

TwoMuchDrama is a desktop app for tracking **Korean dramas (K-Dramas)** and **Korean movies (K-Movies)**. It is written in **Java Swing** and stores its data in **MySQL** through **JDBC**. Think MyDramaList meets Letterboxd, with a dark burgundy theme.

It was built as a university Object-Oriented Programming project. The code uses inheritance, abstraction, polymorphism, encapsulation and composition where they fit naturally. The source code is kept free of comments.

---

## Features

| Area | What you can do |
|---|---|
| **Accounts** | Register (full name, username, email, password + confirmation) and log in with your username *or* email. Passwords are hashed with salted PBKDF2. You can log out and edit your profile or password. Every user's data is kept separate. |
| **Home dashboard** | See a welcome banner and counts for Currently Watching, Completed, Plan to Watch, On Hold and Dropped, plus total K-Dramas, K-Movies and Favorites. The page also shows Continue Watching, Recently Added and Favorite Titles, and has a Quick Add button. |
| **Watchlist** | Status tabs with live counts, search, a K-Drama/K-Movie filter, and sorting by title, release year, personal rating or date added. Add, edit, delete, change status, track episodes (+1/−1) and toggle favorites. Supports right-click menus and CSV export. Duplicate titles are blocked for each user. |
| **Add / Edit content** | Fields: Title, Korean Title, English Title, Type, Genre, Release Year, Episodes (dramas) / Runtime (movies), Episodes Watched, Status, Rating, Description and Poster image. The poster preview updates as you type. Every field is validated. |
| **Episode tracking** | Shows progress like `7/16 Episodes`, with a progress bar, percentage and episodes remaining. You can set or step through episodes. When the last episode is watched, the app offers to mark the drama **Completed**. Tracking is turned off for movies. |
| **Content details** | Poster, Korean and English titles, metadata and synopsis. Buttons for all five statuses, Add to Favorites, Edit and Delete, plus episode tracking, rating and review. |
| **Ratings & reviews** | Rate titles 1–10 by clicking stars. Write, edit and delete reviews. A page lists all your reviews and ranks your highest-rated titles. |
| **Favorites** | A separate collection, split into K-Dramas and K-Movies. |
| **Discover** | Browse **every K-Drama and K-Movie** with real posters, in a streaming-site style grid. Search, filter by type or genre, sort by popularity, year or title, and add any title with one click. |
| **Statistics** | Every number comes from live SQL queries: totals, dramas completed, movies watched, episodes watched, average rating, favorite genre, highest-rated drama and movie, completion rate and estimated watch time. Includes a donut chart and bar chart drawn with Graphics2D. |
| **What Should I Watch?** | Picks a random title from your Plan to Watch list with a short shuffle animation. One click moves it to *Currently Watching*. |

---

## Every K-Drama and K-Movie, with posters

The first time you sign in, TwoMuchDrama downloads the full catalogue in the background, while you keep using the app:

| What | Where it comes from | How |
|---|---|---|
| **K-Dramas** | [TVMaze](https://www.tvmaze.com/api), a free TV database | The app scans TVMaze's whole show index and keeps every Korean-language scripted series: its title, year, genres, synopsis, popularity and poster. |
| **K-Movies** | [Wikipedia](https://en.wikipedia.org/wiki/Category:Korean-language_films_by_decade) | The app walks Wikipedia's Korean film categories and fetches each film's poster, year, genre and page views (used for popularity). |
| **Episodes, runtime, Korean title** | the same two sources | These are downloaded the first time you open or add a title. |

- **No account or API key is needed.** Both sources are free public APIs.
- **The first download takes about 3–5 minutes.** A progress bar on the **Discover** page shows how far it has got. New titles appear when each part finishes.
- **Posters are cached** in the `posters/cache/` folder after their first download, so they load instantly afterwards.
- **It updates itself** once a week. You can also press **Update catalogue** on the Discover page.
- **It works offline.** If there is no internet, the download pauses and continues automatically next time. The app still works with the 1,474 built-in titles, which show generated posters until the real ones arrive.
- To turn the download off, set `catalog.autoSync=false` in `db.properties`.

Poster images belong to their studios and broadcasters. The app shows them the same way a browser would, by downloading them from TVMaze and Wikipedia on your computer. They are not included in the project files.

---

## Built-in catalogue: 1,474 titles from 2000–2026, each with a poster link

The app ships with **901 K-Dramas and 573 K-Movies** released between 2000 and 2026, stored in
`src/main/resources/catalog/korean_titles.tsv` (type, title, Korean title, year, genre, episodes or runtime, poster link).
They are added to the database automatically on start-up, without duplicating titles you already have.
The same list is also available as plain SQL in `database/korean_titles_2000_2026.sql`.

Every title has a `poster_url`:

| Type | Poster link | What the app does with it |
|---|---|---|
| K-Drama | `https://api.tvmaze.com/search/shows?q=<title>#year=<year>` | Picks the Korean show from that year and downloads its poster. Falls back to Wikipedia if TVMaze has no image. |
| K-Movie | `https://en.wikipedia.org/w/api.php?...&gsrsearch=<title> <year> South Korean film` | Downloads the poster image from the film's Wikipedia article. |

Posters download once and are then cached in `posters/cache/`. Titles you add yourself get a poster link automatically too, and while a poster is still loading (or if none exists online), the app paints a generated poster, so every title always has a picture. When the TVMaze or Wikipedia sync finds the same title, the link is replaced with the direct image URL.

---

## Requirements

| Tool | Version |
|---|---|
| JDK | **17 or newer** (tested on JDK 21) |
| MySQL Server | **8.x** (5.7 also works) |
| IntelliJ IDEA | Community or Ultimate (Maven support is built in) |

The only external library is the MySQL JDBC driver (`mysql-connector-j`). Maven downloads it automatically.

---

## Setup in IntelliJ IDEA (about 5 minutes)

### 1. Start MySQL
Make sure your MySQL server is running and you know a username and password that can create databases. Usually that is `root`.

### 2. Open the project
1. Unzip `TwoMuchDrama.zip`.
2. In IntelliJ: **File → Open…** and select the **`TwoMuchDrama` folder** (the one that contains `pom.xml`).
3. Choose **Trust Project** if asked. IntelliJ recognizes it as a Maven project and downloads the MySQL driver. If the Maven panel shows a refresh icon, click **Reload All Maven Projects**.
4. Check the JDK: **File → Project Structure → Project → SDK** should be 17 or newer.

### 3. Enter your MySQL password
Open **`db.properties`** in the project root and change the values to match your MySQL:

```properties
db.host=localhost
db.port=3306
db.name=twomuchdrama
db.user=root
db.password=root      # ← change to your MySQL password
```

You don't need to create the database yourself. On first launch, the app creates the `twomuchdrama` database, all 7 tables, the built-in catalogue of 1,474 K-Dramas and K-Movies (2000–2026) and the demo account.

### 4. Run
Use the ready-made **TwoMuchDrama** run configuration in the top-right toolbar, or open `src/main/java/com/twomuchdrama/Main.java` and click the green ▶ next to `main`.

When the login window says **● Connected to MySQL**, click **Try the demo account**.

| Demo login | |
|---|---|
| Username | `demo` |
| Password | `demo123` |

The demo account already has 18 titles across all five statuses, with ratings, reviews, favorites and episode progress.

---

## Optional: create the database manually
If you want to see or reset the database in MySQL Workbench, run **`database/twomuchdrama.sql`**. It creates the database, the tables (with primary keys, foreign keys, unique and check constraints) and the sample catalogue. The demo user is still added by the app on first start, because its password has to be hashed in Java.

To reset everything, run `DROP DATABASE twomuchdrama;` and start the app again.

## Optional: build a runnable JAR
In the Maven tool window, run **Lifecycle → package**, or run `mvn package` in a terminal. Then:

```bash
java -jar target/TwoMuchDrama.jar
```

Run it from the project folder so that `db.properties` and `posters/` are found.

---

## How the code is organized

```
TwoMuchDrama/
├── pom.xml                         Maven build (Java 17, mysql-connector-j)
├── db.properties                   MySQL connection settings (edit me)
├── database/twomuchdrama.sql       Complete manual setup script
├── posters/                        Poster images chosen in the app are copied here
└── src/main/
    ├── java/com/twomuchdrama/
    │   ├── Main.java               Entry point
    │   ├── model/                  Entertainment (abstract), Drama, Movie, EpisodeTrackable,
    │   │                           User, Watchlist, WatchlistEntry, Rating, Review,
    │   │                           WatchStatus, ContentType, SortOption, UserStatistics
    │   ├── database/               DatabaseConnection, DatabaseConfig, DatabaseInitializer
    │   ├── dao/                    BaseDAO (abstract) + UserDAO, EntertainmentDAO, WatchlistDAO, CatalogDAO,
    │   │                           EpisodeProgressDAO, RatingDAO, ReviewDAO, FavoriteDAO, StatisticsDAO
    │   ├── catalog/                CatalogSource (interface), TvMazeSource, WikipediaFilmSource,
    │   │                           CatalogSyncService, CatalogDetailsService, CatalogItem, TitleDetails
    │   ├── service/                AuthService, WatchlistService, StatisticsService, Session
    │   ├── exception/              ValidationException, DataAccessException
    │   ├── util/                   UITheme, ValidationUtil, PasswordUtil, PosterStore (download + cache),
    │   │                           HttpUtil, MiniJson (small JSON parser), CsvExporter
    │   └── ui/                     LoginFrame, RegisterFrame (extend AuthFrame), DashboardFrame,
    │       │                       HomePanel, WatchlistPanel, DiscoverPanel, FavoritesPanel,
    │       │                       ReviewsPanel, StatisticsPanel, ProfilePanel (extend BasePage),
    │       │                       AddContentDialog, ContentDetailsDialog, ReviewEditorDialog,
    │       │                       RandomPickerDialog, WatchlistTableModel, WatchlistCellRenderer
    │       └── components/         Custom-painted Swing components: RoundedPanel, ModernButton,
    │                               ModernTextField, PosterPanel, ContentCard, StatCard, StatusPill,
    │                               RatingSelector, ModernProgressBar, DonutChartPanel, BarChartPanel,
    │                               ModernTabbedPaneUI, ModernScrollBarUI, Dialogs, WrapLayout …
    └── resources/
        ├── db.properties           Fallback connection settings
        ├── sql/schema.sql          Table definitions (run automatically)
        ├── sql/seed_titles.sql     40 sample K-Dramas and K-Movies
        └── images/                 Place for bundled poster images
```

The layers are kept separate: **UI → Service (business rules) → DAO (SQL) → MySQL**. The UI never writes SQL, and every query uses `PreparedStatement`.

---

## Where each OOP concept is used

| Concept | Where to look |
|---|---|
| **Interfaces + polymorphism** | `CatalogSource` is an interface with two implementations, `TvMazeSource` (dramas) and `WikipediaFilmSource` (movies). `CatalogSyncService` runs both through the same interface, so another source could be added without changing it. |
| **Abstraction** | `Entertainment` is abstract and declares `getContentType()`, `getLengthLabel()` and `getEstimatedMinutes()`. `EpisodeTrackable` is an interface with default methods. `BaseDAO`, `BasePage` and `AuthFrame` are abstract bases. |
| **Inheritance** | `Drama` and `Movie` extend `Entertainment`. All DAOs extend `BaseDAO`. `LoginFrame` and `RegisterFrame` extend `AuthFrame`. All dashboard pages extend `BasePage`. Custom components extend Swing classes. |
| **Polymorphism** | Watchlists, tables, cards and SQL code all work with `Entertainment` references. `EntertainmentDAO.mapRow()` is a factory that returns a `Drama` or a `Movie`. Overridden methods (`getLengthLabel`, `isEpisodeTracked`, `getEstimatedMinutes`) behave differently for each type. |
| **Encapsulation** | Model fields are private. Setters validate input, so a year can't be in the wrong range, a rating can't fall outside 1–10, and a title can't be empty. `Watchlist` only exposes a read-only list. |
| **Composition** | A `User` *has a* `Watchlist`. A `Watchlist` *has* `WatchlistEntry` objects. Each entry *has* an `Entertainment` plus its `Rating`, `Review`, progress and favorite flag. |
| **Constructor overloading** | `Drama`, `Movie`, `User`, `Rating`, `Review`, `WatchlistEntry`, `AuthService` and `LoginFrame(String)` |
| **Method overloading** | `Watchlist.filter(...)` (3 versions), `Entertainment.getDisplayTitle()` / `getDisplayTitle(boolean)`, `ValidationUtil.parseInt(...)`, `WatchlistService.setWatchedEpisodes` / `changeWatchedEpisodes`, `Dialogs.error(...)` |
| **Method overriding** | The abstract methods in `Drama` and `Movie`, plus `toString`, `equals`, `hashCode` and `compareTo`. `paintComponent` is overridden in every custom component. |
| **Static members** | `Session` (current user), `DatabaseConnection`, `PasswordUtil`, `ValidationUtil`, `Movie.formatRuntime()`, and constants such as `Entertainment.MIN_YEAR` and `Rating.MAX` |
| **Collections** | `ArrayList`, `EnumMap`, `LinkedHashMap`, `TreeSet`, streams and `Comparator`s (in `SortOption`) |
| **Exception handling** | The custom checked `ValidationException` and unchecked `DataAccessException`, try-with-resources for every JDBC call, and transactions with rollback (`WatchlistDAO.remove`, demo seeding) |
| **Networking** | `HttpUtil` uses the JDK's built-in `HttpClient`. `MiniJson` is a small hand-written JSON parser. Downloads run on background threads, with `SwingWorker` and a thread pool for posters. |
| **File handling** | `db.properties` is loaded from disk. Chosen poster images are copied into `posters/`. Downloaded posters are cached in `posters/cache/`. The watchlist can be exported to CSV. SQL scripts are read from resources. |
| **JDBC** | `DatabaseConnection` plus 8 DAOs, all using `PreparedStatement` to prevent SQL injection |

---

## Database design

Seven tables, all InnoDB with `utf8mb4` so Hangul is stored correctly:

- **users** — `user_id` PK, unique `username` and `email`, `password_hash`
- **titles** — `title_id` PK, `title`, `korean_title`, `english_title`, `content_type` ENUM('DRAMA','MOVIE'), `genre`, `release_year`, `description`, `total_episodes` (dramas), `runtime` (movies), `poster_path` (your own image), `poster_url` (online poster), `source` + `external_id` (unique: where an online title came from), `popularity`, `genres`, `details_loaded`, `created_by` FK → users (NULL means shared catalogue)
- **sync_state** — how far each catalogue download got, so an interrupted download resumes where it stopped
- **watchlist** — `user_id` FK, `title_id` FK, `status` ENUM, `date_added`; **UNIQUE(user_id, title_id)** stops duplicate entries
- **episode_progress**, **ratings** (CHECK 1–10), **reviews**, **favorites** — each linked to user and title by foreign keys with `ON DELETE CASCADE` and `UNIQUE(user_id, title_id)`

Two design decisions to know about:
- **Shared catalogue vs. your own titles.** The downloaded catalogue and the built-in titles are shared by all users and are read-only, because changing them would affect everyone. When a downloaded title matches a sample title, the sample is upgraded in place, so it is never duplicated. Titles you add yourself belong to you, and you can edit or delete them completely. Your status, progress, rating, review and favorite flag are always private, whichever kind of title it is.
- **An extra `title` column.** The form asks for *Title*, *Korean Title* and *English Title*, so the `titles` table has a `title` column (the main display title) next to `korean_title` and `english_title`.

---

## Troubleshooting

| Problem | Fix |
|---|---|
| *"Access denied for user 'root'@'localhost'"* | The password in `db.properties` is wrong. |
| *"Communications link failure"* | MySQL isn't running, or it uses a different port. Check `db.port`. |
| *"Public Key Retrieval is not allowed"* | Already handled in the connection URL. If you still see it, make sure you are using the `db.properties` from this project. |
| Red `import` errors in IntelliJ | Open the Maven tool window and click **Reload All Maven Projects**. Check that the project SDK is 17+. |
| Korean text shows as boxes | Your OS has no Korean font. Windows 10/11 and macOS include one. On Linux, install `fonts-noto-cjk`. The app switches to a Hangul-capable font automatically. |
| Discover shows only 40 titles / *"Paused: no internet connection"* | Check your internet connection, then press **Update catalogue** on the Discover page. A firewall or school network may block `api.tvmaze.com` or `en.wikipedia.org`. |
| Posters stay as coloured placeholders | They download in the background. Scroll a little or wait a moment. Without internet the placeholders stay. |
| Upgrading from the first version | Nothing to do. The app adds the new database columns automatically on start, and your accounts and watchlists are kept. |
| The login window says *Database unavailable* | Fix `db.properties`, then click the red status text to retry. You don't need to restart. |

---

## Keyboard shortcuts
- **Ctrl + N**: Quick Add
- **Ctrl + F**: Search your watchlist
- **Enter** on the login form signs you in. **Esc** closes dialogs.
- Double-click a table row to open its details. Right-click for more actions.
