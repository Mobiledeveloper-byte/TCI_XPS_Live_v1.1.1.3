package com.tciexp.ba.user.employee.credit;

/**
 * Created by IT_NAVDEEP on 6/7/2017.
 */

public class CreditModel {
    private String cmRemarks = "";
    private boolean isSelected = false;
    private String region;
    private String controlling;
    private String branch;
    private String reqDate;
    private String customer;
    private String pan;
    private String remarks;
    private String bkgUptoDate;
    private String message;
    private String creditDays = "0", approvalLevel, requestNo;

    public String getRequestNo() {
        return requestNo;
    }

    public void setRequestNo(String requestNo) {
        this.requestNo = requestNo;
    }

    public String getCreditDays() {
        return creditDays;
    }

    public void setCreditDays(String creditDays) {
        this.creditDays = creditDays;
    }

    public String getApprovalLevel() {
        return approvalLevel;
    }

    public void setApprovalLevel(String approvalLevel) {
        this.approvalLevel = approvalLevel;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getSuccess() {
        return success;
    }

    public void setSuccess(String success) {
        this.success = success;
    }

    private String success;

    public String getRegion() {
        return region;
    }

    public void setRegion(String region) {
        this.region = region;
    }

    public String getControlling() {
        return controlling;
    }

    public void setControlling(String controlling) {
        this.controlling = controlling;
    }

    public String getBranch() {
        return branch;
    }

    public void setBranch(String branch) {
        this.branch = branch;
    }

    public String getReqDate() {
        return reqDate;
    }

    public void setReqDate(String reqDate) {
        this.reqDate = reqDate;
    }

    public String getCustomer() {
        return customer;
    }

    public void setCustomer(String customer) {
        this.customer = customer;
    }

    public String getPan() {
        return pan;
    }

    public void setPan(String pan) {
        this.pan = pan;
    }

    public String getRemarks() {
        return remarks;
    }

    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }

    public String getBkgUptoDate() {
        return bkgUptoDate;
    }

    public void setBkgUptoDate(String bkgUptoDate) {
        this.bkgUptoDate = bkgUptoDate;
    }

    /******************************************************/
    public CreditModel() {}

    public CreditModel(String cmRemarks) {
        this.cmRemarks = cmRemarks;
    }

    public boolean isSelected() {
        return isSelected;
    }

    public void setSelected(boolean selected) {
        isSelected = selected;
    }

    public void setCmRemarks(String cmRemarks) {
        this.cmRemarks = cmRemarks;
    }

    public String getCmRemarks() {
        return cmRemarks;
    }

    /*****************************************************/
}
