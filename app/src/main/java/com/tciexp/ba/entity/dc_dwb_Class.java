package com.tciexp.ba.entity;

public class dc_dwb_Class {
    private int id;
    private String firstName;
    private String lastName;
    private String MR_NO;
    private String MR_DT;
    private String MR_AMOUNT;
    private String COMM_AMT;
    private String DWB_BOOKING_BASIS;
    private String ACTUAL_WEIGHT;
    private String CHARGED_WEIGHT;
    private String TOT_PKGS;
    private String TOT_FREIGHT;
    private String COD_YN;
    private String COD_AMT;

    private String CUST_CODE;
    private String CUST_MOBILE;
    private String OTP_VALUE;
    private String CNEEMOBILE_VALUE;
    private String FEEDBACK_VALUE;
    private String DC_DATE_VALUE;
    private String ID_PROOF_Flag;
    private String POD_IMG_Flag;
    private String Wheel_Flag;

    public dc_dwb_Class() {
        this.id = 1;
        this.firstName = "XX";
        this.lastName = "YY";
        this.MR_NO = "mrno";
        this.MR_DT = "mrdt";
        this.MR_AMOUNT = "mramt";
        this.COMM_AMT = "commamt";
        this.DWB_BOOKING_BASIS = "bookingbasis";
        this.ACTUAL_WEIGHT = "actwt";
        this.CHARGED_WEIGHT = "chrgewt";
        this.TOT_PKGS = "totpkg";
        this.TOT_FREIGHT = "totfrt";
        this.COD_YN = "cody1";
        this.COD_AMT = "codamt";

        this.CUST_CODE = "Cust Code";
        this.CUST_MOBILE = "Cust Mobile";
        this.OTP_VALUE = "OTP";
    }

    /**
     * Parameterized constructor
     *
     * @param id
     * @param firstName
     * @param lastName
     */
    public dc_dwb_Class(final int id, final String firstName, final String lastName, final String MR_NO,
                        final String MR_DT,
                        final String MR_AMOUNT,
                        final String COMM_AMT,
                        final String DWB_BOOKING_BASIS,
                        final String ACTUAL_WEIGHT,
                        final String CHARGED_WEIGHT,
                        final String TOT_PKGS,
                        final String TOT_FREIGHT,
                        final String COD_YN,
                        final String COD_AMT,
                        final String CUST_CODE,
                        final String CUST_MOBILE,
                        final String OTP_VALUE,
                        final String CNEEMOBILE_value,
                        final String FEEDBACK_value,
                        final String DC_DATE_value,
                        final String ID_PROOF_Flag,
                        final String POD_IMG_Flag,
                        final String Wheel_Type_Flag
                        ) {
        this.id = id;
        this.firstName = firstName;
        this.lastName = lastName;
        this.MR_NO = MR_NO;
        this.MR_DT = MR_DT;
        this.MR_AMOUNT = MR_AMOUNT;
        this.COMM_AMT = COMM_AMT;
        this.DWB_BOOKING_BASIS = DWB_BOOKING_BASIS;
        this.ACTUAL_WEIGHT = ACTUAL_WEIGHT;
        this.CHARGED_WEIGHT = CHARGED_WEIGHT;
        this.TOT_PKGS = TOT_PKGS;
        this.TOT_FREIGHT = TOT_FREIGHT;
        this.COD_YN = COD_YN;
        this.COD_AMT = COD_AMT;
        this.CUST_CODE = CUST_CODE;
        this.CUST_MOBILE = CUST_MOBILE;
        this.OTP_VALUE = OTP_VALUE;
        this.CNEEMOBILE_VALUE = CNEEMOBILE_value;
        this.FEEDBACK_VALUE = FEEDBACK_value;
        this.DC_DATE_VALUE = DC_DATE_value;
        this.ID_PROOF_Flag = ID_PROOF_Flag;
        this.POD_IMG_Flag = POD_IMG_Flag;
        this.Wheel_Flag = Wheel_Type_Flag;
    }

    /**
     * @return the id
     */
    public int getId() {
        return id;
    }

    /**
     * @param id the id to set
     */
    public void setId(int id) {
        this.id = id;
    }

    /**
     * @return the firstName
     */
    public String getFirstName() {
        return firstName;
    }

    /**
     * @param firstName the firstName to set
     */
    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    /**
     * @return the lastName
     */
    public String getLastName() {
        return lastName;
    }

    /**
     * @param lastName the lastName to set
     */
    public void setLastName(String lastName) {
        this.lastName = lastName;
    }


    public String getMR_NO() {
        return MR_NO;
    }

    /**
     * @param lastName the lastName to set
     */
    public void setMR_NO(String MR_NO) {
        this.MR_NO = MR_NO;
    }

    /////

    public String getMR_DT() {
        return MR_DT;
    }


//	,
//	,,

    public void setMR_DT(String MR_DT) {
        this.MR_DT = MR_DT;
    }

    ///
    public String getMR_AMOUNT() {
        return MR_AMOUNT;
    }

    /**
     * @param lastName the lastName to set
     */
    public void setMR_AMOUNT(String MR_AMOUNT) {
        this.MR_AMOUNT = MR_AMOUNT;
    }

    ///
    public String getCOMM_AMT() {
        return COMM_AMT;
    }

