package de.danoeh.antennapod.ui.swipeactions;

import android.app.Activity;
import android.util.Log;
import androidx.fragment.app.Fragment;
import de.danoeh.antennapod.R;
import de.danoeh.antennapod.event.MessageEvent;
import de.danoeh.antennapod.storage.database.DBReader;
import de.danoeh.antennapod.storage.database.DBWriter;
import de.danoeh.antennapod.model.feed.FeedItem;
import de.danoeh.antennapod.model.feed.FeedItemFilter;
import io.reactivex.rxjava3.android.schedulers.AndroidSchedulers;
import io.reactivex.rxjava3.core.Single;
import io.reactivex.rxjava3.schedulers.Schedulers;
import org.greenrobot.eventbus.EventBus;

public class RemoveFromQueueSwipeAction extends AbstractSwipeAction {

    private static final String TAG = "RemoveFromQueueSwipeAction";

    public RemoveFromQueueSwipeAction() {
        super(REMOVE_FROM_QUEUE, R.drawable.ic_playlist_remove, R.attr.colorAccent,
                R.string.remove_from_queue_label);
    }

    @Override
    public void performAction(FeedItem item, Fragment fragment, FeedItemFilter filter) {
        Single.fromCallable(() -> DBReader.getQueueIDList().indexOf(item.getId()))
                .subscribeOn(Schedulers.computation())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(position -> {
                    Activity activity = fragment.getActivity();
                    if (activity == null) {
                        return;
                    }

                    DBWriter.removeQueueItem(activity, true, item);
                    if (willRemove(filter, item)) {
                        EventBus.getDefault().post(new MessageEvent(
                                fragment.getResources().getQuantityString(R.plurals.removed_from_queue_message, 1, 1),
                                context -> DBWriter.addQueueItemAt(activity, item.getId(), position),
                                fragment.getString(R.string.undo)));
                    }
                }, throwable -> Log.e(TAG, "Failed to get queue position", throwable));
    }

    @Override
    public boolean willRemove(FeedItemFilter filter, FeedItem item) {
        return filter.showQueued || filter.showNotQueued;
    }
}
