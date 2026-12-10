package com.twomuchdrama.service;

import com.twomuchdrama.catalog.CatalogDetailsService;
import com.twomuchdrama.dao.EntertainmentDAO;
import com.twomuchdrama.dao.EpisodeProgressDAO;
import com.twomuchdrama.dao.FavoriteDAO;
import com.twomuchdrama.dao.RatingDAO;
import com.twomuchdrama.dao.ReviewDAO;
import com.twomuchdrama.dao.WatchlistDAO;
import com.twomuchdrama.exception.ValidationException;
import com.twomuchdrama.model.ContentType;
import com.twomuchdrama.model.Entertainment;
import com.twomuchdrama.model.EpisodeTrackable;
import com.twomuchdrama.model.Rating;
import com.twomuchdrama.model.Review;
import com.twomuchdrama.model.User;
import com.twomuchdrama.model.WatchStatus;
import com.twomuchdrama.model.Watchlist;
import com.twomuchdrama.model.WatchlistEntry;

import java.util.List;
import java.util.Optional;

public class WatchlistService {
    private final User user;
    private final WatchlistDAO watchlistDAO = new WatchlistDAO();
    private final EntertainmentDAO entertainmentDAO = new EntertainmentDAO();
    private final EpisodeProgressDAO progressDAO = new EpisodeProgressDAO();
    private final RatingDAO ratingDAO = new RatingDAO();
    private final ReviewDAO reviewDAO = new ReviewDAO();
    private final FavoriteDAO favoriteDAO = new FavoriteDAO();
    private final CatalogDetailsService detailsService = new CatalogDetailsService();

    public WatchlistService(User user) {
        this.user = user;
    }

    public Watchlist reload() {
        Watchlist watchlist = watchlistDAO.loadWatchlist(user.getId());
        user.setWatchlist(watchlist);
        return watchlist;
    }

    public Watchlist getWatchlist() {
        return user.getWatchlist();
    }

    public List<Entertainment> getCatalog() {
        return entertainmentDAO.findCatalog();
    }

    public List<String> getGenres() {
        return entertainmentDAO.findGenres(user.getId());
    }

    public Optional<Entertainment> findExisting(String title, ContentType type) {
        return entertainmentDAO.findVisibleByTitle(user.getId(), title, type);
    }

    public boolean isInWatchlist(int titleId) {
        return watchlistDAO.exists(user.getId(), titleId);
    }

    public void addCatalogTitle(Entertainment title, WatchStatus status) throws ValidationException {
        if (watchlistDAO.exists(user.getId(), title.getId())) {
            throw new ValidationException("\"" + title.getTitle() + "\" is already in your watchlist.");
        }
        title = loadDetailsQuietly(title);
        watchlistDAO.add(user.getId(), title.getId(), status);
        if (status == WatchStatus.COMPLETED && title instanceof EpisodeTrackable t) {
            progressDAO.save(user.getId(), title.getId(), t.getTotalEpisodes());
        }
    }

    public void addNewContent(Entertainment content, WatchStatus status, int watchedEpisodes, int rating)
            throws ValidationException {
        Optional<Entertainment> existing = findExisting(content.getTitle(), content.getContentType());
        if (existing.isPresent()) {
            if (watchlistDAO.exists(user.getId(), existing.get().getId())) {
                throw new ValidationException("\"" + content.getTitle() + "\" is already in your watchlist.");
            }
            throw new ValidationException("\"" + content.getTitle() + "\" already exists in the catalogue. "
                    + "Add it from the Discover page instead.");
        }
        status = effectiveStatus(content, status, watchedEpisodes);
        content.setCreatedBy(user.getId());
        entertainmentDAO.insert(content);
        watchlistDAO.add(user.getId(), content.getId(), status);
        savePersonalData(content, status, watchedEpisodes, rating);
    }

    public Entertainment loadDetailsQuietly(Entertainment title) {
        try {
            return detailsService.ensureDetails(title);
        } catch (java.io.IOException e) {
            return title;
        }
    }

    public void updateEntry(WatchlistEntry entry, Entertainment edited, WatchStatus status,
                            int watchedEpisodes, int rating) throws ValidationException {
        Entertainment original = entry.getContent();
        if (original.isOwnedBy(user.getId())) {
            Optional<Entertainment> clash = findExisting(edited.getTitle(), edited.getContentType());
            if (clash.isPresent() && clash.get().getId() != original.getId()) {
                throw new ValidationException("You already have a title called \"" + edited.getTitle() + "\".");
            }
            edited.setId(original.getId());
            edited.setCreatedBy(user.getId());
            entertainmentDAO.update(edited);
        } else {
            edited = original;
        }
        status = effectiveStatus(edited, status, watchedEpisodes);
        watchlistDAO.updateStatus(user.getId(), edited.getId(), status);
        savePersonalData(edited, status, watchedEpisodes, rating);
    }

