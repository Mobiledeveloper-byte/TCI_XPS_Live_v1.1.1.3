package com.tciexp.ba.user.ba.pickup.pickup_proposed;

import androidx.databinding.BaseObservable;
import androidx.databinding.Bindable;
import android.util.Log;
import android.widget.Toast;

import com.tciexp.ba.BR;

import java.io.Serializable;

public class PickupChargesModel extends BaseObservable implements Serializable {
    private static final String TAG = "PickupChargesModel";
    private String freight = "", fuelSurcharge = "", dktBasic = "", fov = "", handling = "",
            fodServiceable = "", codServiceable = "", oda = "", misc = "",subTotalWoFsc = "0.0", subPer = "0.0", subTotal = "0.0",
            gst = "0.0", grandTotal = "0.0", gstPercentage = "", odaDiscount = "0", chargeWt = "0",
            tdsAmount = "0", receivedAmt = "0", ngt = "0", sdc = "0", dacc = "0", amount = "",amounts="";

    private String ratePerKg = "0";

    private String oldFuelChg = "0", oldDktBasic = "0", oldFov = "0", oldHandling = "0",
            oldFodServicable = "0", oldCodServicable = "0", oldOda = "0", oldMisc = "0",
            oldOdaDiscount = "0", maxTds = "2", oldNgt = "0", oldSdc = "0", oldDacc = "0";

//    private int maxTds = 2;

    private boolean isDiscountApplied = false;

    @Bindable
    public String getFreight() {
        return freight == null || freight.isEmpty() ? "0" : freight;
    }


    /*@Bindable
    public String getFreight() {
        if(fuelSurcharge.contains("B") || fuelSurcharge.contains("T")){
            String[] parts = fuelSurcharge.split("-");
            double amount = 0;
            String secondPart = "";
            String thirdPart = "";
            try {
                amount = Double.parseDouble(parts[0]);
                if (parts.length > 1) {
                    secondPart = parts[1];
                    if (parts.length > 2) {
                        thirdPart = parts[2];
                        Log.d(TAG, "third_partPerdd: " + thirdPart);
                    }
                }
            } catch (NumberFormatException e) {
                // Handle invalid input string here
                return "Invalid fuel surcharge";
            }
            String temp = thirdPart;
            thirdPart = freight;
            freight = temp;
//            Log.d(TAG, "MyCal_: " + temp);
//            Log.d(TAG, "MyCals_: " + thirdPart);
            Log.d(TAG, "MyCalss_: " + freight);
            return freight;
        }
//        else{
        return String.valueOf(freight);
    }
//    }*/

    @Bindable
    public String getFuelSurcharge() {
        return fuelSurcharge ;
    }
    @Bindable
    public String getFuelSurcharges() {
        // Copy the value of fuelSurcharge to a new variable
        String copiedValue = new String(fuelSurcharge);
        Log.d(TAG, "cond_partPer: " + copiedValue);

        // Perform split operation on the copied variable
        String[] parts = copiedValue.split("-");

        double amounts = 0;
        String secondPart = "";
        try {
            amounts = Double.parseDouble(parts[0]);
            if (parts.length > 1) {
                secondPart = parts[1];
            }
        } catch (NumberFormatException e) {
            // Handle invalid input string here
            return "0";
        }

        // Further processing with the split values

        return (amounts + secondPart);
    }

    @Bindable
    public String getDktBasic() {
        return dktBasic;
    }

    @Bindable
    public String getFov() {
        return fov;
    }

    @Bindable
    public String getHandling() {
        return handling;
    }

    @Bindable
    public String getNgt() {
        return ngt;
    }

    @Bindable
    public String getSdc() {
        return sdc;
    }

    @Bindable
    public String getDacc() {
        return dacc;
    }

    @Bindable
    public String getFodServiceable() {
        return fodServiceable;
    }

    @Bindable
    public String getCodServiceable() {
        return codServiceable;
    }

    @Bindable
    public String getOda() {
        return oda;
    }

    @Bindable
    public String getMisc() {
        return misc;
    }

    @Bindable
    public String getGst() {
        gst = String.valueOf((float)(Double.valueOf(subTotal) * 0.18));
        return gst;
//        return gst = String.valueOf((float) roundoffToTwoDigits(Double.valueOf(grandTotal) -
//                Double.valueOf(subTotal)));
    }

    @Bindable
    public String getGstPercentage() {
        return gstPercentage;
    }

    @Bindable
    public String getOdaDiscount() {
        return odaDiscount;
    }

