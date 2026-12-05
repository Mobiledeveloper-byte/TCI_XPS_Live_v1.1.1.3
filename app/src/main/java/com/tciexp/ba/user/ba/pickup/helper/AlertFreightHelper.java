package com.tciexp.ba.user.ba.pickup.helper;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.Intent;
import android.os.AsyncTask;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.tciexp.ba.R;
import com.tciexp.ba.commons.MethodsConstants;
import com.tciexp.ba.user.ba.pickup.AlertFreightHelpActivity;
import com.tciexp.ba.user.ba.pickup.model.AlertFreightHelpModel;
import com.tciexp.ba.util.CRMSoapCall;
import com.tciexp.ba.util.Util;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

/**
 * Created by IT_NAVDEEP on 10/11/2017.
 */

public class AlertFreightHelper {
    private static final String TAG = "AlertFreightHelper";
    public static final int REQUEST_FREIGHT_HELP_RESULT = 21;
    //    private final String NAME = "NAME";
//    private final String VALUE = "VALUE";
    private Context context;
    private AlertFreightHelpModel model = new AlertFreightHelpModel();
    private EditText frt, totFrt;
    private String declaredVAL, pin, pckts, chrgWeight, cod, risk, docketNo, bkgBrn, dlyBrn, tbbFlag;
    private int basisId;

    public AlertFreightHelper(Context context, EditText frt, EditText totFrt, String declaredVAL,
                              String pin, String pckts, String chrgWeight, String cod,
                              String risk, int basisId, String docketNo, String bkgBrn,
                              String dlyBrn, String tbbFlag) {
        this.context = context;
        this.frt = frt;
        this.totFrt = totFrt;
        this.declaredVAL = declaredVAL;
        this.pin = pin;
        this.pckts = pckts;
        this.chrgWeight = chrgWeight;
        this.cod = cod;
        this.risk = risk;
        this.basisId = basisId;
        this.docketNo = docketNo;
        this.bkgBrn = bkgBrn;
        this.dlyBrn = dlyBrn;
        this.tbbFlag = tbbFlag;

//        alertFreightHelp();

        new FreightHelpAsync().execute();
    }

/*    public void alertFreightHelp() {
        View root = LayoutInflater.from(context).inflate(R.layout.alert_pickup_freight, null);
        final TextView freight = (TextView) root.findViewById(R.id.txt_title_freight);
        final TextView fuelCharge = (TextView) root.findViewById(R.id.txt_title_fuel_surcharge);
        final TextView dwbCharge = (TextView) root.findViewById(R.id.txt_title_dwb_charge);
        final TextView fov = (TextView) root.findViewById(R.id.txt_title_fov);
        final TextView handling = (TextView) root.findViewById(R.id.txt_title_handling_charge);
        final TextView fod = (TextView) root.findViewById(R.id.txt_title_fod_charge);
        final TextView cod = (TextView) root.findViewById(R.id.txt_title_cod_charge);
        final TextView oda = (TextView) root.findViewById(R.id.txt_title_oda_charge);
        final TextView ngt = (TextView) root.findViewById(R.id.txt_title_ngt_charge);
        final TextView total = (TextView) root.findViewById(R.id.txt_title_total);

        FreightHelpAdapter adapter = new FreightHelpAdapter(context);
        AlertDialog.Builder alert = new AlertDialog.Builder(context);
//            alert.setTitle("Select Customer");
        View view = LayoutInflater.from(context).inflate(R.layout.alert_pickup_freight, null);
        alert.setCustomTitle(view);
        alert.setAdapter(adapter, null);

        alert.setMessage("GST extra Applicable*");

        alert.setPositiveButton("OK", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                dialog.dismiss();

                freight.setText(model.getFrt());
                fuelCharge.setText(model.getFuelSurChrg());
                dwbCharge.setText(model.getDwbChrg());
                fov.setText(model.getFov());
                handling.setText(model.getHandling());
                fod.setText(model.getFod());
                cod.setText(model.getCod());
                oda.setText(model.getOda());
                ngt.setText(model.getNgt());
                total.setText(model.getTotal());

                //  Set Pickup Freight
//                frt.setText(model.getFrt());
//                totFrt.setText();

                frt.setText("200");
                totFrt.setText("500");
            }
        });
        alert.show();
    }*/

    class FreightHelpAsync extends AsyncTask<Void, Void, ArrayList<HashMap<String, String>>> {
        String StringUrl = Util.TestURL(context);
        final String NAMESPACE = "http://tempuri.org/";
        final String METHOD = MethodsConstants.METHOD_FREIGHT_HELPER_ENQUIRY;
        Exception error = null;
        String IS_SUCCESS = "";
        ArrayList<HashMap<String, String>> style = new ArrayList<>();
        private ProgressDialog pd;

        @Override
        protected void onPreExecute() {
            pd = new ProgressDialog(context);
            pd.setCancelable(false);
            pd.setMessage("Loading..Please wait");
            pd.show();
        }

