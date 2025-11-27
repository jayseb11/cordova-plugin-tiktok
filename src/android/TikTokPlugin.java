package com.gratitude.tiktok;

import org.apache.cordova.CordovaPlugin;
import org.apache.cordova.CallbackContext;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import com.tiktok.TikTokBusinessSdk;
import com.tiktok.TTConfig;
import com.tiktok.appevents.base.TTBaseEvent;

import java.util.Map;
import java.util.HashMap;
import java.util.Iterator;

public class TikTokPlugin extends CordovaPlugin {

    private static final String TAG = "TikTokPlugin";

    @Override
    public boolean execute(String action, JSONArray args, CallbackContext callbackContext) throws JSONException {

        if (action.equals("initialize")) {
            JSONObject config = args.getJSONObject(0);
            this.initialize(config, callbackContext);
            return true;
        }

        if (action.equals("trackEvent")) {
            String eventName = args.getString(0);
            JSONObject properties = args.optJSONObject(1);
            this.trackEvent(eventName, properties, callbackContext);
            return true;
        }

        if (action.equals("trackCustomEvent")) {
            String eventName = args.getString(0);
            JSONObject properties = args.optJSONObject(1);
            this.trackCustomEvent(eventName, properties, callbackContext);
            return true;
        }

        if (action.equals("identify")) {
            JSONObject userInfo = args.getJSONObject(0);
            this.identify(userInfo, callbackContext);
            return true;
        }

        if (action.equals("logout")) {
            this.logout(callbackContext);
            return true;
        }

        return false;
    }

    private void initialize(JSONObject config, CallbackContext callbackContext) {
        try {
            String accessToken = config.getString("accessToken");
            String appId = config.getString("appId");
            String tiktokAppId = config.getString("tiktokAppId");

            cordova.getActivity().runOnUiThread(() -> {
                try {
                    TTConfig ttConfig = new TTConfig(cordova.getActivity().getApplication())
                        .setTTAppId(tiktokAppId)
                        .setAppId(appId)
                        .setAccessToken(accessToken);

                    TikTokBusinessSdk.initializeSdk(ttConfig);
                    callbackContext.success("TikTok SDK initialized");
                } catch (Exception e) {
                    callbackContext.error("Error initializing TikTok SDK: " + e.getMessage());
                }
            });
        } catch (JSONException e) {
            callbackContext.error("Invalid configuration: " + e.getMessage());
        }
    }

    private void trackEvent(String eventName, JSONObject properties, CallbackContext callbackContext) {
        cordova.getActivity().runOnUiThread(() -> {
            try {
                if (properties != null && properties.length() > 0) {
                    TikTokBusinessSdk.trackEvent(eventName, properties);
                } else {
                    TikTokBusinessSdk.trackEvent(eventName);
                }
                callbackContext.success("Event tracked: " + eventName);
            } catch (Exception e) {
                callbackContext.error("Error tracking event: " + e.getMessage());
            }
        });
    }

    private void trackCustomEvent(String eventName, JSONObject properties, CallbackContext callbackContext) {
        cordova.getActivity().runOnUiThread(() -> {
            try {
                if (properties != null && properties.length() > 0) {
                    TikTokBusinessSdk.trackEvent(eventName, properties);
                } else {
                    TikTokBusinessSdk.trackEvent(eventName);
                }
                callbackContext.success("Custom event tracked: " + eventName);
            } catch (Exception e) {
                callbackContext.error("Error tracking custom event: " + e.getMessage());
            }
        });
    }

    private void identify(JSONObject userInfo, CallbackContext callbackContext) {
        try {
            String externalId = userInfo.optString("externalId", null);
            String email = userInfo.optString("email", null);
            String phoneNumber = userInfo.optString("phoneNumber", null);
            String externalUserName = userInfo.optString("externalUserName", null);

            TikTokBusinessSdk.identify(externalId, externalUserName, phoneNumber, email);
            callbackContext.success("User identified");
        } catch (Exception e) {
            callbackContext.error("Error identifying user: " + e.getMessage());
        }
    }

    private void logout(CallbackContext callbackContext) {
        try {
            TikTokBusinessSdk.logout();
            callbackContext.success("User logged out");
        } catch (Exception e) {
            callbackContext.error("Error logging out: " + e.getMessage());
        }
    }

    private Map<String, Object> convertProperties(JSONObject properties) {
        Map<String, Object> map = new HashMap<>();
        if (properties == null) return map;

        try {
            Iterator<String> keys = properties.keys();
            while (keys.hasNext()) {
                String key = keys.next();
                map.put(key, properties.get(key));
            }
        } catch (Exception e) {
            // Return empty map on error
        }
        return map;
    }
}
