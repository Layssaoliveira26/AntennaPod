package de.danoeh.antennapod.net.discovery;

import io.reactivex.rxjava3.core.Scheduler;
import io.reactivex.rxjava3.schedulers.Schedulers;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.util.List;

public class FyydPodcastSearcher extends JsonPodcastSearcher {
    private static final String FYYD_API_URL = "https://api.fyyd.de/0.2/search/podcast?title=%s&count=10";

    @Override
    protected String getSearchUrl(String encodedQuery) {
        return String.format(FYYD_API_URL, encodedQuery);
    }

    @Override
    protected List<PodcastSearchResult> parseSearchResults(JSONObject result) throws JSONException, IOException {
        JSONArray data = result.optJSONArray("data");
        if (data == null) {
            throw new IOException("Null response");
        }
        return parseResultArray(data, "title", "thumbImageURL", "xmlURL", "author", false);
    }

    @Override
    protected Scheduler getSearchScheduler() {
        return Schedulers.computation();
    }

    @Override
    public String getName() {
        return "fyyd";
    }
}
