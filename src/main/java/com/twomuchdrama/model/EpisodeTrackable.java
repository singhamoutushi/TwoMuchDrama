package com.twomuchdrama.model;

public interface EpisodeTrackable {
    int getTotalEpisodes();

    default int clampWatched(int watched) {
        if (getTotalEpisodes() <= 0) return Math.max(0, watched);
        return Math.max(0, Math.min(watched, getTotalEpisodes()));
    }

    default int getRemainingEpisodes(int watched) {
        if (getTotalEpisodes() <= 0) return 0;
        return getTotalEpisodes() - clampWatched(watched);
    }

    default int getProgressPercent(int watched) {
        if (getTotalEpisodes() <= 0) {
            return 0;
        }
        return (int) Math.round(clampWatched(watched) * 100.0 / getTotalEpisodes());
    }

    default String getProgressLabel(int watched) {
        if (getTotalEpisodes() <= 0) return clampWatched(watched) + " Episodes watched";
        return clampWatched(watched) + "/" + getTotalEpisodes() + " Episodes";
    }

    default boolean isFinished(int watched) {
        return getTotalEpisodes() > 0 && clampWatched(watched) >= getTotalEpisodes();
    }
}