    @Bindable
    public String getTdsAmount() {
        return tdsAmount;
    }

    @Bindable
    public String getReceivedAmt() {
        String tdsVal = tdsAmount.isEmpty() || tdsAmount.equals(".") ? "0" : tdsAmount;

        receivedAmt = String.valueOf((int) Math.ceil(roundoffToTwoDigits(Double.valueOf(grandTotal) -
                Double.valueOf(tdsVal))));
        return receivedAmt;
    }

    public String getOldFuelChg() {
        return oldFuelChg;
    }

    public String getOldDktBasic() {
        return oldDktBasic;
    }

    public String getOldFov() {
        return oldFov;
    }

    public String getOldHandling() {
        return oldHandling;
    }

    public String getOldFodServicable() {
        return oldFodServicable;
    }

    public String getOldCodServicable() {
        return oldCodServicable;
    }

    public String getOldOda() {
        return oldOda;
    }

    public String getOldMisc() {
        return oldMisc;
    }

    public String getOldOdaDiscount() {
        return oldOdaDiscount;
    }

    public String getOldNgt() {
        return oldNgt;
    }

    public String getOldSdc() {
        return oldSdc;
    }

    public String getOldDacc() {
        return oldDacc;
    }

    public String getMaxTds() {
        double subTot = Double.valueOf(subTotal);
        double maxTdsVal = Double.valueOf(maxTds);

        return String.valueOf((int) Math.ceil(subTot * maxTdsVal / 100));
    }

    @Bindable
    public String getSubTotalWoFsc() {
        return subTotalWoFsc == null ? "0" : subTotalWoFsc;
    }


    private void calculateSubTotalWoFsc() {

        double total =
                safeParse(freight) +
                        safeParse(dktBasic) +
                        safeParse(fov) +
                        safeParse(handling) +
                        safeParse(fodServiceable) +
                        safeParse(codServiceable) +
                        safeParse(oda) +
                        safeParse(misc) +
                        safeParse(sdc) +
                        safeParse(dacc) +
                        safeParse(ngt);

        subTotalWoFsc = String.valueOf((int) roundoffToTwoDigits(total));

        notifyPropertyChanged(BR.subTotalWoFsc);

        // Recalculate fuel because subtotal changed
        calculateSubPer();
    }



    private double safeParse(String value) {
        if (value == null || value.trim().isEmpty() || value.equals(".")) {
            return 0.0;
        }

        try {
            return Double.parseDouble(value.trim());
        } catch (NumberFormatException e) {
            return 0.0;   // If invalid string like "Invalid fuel surcharge"
        }
    }


    /*@Bindable
    public String getSubPer() {

        String subtotalFSC = subTotalWoFsc.isEmpty() || subTotalWoFsc.equals(".") ? "0" : subTotalWoFsc;
        String freightVal = freight.isEmpty() || freight.equals(".") ? "0" : freight;

        if (fuelSurcharge == null || fuelSurcharge.isEmpty()) {
            return "0";
        }

        String[] parts = fuelSurcharge.split("-");

        if (parts.length < 2) {
            return "0"; // invalid format
        }

        try {
            double percentage = Double.parseDouble(parts[0]); // 5 or 55
            String type = parts[1]; // B or T

            if ("B".equals(type)) {
                subPer = String.valueOf(
                        Double.parseDouble(freightVal) * percentage / 100
                );
            } else if ("T".equals(type)) {
                subPer = String.valueOf(
                        Double.parseDouble(subtotalFSC) * percentage / 100
                );
            }

            notifyPropertyChanged(BR.subTotal);
            return subPer;

        } catch (NumberFormatException e) {
            return "0";
        }
    }*/


    @Bindable
    public String getSubPer() {
        return subPer == null ? "0" : subPer;
    }




    public void setSubPer(String subPer) {
        this.subPer = subPer;
        notifyPropertyChanged(BR.subPer);
    }



    @Bindable
    public String getSubTotal() {
        String subtotalFSC = subTotalWoFsc.isEmpty() || subTotalWoFsc.equals(".") ? "0" : subTotalWoFsc;
        String fuelSurchargeVal = subPer.isEmpty() || subPer.equals(".") ? "0" : subPer;

        subTotal = String.valueOf((float) roundoffToTwoDigits(Double.valueOf(subtotalFSC) + Double.valueOf(fuelSurchargeVal)));
        notifyPropertyChanged(BR.subTotalWoFsc);
        notifyPropertyChanged(BR.subPer);
        notifyPropertyChanged(BR.grandTotal);
        notifyPropertyChanged(BR.ratePerKg);
        notifyPropertyChanged(BR.freight);
        return subTotal;
    }



