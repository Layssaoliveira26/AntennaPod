package de.danoeh.antennapod.ui.swipeactions;

import androidx.fragment.app.Fragment;
import de.danoeh.antennapod.R;
import de.danoeh.antennapod.event.MessageEvent;
import de.danoeh.antennapod.storage.database.DBWriter;
import de.danoeh.antennapod.model.feed.FeedItem;
import de.danoeh.antennapod.model.feed.FeedItemFilter;
import java.util.Collections;
import org.greenrobot.eventbus.EventBus;

public class MoveToBottomSwipeAction extends AbstractSwipeAction {

    public MoveToBottomSwipeAction() {
        super(MOVE_TO_BOTTOM, R.drawable.ic_arrow_full_down, R.attr.colorAccent,
                R.string.move_to_bottom_label);
    }

    @Override
    public void performAction(FeedItem item, Fragment fragment, FeedItemFilter filter) {
        DBWriter.moveQueueItemsToBottom(Collections.singletonList(item));
        EventBus.getDefault().post(new MessageEvent(
                fragment.getResources().getQuantityString(R.plurals.move_to_bottom_message, 1, 1)));
    }

    @Override
    public boolean willRemove(FeedItemFilter filter, FeedItem item) {
        return false;
    }
}
