package com.tciexp.ba.user.ba.pickup.box_sticker_printing.model;

import android.os.Parcel;
import android.os.Parcelable;

import java.util.List;

public class Sticker implements Parcelable {

    public String customerName;

    public List<String> stickerList;

    public Sticker(String customerName, List<String> stickerList) {
        this.customerName = customerName;
        this.stickerList = stickerList;
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public List<String> getStickerList() {
        return stickerList;
    }

    public void setStickerList(List<String> stickerList) {
        this.stickerList = stickerList;
    }

    // Parcelling Part

    public Sticker(Parcel in) {
        String[] data = new String[1];
        in.readStringArray(data);
        in.readStringList(stickerList);
        this.customerName = data[0];
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeStringArray(new String[] {this.customerName});
        dest.writeStringList(this.stickerList);
    }

    public static final Parcelable.Creator CREATOR = new Creator() {
        @Override
        public Object createFromParcel(Parcel source) {
            return new Sticker(source);
        }

        @Override
        public Object[] newArray(int size) {
            return new Sticker[size];
        }
    };
}
