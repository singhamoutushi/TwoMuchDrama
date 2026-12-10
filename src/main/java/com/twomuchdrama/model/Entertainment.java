package com.twomuchdrama.model;

import java.time.Year;
import java.util.Objects;

public abstract class Entertainment implements Comparable<Entertainment> {
    public static final int MIN_YEAR = 1950;

    private int id;
    private String title;
    private String koreanTitle;
    private String englishTitle;
    private String genre;
    private int releaseYear;
    private String description;
    private String posterPath;
    private Integer createdBy;
    private String posterUrl;
    private String source = SOURCE_LOCAL;
    private String externalId;
    private int popularity;
    private String genres;
    private boolean detailsLoaded = true;

    public static final String SOURCE_LOCAL = "LOCAL";
    public static final String SOURCE_TVMAZE = "TVMAZE";
    public static final String SOURCE_WIKIPEDIA = "WIKIPEDIA";

    protected Entertainment() {
        this.releaseYear = Year.now().getValue();
        this.genre = "Romance";
        this.description = "";
    }

    protected Entertainment(String title, String koreanTitle, String genre, int releaseYear) {
        setTitle(title);
        setKoreanTitle(koreanTitle);
        setEnglishTitle(title);
        setGenre(genre);
        setReleaseYear(releaseYear);
        this.description = "";
    }

    public abstract ContentType getContentType();

    public abstract String getLengthLabel();

    public abstract int getEstimatedMinutes();

    public abstract boolean isLengthKnown();

    public boolean isEpisodeTracked() {
        return false;
    }

    public String getDisplayTitle() {
        return title;
    }

    public String getDisplayTitle(boolean includeKorean) {
        if (includeKorean && koreanTitle != null && !koreanTitle.isBlank()) {
            return title + "  (" + koreanTitle + ")";
        }
        return title;
    }

    public boolean hasPoster() {
        return (posterUrl != null && !posterUrl.isBlank()) || (getPosterPath() != null);
    }

    public String getSummaryLine() {
        return getContentType().getDisplayName() + " · " + genre + " · " + releaseYear + " · " + getLengthLabel();
    }

    public boolean matches(String query) {
        if (query == null || query.isBlank()) {
            return true;
        }
        String q = query.trim().toLowerCase();
        return contains(title, q) || contains(englishTitle, q) || contains(koreanTitle, q)
                || contains(genre, q) || contains(genres, q) || String.valueOf(releaseYear).contains(q);
    }

    private static boolean contains(String field, String q) {
        return field != null && field.toLowerCase().contains(q);
    }

    public boolean isOwnedBy(int userId) {
        return createdBy != null && createdBy == userId;
    }

    public boolean isCatalogTitle() {
        return createdBy == null;
    }

    @Override
    public int compareTo(Entertainment other) {
        return this.title.compareToIgnoreCase(other.title);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("Title is required.");
        }
        if (title.trim().length() > 200) {
            throw new IllegalArgumentException("Title must be 200 characters or fewer.");
        }
        this.title = title.trim();
    }

    public String getKoreanTitle() {
        return koreanTitle;
    }

    public void setKoreanTitle(String koreanTitle) {
        this.koreanTitle = koreanTitle == null ? "" : koreanTitle.trim();
    }

    public String getEnglishTitle() {
        return englishTitle;
    }

    public void setEnglishTitle(String englishTitle) {
        this.englishTitle = (englishTitle == null || englishTitle.isBlank()) ? title : englishTitle.trim();
    }

    public String getGenre() {
        return genre;
    }

    public void setGenre(String genre) {
        if (genre == null || genre.isBlank()) {
            throw new IllegalArgumentException("Genre is required.");
        }
        this.genre = genre.trim();
    }

    public int getReleaseYear() {
        return releaseYear;
    }

    public void setReleaseYear(int releaseYear) {
        int max = Year.now().getValue() + 5;
        if (releaseYear < MIN_YEAR || releaseYear > max) {
            throw new IllegalArgumentException("Release year must be between " + MIN_YEAR + " and " + max + ".");
        }
        this.releaseYear = releaseYear;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description == null ? "" : description.trim();
    }

    public String getPosterPath() {
        return posterPath;
    }

    public void setPosterPath(String posterPath) {
        this.posterPath = (posterPath == null || posterPath.isBlank()) ? null : posterPath.trim();
    }

    public Integer getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(Integer createdBy) {
        this.createdBy = createdBy;
    }

    public String getPosterUrl() {
        return posterUrl;
    }

    public void setPosterUrl(String posterUrl) {
        this.posterUrl = (posterUrl == null || posterUrl.isBlank()) ? null : posterUrl.trim();
    }

    public String getSource() {
        return source;
    }

    public void setSource(String source) {
        this.source = source == null ? SOURCE_LOCAL : source;
    }

    public String getExternalId() {
        return externalId;
    }

    public void setExternalId(String externalId) {
        this.externalId = externalId;
    }

    public int getPopularity() {
        return popularity;
    }

    public void setPopularity(int popularity) {
        this.popularity = Math.max(0, popularity);
    }

    public String getGenres() {
        return genres == null || genres.isBlank() ? genre : genres;
    }

    public void setGenres(String genres) {
        this.genres = genres;
    }

    public boolean isDetailsLoaded() {
        return detailsLoaded;
    }

    public void setDetailsLoaded(boolean detailsLoaded) {
        this.detailsLoaded = detailsLoaded;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Entertainment other)) return false;
        if (id != 0 && other.id != 0) return id == other.id;
        return getContentType() == other.getContentType() && title.equalsIgnoreCase(other.title);
    }

    @Override
    public int hashCode() {
        return id != 0 ? Integer.hashCode(id) : Objects.hash(getContentType(), title.toLowerCase());
    }

    @Override
    public String toString() {
        return title + " (" + releaseYear + ")";
    }
}
