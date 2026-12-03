package de.danoeh.antennapod.ui.swipeactions;


import androidx.fragment.app.Fragment;

import de.danoeh.antennapod.R;
import de.danoeh.antennapod.storage.database.DBWriter;
import de.danoeh.antennapod.model.feed.FeedItem;
import de.danoeh.antennapod.model.feed.FeedItemFilter;

public class RemoveFromFavoritesSwipeAction extends AbstractSwipeAction {

    public RemoveFromFavoritesSwipeAction() {
        super(REMOVE_FROM_FAVORITES, R.drawable.ic_star_border, R.attr.icon_yellow,
                R.string.remove_from_favorite_label);
    }

    @Override
    public void performAction(FeedItem item, Fragment fragment, FeedItemFilter filter) {
        DBWriter.toggleFavoriteItem(item);
    }

    @Override
    public boolean willRemove(FeedItemFilter filter, FeedItem item) {
        return filter.showIsFavorite;
    }
}