        @Override
        protected ArrayList<HashMap<String, String>> doInBackground(Void... params) {
            ArrayList<HashMap<String, String>> result = new ArrayList<>();
            try {
                HashMap<String, String> param = new HashMap<>();
                param.put("Docketno", docketNo);
                param.put("BkgBrn", bkgBrn);
                param.put("DlyBrn", dlyBrn);
                param.put("DeclareValue", declaredVAL);
                param.put("Pincode", pin);
                param.put("Risk", risk);
                param.put("Pkts", pckts);
                param.put("Chgwt", chrgWeight);
                param.put("CodFlag", cod);
                param.put("Basis", String.valueOf(basisId));
                param.put("Tbb_Flag", tbbFlag);

                CRMSoapCall request = new CRMSoapCall();
                String responseStr = request.SoapCallingSTR(StringUrl, METHOD, NAMESPACE, param);

                ///////////////////////////////
                JSONObject respObj = new JSONObject(responseStr);
                IS_SUCCESS = respObj.getString("FLAG");
                String respStr = respObj.getString("FINAL");
                //////////////////////////////

                JSONArray resultArr = new JSONArray(respStr);
                int len = resultArr.length();
                for (int i = 0; i < len; i++) {
                    JSONObject resultObj = resultArr.getJSONObject(i);
                    String key = resultObj.getString("NAME");
                    String val = resultObj.getString("VALUE");

                    String style_name = resultObj.getString("STYLE_NAME");
                    String style_value = resultObj.getString("STYLE_VALUE");

                    HashMap<String, String> response = new HashMap<>();
                    response.put(key, val);
                    result.add(response);

                    HashMap<String, String> styleMap = new HashMap<>();
                    styleMap.put("STYLE_NAME", style_name);
                    styleMap.put("STYLE_VALUE", style_value);
                    style.add(styleMap);
                }
            } catch (Exception e) {
                e.printStackTrace();
                error = e;
            }
            return result;
        }

        @Override
        protected void onPostExecute(ArrayList<HashMap<String, String>> result) {
            if (pd != null) {
                pd.dismiss();
            }
            if (result != null) {
                if (error == null) {
//                    new FreightAlertAdapter(((Activity) context), result);
//                    alertFreightDocketDtls(result);

                    Intent alertFreightHelp = new Intent(context, AlertFreightHelpActivity.class);
                    alertFreightHelp.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                    alertFreightHelp.putExtra("result", result);
                    alertFreightHelp.putExtra("style", style);
                    ((Activity) context).startActivityForResult(alertFreightHelp, REQUEST_FREIGHT_HELP_RESULT);
                } else {
                    String msg = context.getResources().getString(R.string.alert_someting_wrong);
                    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show();
                }

//                    String status = resultArr.getString("SUCCESS");
//                    if (status.equals("TRUE")) {
//
//                    } else {
//
//                    }
            } else {
                String msg = context.getResources().getString(R.string.alert_msg_server_error);
                Util.showAlertMessage(context, "", msg, 0);
            }
        }
    }


    public class FreightAlertAdapter extends BaseAdapter {

        private Activity activity;
        private ArrayList<HashMap<String, String>> data;
        private LayoutInflater inflater = null;
        int size, totalStops;

        //  public ImageLoader imageLoader;

        public FreightAlertAdapter(Activity a, ArrayList<HashMap<String, String>> result) {
            activity = a;
            data = result;
            size = data.size();
            inflater = (LayoutInflater) activity.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
        }

        @Override
        public int getCount() {
            return data.size();
        }

        @Override
        public Object getItem(int position) {
            return null;
        }

        @Override
        public long getItemId(int position) {
            return 0;
        }

        @Override
        public int getItemViewType(int position) {
            return 0;
        }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            View vi = convertView;
            if (convertView == null)
                vi = LayoutInflater.from(context).inflate(R.layout.freightitem_xps, parent, false);
//                vi = inflater.inflate(R.layout.alert_pickup_customers_row, null);
            //LinearLayout ll=(LinearLayout)vi.findViewById(R.id.llchange);
            TextView third = (TextView) vi.findViewById(R.id.third);
            TextView fourth = (TextView) vi.findViewById(R.id.fourth);

            HashMap<String, String> keyVal = data.get(position);

            if (!keyVal.isEmpty()) {
                Iterator itr = keyVal.entrySet().iterator();
                while (itr.hasNext()) {
                    Map.Entry entry = (Map.Entry) itr.next();
                    String key = (String) entry.getKey();
                    String val = (String) entry.getValue();

                    if (!val.contains("*")) {
//                        third.setBackgroundColor(Color.WHITE);
//                        fourth.setBackgroundColor(Color.WHITE);
                        third.setText(key);
                        fourth.setText(val);
                    } else {
                        // hide visibility otherwise, a blank layout/row taking space
//                        vi.setVisibility(View.GONE);

//                        vi.setBackground(null);
                        TextView footer = new TextView(context);
                        footer.setText(val);
                        LinearLayout.LayoutParams params = new
                                LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT,
                                50);
                        vi.setLayoutParams(params);
                    }
                }
            }
            return vi;
        }
    }


    public void alertFreightDocketDtls(ArrayList<HashMap<String, String>> result) {
        // GST extra applicable * (Key-val)
        String spclKey = "";
        FreightAlertAdapter adapter = new FreightAlertAdapter((Activity) context, result);
        AlertDialog.Builder alert = new AlertDialog.Builder(context);
//            alert.setTitle("Select Customer");
        View view = LayoutInflater.from(context).inflate(R.layout.freightitem_xps, null);
        alert.setCustomTitle(view);
        alert.setAdapter(adapter, null);
        // Dont uncomment below.We cannot set msg here, if we try to set msg.customTitle view will lost
//        alert.setMessage("GST extra**");

/*        alert.setPositiveButton("OK", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                dialog.dismiss();
            }
        });
        alert.show();*/
    }
}
