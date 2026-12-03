package de.danoeh.antennapod.ui.swipeactions;

import android.content.Context;

import androidx.annotation.AttrRes;
import androidx.annotation.DrawableRes;
import androidx.annotation.StringRes;

public abstract class AbstractSwipeAction implements SwipeAction {
    private final String id;
    @DrawableRes
    private final int actionIcon;
    @AttrRes
    private final int actionColor;
    @StringRes
    private final int titleRes;

    protected AbstractSwipeAction(String id, @DrawableRes int actionIcon,
                                  @AttrRes int actionColor, @StringRes int titleRes) {
        this.id = id;
        this.actionIcon = actionIcon;
        this.actionColor = actionColor;
        this.titleRes = titleRes;
    }

    @Override
    public String getId() {
        return id;
    }

    @Override
    public int getActionIcon() {
        return actionIcon;
    }

    @Override
    public int getActionColor() {
        return actionColor;
    }

    @Override
    public String getTitle(Context context) {
        return context.getString(titleRes);
    }
}
