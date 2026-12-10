package com.twomuchdrama.model;

public class Movie extends Entertainment {
    public static final int MAX_RUNTIME = 600;

    private int runtimeMinutes;

    public Movie() {
        super();
        setGenre("Thriller");
        this.runtimeMinutes = 120;
    }

    public Movie(String title, String koreanTitle, String genre, int releaseYear, int runtimeMinutes) {
        super(title, koreanTitle, genre, releaseYear);
        setRuntimeMinutes(runtimeMinutes);
    }

    public Movie(String title, String koreanTitle, String englishTitle, String genre,
                 int releaseYear, int runtimeMinutes, String description) {
        this(title, koreanTitle, genre, releaseYear, runtimeMinutes);
        setEnglishTitle(englishTitle);
        setDescription(description);
    }

    public static Movie withUnknownRuntime(String title, String koreanTitle, String genre, int releaseYear) {
        Movie m = new Movie(title, koreanTitle, genre, releaseYear, 1);
        m.runtimeMinutes = 0;
        return m;
    }

    @Override
    public boolean isLengthKnown() {
        return runtimeMinutes > 0;
    }

    public int getRuntimeMinutes() {
        return runtimeMinutes;
    }

    public void setRuntimeMinutes(int runtimeMinutes) {
        if (runtimeMinutes < 1 || runtimeMinutes > MAX_RUNTIME) {
            throw new IllegalArgumentException("Runtime must be between 1 and " + MAX_RUNTIME + " minutes.");
        }
        this.runtimeMinutes = runtimeMinutes;
    }

    public static String formatRuntime(int minutes) {
        int h = minutes / 60;
        int m = minutes % 60;
        if (h == 0) return m + "m";
        return m == 0 ? h + "h" : h + "h " + m + "m";
    }

    @Override
    public ContentType getContentType() {
        return ContentType.MOVIE;
    }

    @Override
    public String getLengthLabel() {
        if (runtimeMinutes <= 0) return "Runtime TBA";
        return formatRuntime(runtimeMinutes);
    }

    @Override
    public int getEstimatedMinutes() {
        return runtimeMinutes;
    }
}
