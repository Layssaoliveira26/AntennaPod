package de.danoeh.antennapod.ui.swipeactions;

import androidx.fragment.app.Fragment;
import de.danoeh.antennapod.R;
import de.danoeh.antennapod.event.MessageEvent;
import de.danoeh.antennapod.storage.database.DBWriter;
import de.danoeh.antennapod.model.feed.FeedItem;
import de.danoeh.antennapod.model.feed.FeedItemFilter;
import java.util.Collections;
import org.greenrobot.eventbus.EventBus;

public class MoveToTopSwipeAction extends AbstractSwipeAction {

    public MoveToTopSwipeAction() {
        super(MOVE_TO_TOP, R.drawable.ic_arrow_full_up, R.attr.colorAccent,
                R.string.move_to_top_label);
    }

    @Override
    public void performAction(FeedItem item, Fragment fragment, FeedItemFilter filter) {
        DBWriter.moveQueueItemsToTop(Collections.singletonList(item));
        EventBus.getDefault().post(new MessageEvent(
                fragment.getResources().getQuantityString(R.plurals.move_to_top_message, 1, 1)));
    }

    @Override
    public boolean willRemove(FeedItemFilter filter, FeedItem item) {
        return false;
    }
}