    @Bindable
    public String getGrandTotal() {
        if (!subTotal.isEmpty()) {
            double subTot = Double.valueOf(subTotal);
            int percentage = Integer.valueOf(gstPercentage);
            // Log.d("gstPercentage=>",gstPercentage);
            double grandTot = subTot + (subTot * (percentage) / 100);
            // TDS Logic
//            int tds =  Integer.valueOf(tdsAmount);
//            if (tds > 0)
//            grandTot = grandTot - (subTot - tdsAmount / 100
            grandTotal = String.valueOf((int) Math.ceil(roundoffToTwoDigits(grandTot)));
        }
        notifyPropertyChanged(BR.gst);
        notifyPropertyChanged(BR.receivedAmt);
        return grandTotal;
    }

    @Bindable
    public String getRatePerKg() {
        try {
            double subtotal = Double.parseDouble(subTotal == null || subTotal.isEmpty() ? "0" : subTotal);
            double ODA = Double.parseDouble(oda == null || oda.isEmpty() ? "0" : oda);
            double weight = Double.parseDouble(chargeWt == null || chargeWt.isEmpty() ? "0" : chargeWt);

            // Avoid division by zero
            if (weight == 0) {
                return "0";
            }

            double result = (subtotal - ODA) / weight;
            return String.valueOf(roundoffToTwoDigits(result));

        } catch (Exception e) {
            e.printStackTrace();
            return "0";
        }
    }



    /*private void calculateSubPer() {
        String subtotalFSC = subTotalWoFsc.isEmpty() ? "0" : subTotalWoFsc;
        String freightVal = freight.isEmpty() ? "0" : freight;

        String[] parts = fuelSurcharge.split("-");
        double amount = 0;
        String secondPart = "";
        try {
            amount = Double.parseDouble(parts[0]);
            if (parts.length > 1) secondPart = parts[1];
        } catch (NumberFormatException e) {
            subPer = "0";
            return;
        }

        if ("B".equals(secondPart)) {
            subPer = String.valueOf((Double.valueOf(freightVal) * amount / 100));
        } else {
            subPer = String.valueOf((Double.valueOf(subtotalFSC) * amount / 100));
        }
    }*/

    private void calculateSubPer() {

        String subtotalFSC = (subTotalWoFsc == null || subTotalWoFsc.isEmpty()) ? "0" : subTotalWoFsc;
        String freightVal  = (freight == null || freight.isEmpty()) ? "0" : freight;

        if (fuelSurcharge == null || fuelSurcharge.trim().isEmpty()) {
            subPer = "0";
            return;
        }

        try {

            double percentage;
            double baseAmount;

            // CASE 1 → "55"
            if (!fuelSurcharge.contains("-")) {

                percentage = Double.parseDouble(fuelSurcharge.trim());
                baseAmount = Double.parseDouble(subtotalFSC);
            }

            // CASE 2 → "30-B-500" OR "50-T-1500"
            else {

                String[] parts = fuelSurcharge.split("-");

                percentage = Double.parseDouble(parts[0]);
                String type = parts.length > 1 ? parts[1] : "";

                if (parts.length > 2 && !parts[2].isEmpty()) {
                    freightVal = parts[2].trim();
                    freight = freightVal;   // update freight
                }

                if ("B".equalsIgnoreCase(type)) {
                    baseAmount = Double.parseDouble(freightVal);
                } else {   // T or anything else
                    baseAmount = Double.parseDouble(subtotalFSC);
                }
            }

            subPer = String.valueOf(baseAmount * percentage / 100);

            Log.d(TAG, "FINAL SUBPER: " + subPer);

        } catch (Exception e) {
            subPer = "0";
        }
    }



    private void calculateSubTotal() {
        String subtotalFSC = subTotalWoFsc.isEmpty() ? "0" : subTotalWoFsc;
        String fuelSurchargeVal = subPer.isEmpty() ? "0" : subPer;
        subTotal = String.valueOf(
                roundoffToTwoDigits(Double.valueOf(subtotalFSC) + Double.valueOf(fuelSurchargeVal))
        );
    }

    private void calculateGrandTotal() {
        String gstVal = gst.isEmpty() ? "0" : gst;
        String subtotalVal = subTotal.isEmpty() ? "0" : subTotal;
        grandTotal = String.valueOf(
                roundoffToTwoDigits(Double.valueOf(gstVal) + Double.valueOf(subtotalVal))
        );
    }


