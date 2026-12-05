package com.tciexp.ba.user.ba.split_sync;

/**
 * Created by ankur on 8/1/17.
 */

public class SyncOption {
    private String name;
    private int id;
    private boolean isChecked;

    public SyncOption(){

    }

    public SyncOption(int id, String name, boolean isChecked){
        this.id = id;
        this.name = name;
        this.isChecked = isChecked;
    }


    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public boolean isChecked() {
        return isChecked;
    }

    public void setChecked(boolean checked) {
        isChecked = checked;
    }
}
