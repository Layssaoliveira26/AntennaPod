package de.danoeh.antennapod.net.download.service.episode.autodownload;

import androidx.annotation.NonNull;
import androidx.annotation.VisibleForTesting;

import java.util.Calendar;
import java.util.Comparator;
import java.util.Date;

import de.danoeh.antennapod.model.feed.FeedItem;
import de.danoeh.antennapod.model.feed.FeedMedia;

/**
 * Implementation of the EpisodeCleanupAlgorithm interface used by AntennaPod.
 */
public class APCleanupAlgorithm extends CandidateBasedCleanupAlgorithm {

    private static final String TAG = "APCleanupAlgorithm";
    /** the number of days after playback to wait before an item is eligible to be cleaned up.
        Fractional for number of hours, e.g., 0.5 = 12 hours, 0.0416 = 1 hour.  */
    private final int numberOfHoursAfterPlayback;

    public APCleanupAlgorithm(int numberOfHoursAfterPlayback) {
        this.numberOfHoursAfterPlayback = numberOfHoursAfterPlayback;
    }

    @Override
    protected String getLogTag() {
        return TAG;
    }

    @Override
    protected Comparator<FeedItem> getDeletionOrder() {
        return (lhs, rhs) -> {
            Date l = lhs.getMedia().getLastPlayedTimeHistory();
            Date r = rhs.getMedia().getLastPlayedTimeHistory();

            if (l == null) {
                l = new Date();
            }
            if (r == null) {
                r = new Date();
            }
            return l.compareTo(r);
        };
    }

    @VisibleForTesting
    Date calcMostRecentDateForDeletion(@NonNull Date currentDate) {
        return minusHours(currentDate, numberOfHoursAfterPlayback);
    }

    @Override
    protected boolean isCleanupCandidate(@NonNull FeedItem item, @NonNull Date now) {
        if (item.isTagged(FeedItem.TAG_QUEUE)
                || !item.isPlayed()
                || item.isTagged(FeedItem.TAG_FAVORITE)) {
            return false;
        }
        FeedMedia media = item.getMedia();
        // make sure this candidate was played at least the proper amount of days prior
        // to now
        return media != null
                && media.getLastPlayedTimeHistory() != null
                && media.getLastPlayedTimeHistory().before(calcMostRecentDateForDeletion(now));
    }

    @Override
    public int getDefaultCleanupParameter() {
        return getNumEpisodesToCleanup(0);
    }

    @VisibleForTesting
    public int getNumberOfHoursAfterPlayback() {
        return numberOfHoursAfterPlayback;
    }

    private static Date minusHours(Date baseDate, int numberOfHours) {
        Calendar cal = Calendar.getInstance();
        cal.setTime(baseDate);

        cal.add(Calendar.HOUR_OF_DAY, -1 * numberOfHours);

        return cal.getTime();
    }

}
