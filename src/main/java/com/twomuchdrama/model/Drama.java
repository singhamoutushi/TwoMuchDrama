package com.twomuchdrama.model;

public class Drama extends Entertainment implements EpisodeTrackable {
    public static final int AVERAGE_EPISODE_MINUTES = 65;
    public static final int MAX_EPISODES = 500;

    private int totalEpisodes;

    public Drama() {
        super();
        this.totalEpisodes = 16;
    }

    public Drama(String title, String koreanTitle, String genre, int releaseYear, int totalEpisodes) {
        super(title, koreanTitle, genre, releaseYear);
        setTotalEpisodes(totalEpisodes);
    }

    public Drama(String title, String koreanTitle, String englishTitle, String genre,
                 int releaseYear, int totalEpisodes, String description) {
        this(title, koreanTitle, genre, releaseYear, totalEpisodes);
        setEnglishTitle(englishTitle);
        setDescription(description);
    }

    @Override
    public int getTotalEpisodes() {
        return totalEpisodes;
    }

    public static Drama withUnknownEpisodes(String title, String koreanTitle, String genre, int releaseYear) {
        Drama d = new Drama(title, koreanTitle, genre, releaseYear, 1);
        d.totalEpisodes = 0;
        return d;
    }

    @Override
    public boolean isLengthKnown() {
        return totalEpisodes > 0;
    }

    public void setTotalEpisodes(int totalEpisodes) {
        if (totalEpisodes < 1 || totalEpisodes > MAX_EPISODES) {
            throw new IllegalArgumentException("Number of episodes must be between 1 and " + MAX_EPISODES + ".");
        }
        this.totalEpisodes = totalEpisodes;
    }

    @Override
    public ContentType getContentType() {
        return ContentType.DRAMA;
    }

    @Override
    public String getLengthLabel() {
        if (totalEpisodes <= 0) return "Episodes TBA";
        return totalEpisodes + (totalEpisodes == 1 ? " episode" : " episodes");
    }

    @Override
    public int getEstimatedMinutes() {
        return totalEpisodes * AVERAGE_EPISODE_MINUTES;
    }

    @Override
    public boolean isEpisodeTracked() {
        return true;
    }
}
