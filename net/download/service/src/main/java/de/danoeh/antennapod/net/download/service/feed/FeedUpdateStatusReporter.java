package de.danoeh.antennapod.net.download.service.feed;

import de.danoeh.antennapod.model.download.DownloadError;
import de.danoeh.antennapod.model.download.DownloadResult;
import de.danoeh.antennapod.model.feed.Feed;
import de.danoeh.antennapod.storage.database.DBWriter;

public final class FeedUpdateStatusReporter {

    private FeedUpdateStatusReporter() {
    }

    public static void reportFailure(long feedId, DownloadResult result) {
        DBWriter.setFeedLastUpdateFailed(feedId, true);
        DBWriter.addDownloadStatus(result);
    }

    public static void reportFailure(Feed feed, String reasonDetailed) {
        reportFailure(feed.getId(), new DownloadResult(feed.getTitle(), feed.getId(),
                Feed.FEEDFILETYPE_FEED, false, DownloadError.ERROR_IO_ERROR, reasonDetailed));
    }

    public static void reportSuccess(Feed feed) {
        DBWriter.setFeedLastUpdateFailed(feed.getId(), false);
        DBWriter.addDownloadStatus(new DownloadResult(feed.getTitle(), feed.getId(),
                Feed.FEEDFILETYPE_FEED, true, DownloadError.SUCCESS, null));
    }
}