    public String getChargeWt() {
        return chargeWt == null || chargeWt.isEmpty() ? "0" : chargeWt;
    }

    public void setChargeWt(String chargeWT){
        this.chargeWt = chargeWT;
    }

    /**************** SETTERS ******************/

    public void setFreight(String freight) {

        this.freight = freight;

        calculateSubTotalWoFsc();

        notifyPropertyChanged(BR.freight);
    }


    public void setFuelSurcharge(String fuelSurcharge) {

        Log.d(TAG, "API fuelSurcharge received: " + fuelSurcharge);

        this.fuelSurcharge = fuelSurcharge;

        notifyPropertyChanged(BR.fuelSurcharge);
        notifyPropertyChanged(BR.freight);
        notifyPropertyChanged(BR.subPer);
        notifyPropertyChanged(BR.subTotal);
    }






    /*public void setFuelSurcharges(String fuelSurcharge) {
        Log.d(TAG, "API fuelSurcharge received: " + fuelSurcharge);

        this.fuelSurcharge = fuelSurcharge;

        if (fuelSurcharge != null && fuelSurcharge.contains("-")) {

            String[] parts = fuelSurcharge.split("-");

            if (parts.length >= 3) {
                this.freight = parts[2];   // ✅ 500
                Log.d(TAG, "Freight set to: " + freight);
            } else {
                this.freight = "0";
            }

        } else {
            this.freight = "0";
        }

        notifyPropertyChanged(BR.freight);
    }*/


    public void setDktBasic(String dktBasic) {
        this.dktBasic = dktBasic;
        calculateSubTotalWoFsc();
        notifyPropertyChanged(BR.dktBasic);
        notifyPropertyChanged(BR.subTotalWoFsc);
        notifyPropertyChanged(BR.fuelSurcharge);
        notifyPropertyChanged(BR.subTotal);
//        notifyPropertyChanged(BR.subPer);
    }

    public void setFov(String fov) {
        this.fov = fov;
        calculateSubTotalWoFsc();
        notifyPropertyChanged(BR.fov);
        notifyPropertyChanged(BR.subTotalWoFsc);
        notifyPropertyChanged(BR.subTotal);
        notifyPropertyChanged(BR.fuelSurcharge);
    }

    public void setHandling(String handling) {
        this.handling = handling;
        calculateSubTotalWoFsc();
        notifyPropertyChanged(BR.handling);
        notifyPropertyChanged(BR.subTotalWoFsc);
        notifyPropertyChanged(BR.subTotal);
        notifyPropertyChanged(BR.fuelSurcharge);
    }

    public void setFodServiceable(String fodServiceable) {
        this.fodServiceable = fodServiceable;
        calculateSubTotalWoFsc();
        notifyPropertyChanged(BR.fodServiceable);
        notifyPropertyChanged(BR.subTotalWoFsc);
        notifyPropertyChanged(BR.subTotal);
        notifyPropertyChanged(BR.fuelSurcharge);
    }

    public void setCodServiceable(String codServiceable) {
        this.codServiceable = codServiceable;
        calculateSubTotalWoFsc();
        notifyPropertyChanged(BR.codServiceable);
        notifyPropertyChanged(BR.subTotalWoFsc);
        notifyPropertyChanged(BR.subTotal);
        notifyPropertyChanged(BR.fuelSurcharge);
    }

    public void setOda(String oda) {
        this.oda = oda;
//        double odaDiscnt = Double.valueOf(odaDiscount);
//        double odaValue = Double.valueOf(oda.isEmpty() || oda.equals(".") ? "0" : oda);
//        if (!isDiscountApplied) {
//            if (odaValue > 0) {
//                double val = odaValue - (odaValue * odaDiscnt / 100);
//                this.oda = "" + (int) Math.ceil(val);
//                isDiscountApplied = true;
//            }
//        }
        calculateSubTotalWoFsc();
        notifyPropertyChanged(BR.oda);
        notifyPropertyChanged(BR.subTotalWoFsc);
        notifyPropertyChanged(BR.subTotal);
        notifyPropertyChanged(BR.fuelSurcharge);
    }

    public void setMisc(String misc) {
        this.misc = misc;
        calculateSubTotalWoFsc();
        notifyPropertyChanged(BR.misc);
        notifyPropertyChanged(BR.subTotalWoFsc);
        notifyPropertyChanged(BR.subTotal);
        notifyPropertyChanged(BR.fuelSurcharge);
        //Log.d(TAG, "setMisc: ======> " + toString());
    }

//    public void setSubTotal(String subTotal) {
//        this.subTotal = subTotal;
//        notifyPropertyChanged(BR.subTotal);
//        notifyPropertyChanged(BR.subTotalWoFsc);
//    }

