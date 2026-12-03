package de.danoeh.antennapod.ui.swipeactions;


import androidx.fragment.app.Fragment;

import de.danoeh.antennapod.R;
import de.danoeh.antennapod.storage.database.DBWriter;
import de.danoeh.antennapod.model.feed.FeedItem;
import de.danoeh.antennapod.model.feed.FeedItemFilter;

public class MarkFavoriteSwipeAction extends AbstractSwipeAction {

    public MarkFavoriteSwipeAction() {
        super(MARK_FAV, R.drawable.ic_star, R.attr.icon_yellow,
                R.string.add_to_favorite_label);
    }

    @Override
    public void performAction(FeedItem item, Fragment fragment, FeedItemFilter filter) {
        DBWriter.toggleFavoriteItem(item);
    }

    @Override
    public boolean willRemove(FeedItemFilter filter, FeedItem item) {
        return filter.showIsFavorite || filter.showNotFavorite;
    }
}