    /**
     * @param lastName the lastName to set
     */
    public void setCOMM_AMT(String COMM_AMT) {
        this.COMM_AMT = COMM_AMT;
    }

    ///
    public String getDWB_BOOKING_BASIS() {
        return DWB_BOOKING_BASIS;
    }

    /**
     * @param lastName the lastName to set
     */
    public void setDWB_BOOKING_BASIS(String DWB_BOOKING_BASIS) {
        this.DWB_BOOKING_BASIS = DWB_BOOKING_BASIS;
    }

    ///
    public String getACTUAL_WEIGHT() {
        return ACTUAL_WEIGHT;
    }

    /**
     * @param lastName the lastName to set
     */
    public void setACTUAL_WEIGHT(String ACTUAL_WEIGHT) {
        this.ACTUAL_WEIGHT = ACTUAL_WEIGHT;
    }

    //
    public String getCHARGED_WEIGHT() {
        return CHARGED_WEIGHT;
    }

    /**
     * @param lastName the lastName to set
     */
    public void setCHARGED_WEIGHT(String CHARGED_WEIGHT) {
        this.CHARGED_WEIGHT = CHARGED_WEIGHT;
    }

    ////	,,,;
    public String getTOT_PKGS() {
        return TOT_PKGS;
    }

    /**
     * @param lastName the lastName to set
     */
    public void setTOT_PKGS(String TOT_PKGS) {
        this.TOT_PKGS = TOT_PKGS;
    }

    //
    public String getTOT_FREIGHT() {
        return TOT_FREIGHT;
    }

    /**
     * @param lastName the lastName to set
     */
    public void setTOT_FREIGHT(String TOT_FREIGHT) {
        this.TOT_FREIGHT = TOT_FREIGHT;
    }

    ///
    public String getCOD_YN() {
        return COD_YN;
    }

    /**
     * @param lastName the lastName to set
     */
    public void setCOD_YN(String COD_YN) {
        this.COD_YN = COD_YN;
    }

    //
    public String getCOD_AMT() {
        return COD_AMT;
    }

    /**
     * @param lastName the lastName to set
     */
    public void setCOD_AMT(String COD_AMT) {
        this.COD_AMT = COD_AMT;
    }


    @Override
    public String toString() {
        return "NameVO [id=" + id + ", firstName=" + firstName + ", lastName="
                + lastName + ", MR_NO=" + MR_NO +
                ", MR_DT1=" + MR_DT + ", MR_AMOUNT1=" + MR_AMOUNT + ", COMM_AMT1=" + COMM_AMT +
                ", DWB_BOOKING_BASIS1=" + DWB_BOOKING_BASIS + ", ACTUAL_WEIGHT1=" + ACTUAL_WEIGHT +
                ", CHARGED_WEIGHT1=" + CHARGED_WEIGHT +
                ", TOT_PKGS1=" + TOT_PKGS + ", TOT_FREIGHT1=" + TOT_FREIGHT +
                ", COD_YN1=" + COD_YN + ", COD_AMT1=" + COD_AMT +
                ", CUST_CODE=" + CUST_CODE + ", CUST_MOBILE=" + CUST_MOBILE +
                "]";
    }

    public String getCUST_CODE() {
        return CUST_CODE;
    }

    public void setCUST_CODE(String CUST_CODE) {
        this.CUST_CODE = CUST_CODE;
    }

    public String getCUST_MOBILE() {
        return CUST_MOBILE;
    }

    public void setCUST_MOBILE(String CUST_MOBILE) {
        this.CUST_MOBILE = CUST_MOBILE;
    }

    public String getOTP_VALUE() {
        return OTP_VALUE;
    }

    public void setOTP_VALUE(String OTP_VALUE) {
        this.OTP_VALUE = OTP_VALUE;
    }

    public String getCNEEMOBILE_VALUE() {
        return CNEEMOBILE_VALUE;
    }

    public void setCNEEMOBILE_VALUE(String CNEEMOBILE_VALUE) {
        this.CNEEMOBILE_VALUE = CNEEMOBILE_VALUE;
    }

    public String getFEEDBACK_VALUE() {
        return FEEDBACK_VALUE;
    }

    public void setFEEDBACK_VALUE(String FEEDBACK_VALUE) {
        this.FEEDBACK_VALUE = FEEDBACK_VALUE;
    }

    public String getDC_DATE_VALUE() {
        return DC_DATE_VALUE;
    }

    public void setDC_DATE_VALUE(String DC_DATE_VALUE) {
        this.DC_DATE_VALUE = DC_DATE_VALUE;
    }

    public String getID_PROOF_Flag() {
        return ID_PROOF_Flag;
    }

    public void setID_PROOF_Flag(String ID_PROOF_Flag) {
        this.ID_PROOF_Flag = ID_PROOF_Flag;
    }

    public String getPOD_IMG_Flag() {
        return POD_IMG_Flag;
    }

    public void setPOD_IMG_Flag(String POD_IMG_Flag) {
        this.POD_IMG_Flag = POD_IMG_Flag;
    }

    public String getWheel_Flag() {
        return Wheel_Flag;
    }

    public void setWheel_Flag(String Wheel_Flag) {
        this.Wheel_Flag = Wheel_Flag;
    }
}