    public void setGstPercentage(String gstPercentage) {
        this.gstPercentage = gstPercentage;
        notifyPropertyChanged(BR.gstPercentage);
        notifyPropertyChanged(BR.subTotal);
    }

    public void setOdaDiscount(String odaDiscount) {
        this.odaDiscount = odaDiscount;
        notifyPropertyChanged(BR.odaDiscount);
    }

    public void setNgt(String ngt) {
        this.ngt = ngt;
        calculateSubTotalWoFsc();
        notifyPropertyChanged(BR.ngt);
        notifyPropertyChanged(BR.subTotalWoFsc);
        notifyPropertyChanged(BR.subTotal);
        notifyPropertyChanged(BR.fuelSurcharge);
    }

    public void setSdc(String sdc) {
        this.sdc = sdc;
        calculateSubTotalWoFsc();
        notifyPropertyChanged(BR.sdc);
        notifyPropertyChanged(BR.subTotalWoFsc);
        notifyPropertyChanged(BR.subTotal);
        notifyPropertyChanged(BR.fuelSurcharge);
    }

    public void setDacc(String dacc) {
        this.dacc = dacc;
        calculateSubTotalWoFsc();
        notifyPropertyChanged(BR.dacc);
        notifyPropertyChanged(BR.subTotalWoFsc);
        notifyPropertyChanged(BR.subTotal);
        notifyPropertyChanged(BR.fuelSurcharge);
    }

    public void setTdsAmount(String tdsAmount) {
        this.tdsAmount = tdsAmount;
        notifyPropertyChanged(BR.tdsAmount);
        notifyPropertyChanged(BR.receivedAmt);
    }

    public void setReceivedAmt(String receivedAmt) {
        this.receivedAmt = receivedAmt;
    }

    public void setOldFuelChg(String oldFuelChg) {
        this.oldFuelChg = oldFuelChg;
    }

    public void setOldDktBasic(String oldDktBasic) {
        this.oldDktBasic = oldDktBasic;
    }

    public void setOldFov(String oldFov) {
        this.oldFov = oldFov;
    }

    public void setOldHandling(String oldHandling) {
        this.oldHandling = oldHandling;
    }

    public void setOldFodServicable(String oldFodServicable) {
        this.oldFodServicable = oldFodServicable;
    }

    public void setOldCodServicable(String oldCodServicable) {
        this.oldCodServicable = oldCodServicable;
    }

    public void setOldOda(String oldOda) {
        this.oldOda = oldOda;
        double odaDiscnt = Double.valueOf(oldOdaDiscount);
        double odaValue = Double.valueOf(oldOda.isEmpty() || oldOda.equals(".") ? "0" : oldOda);
        if (odaValue > 0) {
            double val = odaValue - (odaValue * odaDiscnt / 100);
            this.oldOda = "" + (int) Math.ceil(val);
        }
    }

    public void setOldOdaDiscount(String oldOdaDiscount) {
        this.oldOdaDiscount = oldOdaDiscount;
    }

    public void setOldMisc(String oldMisc) {
        this.oldMisc = oldMisc;
    }

    public void setOldNgt(String oldNgt) {
        this.oldNgt = oldNgt;
    }

    public void setOldSdc(String oldSdc) {
        this.oldSdc = oldSdc;
    }

    public void setOldDacc(String oldDacc) {
        this.oldDacc = oldDacc;
    }

    @Override
    public String toString() {
        return "PickupChargesModel{" +
                "freight=" + freight +
                ", fuelSurcharge=" + fuelSurcharge +
                ", dktBasic=" + dktBasic +
                ", fov=" + fov +
                ", handling=" + handling +
                ", fodServiceable=" + fodServiceable +
                ", codServiceable=" + codServiceable +
                ", oda=" + oda +
                ", misc=" + misc +
                ", subTotalWoFsc=" + subTotalWoFsc +
                ", subPer=" + subPer +
                ", subTotal=" + subTotal +
                ", grandTotal=" + grandTotal +
                ", tds=" + tdsAmount +
                ", receivedAmt=" + receivedAmt +
                '}';
    }

    private double roundoffToTwoDigits(double val) {
        return (double) Math.round(val * 100) / 100;
    }
}
