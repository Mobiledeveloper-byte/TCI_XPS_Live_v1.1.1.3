package com.tciexp.ba.user.ba.geo;

public class GeofenceModel {
    private String requestId;
    private double lat, lon;

    public GeofenceModel(String requestId, double lat, double lon) {
        this.requestId = requestId;
        this.lat = lat;
        this.lon = lon;
    }

    public String getRequestId() {
        return requestId;
    }

    public double getLat() {
        return lat;
    }

    public double getLon() {
        return lon;
    }
}
