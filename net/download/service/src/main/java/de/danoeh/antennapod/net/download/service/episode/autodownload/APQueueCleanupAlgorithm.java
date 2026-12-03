package de.danoeh.antennapod.net.download.service.episode.autodownload;

import androidx.annotation.NonNull;

import java.util.Comparator;
import java.util.Date;

import de.danoeh.antennapod.model.feed.FeedItem;

/**
 * A cleanup algorithm that removes any item that isn't in the queue and isn't a favorite
 * but only if space is needed.
 */
public class APQueueCleanupAlgorithm extends CandidateBasedCleanupAlgorithm {

    private static final String TAG = "APQueueCleanupAlgorithm";

    @Override
    protected String getLogTag() {
        return TAG;
    }

    @Override
    protected boolean isCleanupCandidate(@NonNull FeedItem item, @NonNull Date now) {
        return !item.isTagged(FeedItem.TAG_QUEUE)
                && !item.isTagged(FeedItem.TAG_FAVORITE);
    }

    @Override
    protected Comparator<FeedItem> getDeletionOrder() {
        // in the absence of better data, we'll sort by item publication date
        return (lhs, rhs) -> {
            Date l = lhs.getPubDate();
            Date r = rhs.getPubDate();

            if (l == null) {
                l = new Date();
            }
            if (r == null) {
                r = new Date();
            }
            return l.compareTo(r);
        };
    }

    @Override
    public int getDefaultCleanupParameter() {
        return getNumEpisodesToCleanup(0);
    }
}
