package de.danoeh.antennapod.net.discovery;

import de.danoeh.antennapod.net.common.AntennapodHttpClient;
import io.reactivex.rxjava3.android.schedulers.AndroidSchedulers;
import io.reactivex.rxjava3.core.Scheduler;
import io.reactivex.rxjava3.core.Single;
import io.reactivex.rxjava3.core.SingleOnSubscribe;
import io.reactivex.rxjava3.schedulers.Schedulers;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.List;

public abstract class JsonPodcastSearcher implements PodcastSearcher {

    protected abstract String getSearchUrl(String encodedQuery);

    protected abstract List<PodcastSearchResult> parseSearchResults(JSONObject result)
            throws JSONException, IOException;

    protected Request buildRequest(String url) {
        return new Request.Builder().url(url).build();
    }

    protected Scheduler getSearchScheduler() {
        return Schedulers.io();
    }

    @Override
    public Single<List<PodcastSearchResult>> search(String query) {
        return Single.create((SingleOnSubscribe<List<PodcastSearchResult>>) subscriber -> {
            String formattedUrl = getSearchUrl(encodeQuery(query));
            OkHttpClient client = AntennapodHttpClient.getHttpClient();
            List<PodcastSearchResult> podcasts;
            try (Response response = client.newCall(buildRequest(formattedUrl)).execute()) {
                if (!response.isSuccessful()) {
                    subscriber.onError(new IOException(response.toString()));
                    return;
                }
                if (response.body() == null) {
                    subscriber.onError(new IOException("Null response"));
                    return;
                }
                podcasts = parseSearchResults(new JSONObject(response.body().string()));
            } catch (IOException | JSONException e) {
                subscriber.onError(e);
                return;
            }
            subscriber.onSuccess(podcasts);
        })
                .subscribeOn(getSearchScheduler())
                .observeOn(AndroidSchedulers.mainThread());
    }

    @Override
    public Single<String> lookupUrl(String url) {
        return Single.just(url);
    }

    @Override
    public boolean urlNeedsLookup(String url) {
        return false;
    }

    protected static List<PodcastSearchResult> parseResultArray(JSONArray array, String titleKey,
            String imageUrlKey, String feedUrlKey, String authorKey, boolean requireFeedUrl) throws JSONException {
        List<PodcastSearchResult> podcasts = new ArrayList<>();
        for (int i = 0; i < array.length(); i++) {
            JSONObject podcastJson = array.getJSONObject(i);
            if (requireFeedUrl && !podcastJson.has(feedUrlKey)) {
                continue;
            }
            String title = podcastJson.optString(titleKey, "Unknown");
            String imageUrl = podcastJson.optString(imageUrlKey, "");
            String feedUrl = podcastJson.optString(feedUrlKey, "");
            String author = podcastJson.optString(authorKey, "Unknown");
            podcasts.add(new PodcastSearchResult(title, imageUrl, feedUrl, author));
        }
        return podcasts;
    }

    private static String encodeQuery(String query) {
        try {
            return URLEncoder.encode(query, "UTF-8");
        } catch (UnsupportedEncodingException e) {
            return query;
        }
    }
}
