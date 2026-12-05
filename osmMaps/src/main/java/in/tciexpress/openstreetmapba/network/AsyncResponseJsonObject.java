package in.tciexpress.openstreetmapba.network;

import org.json.JSONObject;

/**
 * Created by IT_NAVDEEP on 1/4/2018.
 */

public interface AsyncResponseJsonObject {
    void onProcessFinished(JSONObject res);
}
