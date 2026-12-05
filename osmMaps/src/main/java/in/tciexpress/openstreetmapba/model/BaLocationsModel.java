package in.tciexpress.openstreetmapba.model;

/**
 * Created by IT_NAVDEEP on 12/22/2017.
 */

public class BaLocationsModel {
    private String lat = "", lon = "", address = "", time = "", dwbFlag = "";

    public BaLocationsModel(String lat, String lon, String address, String time, String dwbFlag) {
        this.lat = lat;
        this.lon = lon;
        this.address = address;
        this.time = time;
        this.dwbFlag = dwbFlag;
    }

    public String getDwbFlag() {
        return dwbFlag;
    }

    public void setDwbFlag(String dwbFlag) {
        this.dwbFlag = dwbFlag;
    }

    public String getLat() {
        return lat;
    }

    public void setLat(String lat) {
        this.lat = lat;
    }

    public String getLon() {
        return lon;
    }

    public void setLon(String lon) {
        this.lon = lon;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getTime() {
        return time;
    }

    public void setTime(String time) {
        this.time = time;
    }
}
