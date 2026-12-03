package de.danoeh.antennapod.net.download.service.episode.autodownload;

import androidx.annotation.NonNull;

import java.util.Comparator;
import java.util.Date;

import de.danoeh.antennapod.model.feed.FeedItem;
import de.danoeh.antennapod.model.feed.FeedItemFilter;
import de.danoeh.antennapod.storage.database.DBReader;
import de.danoeh.antennapod.storage.preferences.UserPreferences;

/**
 * A cleanup algorithm that removes any item that isn't a favorite but only if space is needed.
 */
public class ExceptFavoriteCleanupAlgorithm extends CandidateBasedCleanupAlgorithm {

    private static final String TAG = "ExceptFavCleanupAlgo";

    @Override
    protected String getLogTag() {
        return TAG;
    }

    @Override
    protected boolean isCleanupCandidate(@NonNull FeedItem item, @NonNull Date now) {
        return !item.isTagged(FeedItem.TAG_FAVORITE);
    }

    @Override
    protected Comparator<FeedItem> getDeletionOrder() {
        // in the absence of better data, we'll sort by item publication date
        return (lhs, rhs) -> {
            Date l = lhs.getPubDate();
            Date r = rhs.getPubDate();

            if (l != null && r != null) {
                return l.compareTo(r);
            } else {
                // No date - compare by id which should be always incremented
                return Long.compare(lhs.getId(), rhs.getId());
            }
        };
    }

    @Override
    public int getDefaultCleanupParameter() {
        int cacheSize = UserPreferences.getEpisodeCacheSize();
        if (cacheSize != UserPreferences.EPISODE_CACHE_SIZE_UNLIMITED) {
            int downloadedEpisodes = DBReader.getTotalEpisodeCount(new FeedItemFilter(FeedItemFilter.DOWNLOADED));
            if (downloadedEpisodes > cacheSize) {
                return downloadedEpisodes - cacheSize;
            }
        }
        return 0;
    }
}
