package de.danoeh.antennapod.ui.swipeactions;

import androidx.fragment.app.Fragment;
import de.danoeh.antennapod.R;
import de.danoeh.antennapod.actionbutton.DownloadActionButton;
import de.danoeh.antennapod.event.MessageEvent;
import de.danoeh.antennapod.model.feed.FeedItem;
import de.danoeh.antennapod.model.feed.FeedItemFilter;
import org.greenrobot.eventbus.EventBus;

public class StartDownloadSwipeAction extends AbstractSwipeAction {

    public StartDownloadSwipeAction() {
        super(START_DOWNLOAD, R.drawable.ic_download, R.attr.icon_green,
                R.string.download_label);
    }

    @Override
    public void performAction(FeedItem item, Fragment fragment, FeedItemFilter filter) {
        if (item.getMedia() == null) {
            EventBus.getDefault().post(new MessageEvent(fragment.getString(R.string.no_media_label)));
        } else if (item.isDownloaded()) {
            EventBus.getDefault().post(new MessageEvent(fragment.getString(R.string.already_downloaded)));
        } else {
            new DownloadActionButton(item).onClick(fragment.requireContext());
        }
    }

    @Override
    public boolean willRemove(FeedItemFilter filter, FeedItem item) {
        return false;
    }
}