    public static WatchStatus effectiveStatus(Entertainment content, WatchStatus status, int watchedEpisodes) {
        if (status == WatchStatus.PLAN_TO_WATCH && watchedEpisodes > 0 && content instanceof EpisodeTrackable) {
            return WatchStatus.WATCHING;
        }
        return status;
    }

    private void savePersonalData(Entertainment content, WatchStatus status, int watchedEpisodes, int rating) {
        if (content instanceof EpisodeTrackable t) {
            int watched = status == WatchStatus.COMPLETED ? t.getTotalEpisodes() : t.clampWatched(watchedEpisodes);
            progressDAO.save(user.getId(), content.getId(), watched);
        } else {
            progressDAO.delete(user.getId(), content.getId());
        }
        if (Rating.isValid(rating)) {
            ratingDAO.save(user.getId(), content.getId(), new Rating(rating));
        } else {
            ratingDAO.delete(user.getId(), content.getId());
        }
    }

    public void changeStatus(WatchlistEntry entry, WatchStatus status) {
        watchlistDAO.updateStatus(user.getId(), entry.getContent().getId(), status);
        entry.setStatus(status);
        if (status == WatchStatus.COMPLETED && entry.getTrackable() != null) {
            setWatchedEpisodes(entry, entry.getTrackable().getTotalEpisodes());
        }
    }

    public boolean setWatchedEpisodes(WatchlistEntry entry, int watched) {
        EpisodeTrackable drama = entry.getTrackable();
        if (drama == null) {
            throw new IllegalStateException("Episode tracking is only available for K-Dramas.");
        }
        int value = drama.clampWatched(watched);
        progressDAO.save(user.getId(), entry.getContent().getId(), value);
        entry.setWatchedEpisodes(value);

        if (value > 0 && entry.getStatus() == WatchStatus.PLAN_TO_WATCH) {
            watchlistDAO.updateStatus(user.getId(), entry.getContent().getId(), WatchStatus.WATCHING);
            entry.setStatus(WatchStatus.WATCHING);
        }
        return entry.canMarkCompleted();
    }

    public boolean changeWatchedEpisodes(WatchlistEntry entry, int delta) {
        return setWatchedEpisodes(entry, entry.getWatchedEpisodes() + delta);
    }

    public void saveRating(WatchlistEntry entry, int value) throws ValidationException {
        if (!Rating.isValid(value)) throw new ValidationException("Rating must be between 1 and 10.");
        Rating rating = new Rating(value);
        ratingDAO.save(user.getId(), entry.getContent().getId(), rating);
        entry.setRating(rating);
    }

    public void removeRating(WatchlistEntry entry) {
        ratingDAO.delete(user.getId(), entry.getContent().getId());
        entry.setRating(null);
    }

    public void saveReview(WatchlistEntry entry, String text) throws ValidationException {
        Review review;
        try {
            review = new Review(text);
        } catch (IllegalArgumentException e) {
            throw new ValidationException(e.getMessage());
        }
        reviewDAO.save(user.getId(), entry.getContent().getId(), review);
        entry.setReview(review);
    }

    public void deleteReview(WatchlistEntry entry) {
        reviewDAO.delete(user.getId(), entry.getContent().getId());
        entry.setReview(null);
    }

    public boolean toggleFavorite(WatchlistEntry entry) {
        if (entry.isFavorite()) {
            favoriteDAO.remove(user.getId(), entry.getContent().getId());
        } else {
            favoriteDAO.add(user.getId(), entry.getContent().getId());
        }
        entry.setFavorite(!entry.isFavorite());
        return entry.isFavorite();
    }

    public void removeEntry(WatchlistEntry entry) {
        Entertainment content = entry.getContent();
        if (content.isOwnedBy(user.getId())) {
            entertainmentDAO.delete(content.getId());
        } else {
            watchlistDAO.remove(user.getId(), content.getId());
        }
        user.getWatchlist().remove(content.getId());
    }

    public Optional<WatchlistEntry> pickRandom() {
        return user.getWatchlist().pickRandomPlanToWatch();
    }

    public User getUser() {
        return user;
    }
}
