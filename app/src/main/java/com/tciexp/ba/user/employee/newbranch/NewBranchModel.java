package com.tciexp.ba.user.employee.newbranch;

/**
 * Created by IT_NAVDEEP on 7/17/2017.
 */

public class NewBranchModel {
    private boolean isSelected = false;
    private int position;

    public NewBranchModel() {
    }

    public int getPosition() {
        return position;
    }

    public void setPosition(int position) {
        this.position = position;
    }

    public boolean isSelected() {
        return isSelected;
    }

    public void setSelected(boolean selected) {
        isSelected = selected;
    }
}
