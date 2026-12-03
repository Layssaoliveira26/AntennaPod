package de.danoeh.antennapod.ui.swipeactions;


import androidx.fragment.app.Fragment;

import de.danoeh.antennapod.R;
import de.danoeh.antennapod.ui.episodeslist.FeedItemMenuHandler;
import de.danoeh.antennapod.model.feed.FeedItem;
import de.danoeh.antennapod.model.feed.FeedItemFilter;

public class TogglePlaybackStateSwipeAction extends AbstractSwipeAction {

    public TogglePlaybackStateSwipeAction() {
        super(TOGGLE_PLAYED, R.drawable.ic_mark_played, R.attr.icon_gray,
                R.string.toggle_played_label);
    }

    @Override
    public void performAction(FeedItem item, Fragment fragment, FeedItemFilter filter) {
        int newState = item.getPlayState() == FeedItem.UNPLAYED ? FeedItem.PLAYED : FeedItem.UNPLAYED;
        FeedItemMenuHandler.markReadWithUndo(fragment, item, newState, willRemove(filter, item));
    }

    @Override
    public boolean willRemove(FeedItemFilter filter, FeedItem item) {
        if (item.getPlayState() == FeedItem.NEW) {
            return filter.showPlayed || filter.showNew;
        } else {
            return filter.showUnplayed || filter.showPlayed || filter.showNew;
        }
    }
}
