package com.tciexp.ba.user.ba.pickup.pickup_proposed;

import android.annotation.SuppressLint;
import android.app.ActionBar;
import android.app.Activity;
import android.app.AlertDialog;
import android.app.ProgressDialog;
import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.AsyncTask;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.View.OnClickListener;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.RadioGroup;
import android.widget.RadioGroup.OnCheckedChangeListener;
import android.widget.TextView;
import android.widget.Toast;

import com.tciexp.ba.R;
import com.tciexp.ba.barcode.tci.xps_main_barcode.CaptureActivity;
import com.tciexp.ba.commons.MethodsConstants;
import com.tciexp.ba.util.CRMSoapCall;
import com.tciexp.ba.util.Util;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.ksoap2.SoapEnvelope;
import org.ksoap2.serialization.PropertyInfo;
import org.ksoap2.serialization.SoapObject;
import org.ksoap2.serialization.SoapSerializationEnvelope;
import org.ksoap2.transport.HttpTransportSE;
import org.xmlpull.v1.XmlPullParserException;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Set;

public class TabProposed extends Activity implements OnClickListener {
    static String String_URL = "";
    String holdedit1;
    LinearLayout pickup_barlayout;
    Context context;
    Button docket, barcode, ok;
    EditText edt1, edt2, editTo;
    String edt1_data;
    int myNum = 0;
    int value = 0;
    int lastvalue = 0;
    int valueTo = 0;
    int lastvalueTo = 0;
    String brc, brcodedatavalue, brCodeDataValueTO;
    int l1 = 0;
    int l2 = 0;
    int l3 = 0;
    int rahul = 0;
    TextView tvt1, numberLabel;
    ListView liststicker;
    LinearLayout ll1, toLinear, fromStickerSeries, ll3, ll4;
    Button barcodeform, barcodeto, btn, clear, btnReturn;
    String custcode = "", docketno = "", name = "", pincode = "", dlystation = "", basis = "", totpkt = "", actwt = "",
            chrgwt = "", totfrt = "", code = "", permit = "", selectstickers = "", codcollectdata = "",
            branchname = "", bacode = "", goodscode = "", divcode = "", isSoftStciker;
    String branchSticker = "", baCodeSticker = "", custCodeStciker = "";
    String codcheck = "Series";
    RadioGroup r1;
    ArrayAdapter<String> arrayAdapter;

    @SuppressLint("NewApi")
    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.tab1);

        context = this;

        String_URL = Util.TestURL(TabProposed.this);// Test

        ActionBar actionBar = getActionBar();

        actionBar.setIcon(R.drawable.tci_express_logo_main);

        actionBar.show();

        actionBar.setDisplayShowTitleEnabled(false);

        actionBar.setBackgroundDrawable(new ColorDrawable(Color
                .parseColor("#FFFFFF")));

        getActionBar().setDisplayHomeAsUpEnabled(true);

        // ll1=(LinearLayout)findViewById(R.id.from_series_Linearlayout_103);
        //
        toLinear = (LinearLayout) findViewById(R.id.to_linear);
        fromStickerSeries = (LinearLayout) findViewById(R.id.ll);

        barcodeto = (Button) findViewById(R.id.btn_bar_picup_to);
        barcodeto.setOnClickListener(this);
        edt1 = (EditText) findViewById(R.id.sereis_101_edit_1);
        editTo = (EditText) findViewById(R.id.edit_to);
        clear = (Button) findViewById(R.id.tab_clear);
        btnReturn = (Button) findViewById(R.id.tab_return);
        btnReturn.setOnClickListener(this);
        clear.setOnClickListener(this);
        barcodeform = (Button) findViewById(R.id.btn_bar_picup_2022);
        numberLabel = (TextView) findViewById(R.id.number_label);
        btn = (Button) findViewById(R.id.btn_ok_2021);

        liststicker = (ListView) findViewById(R.id.sticker_011);

        r1 = (RadioGroup) findViewById(R.id.radiosticker_101);

        // ll1.setVisibility(View.VISIBLE);
        // ll2.setVisibility(View.GONE);
        // ll3.setVisibility(View.GONE);
        try {


            Intent intent = getIntent();
            totpkt = intent.getExtras().getString("totpkt");
            branchSticker = intent.getExtras().getString("branchCode");
            baCodeSticker = intent.getExtras().getString("baCode");
            custCodeStciker = intent.getExtras().getString("custCode");
            isSoftStciker = intent.getExtras().getString("isSoftSticker");

            if (isSoftStciker.equals("Y")) {
                r1.check(R.id.chk_eSticker);

                toLinear.setVisibility(View.GONE);
                fromStickerSeries.setVisibility(View.GONE);
                btn.setVisibility(View.GONE);
                numberLabel.setVisibility(View.GONE);
            }

            btn.setText("Add Packets");
            Log.e("Data", custcode + "/" + docketno + "/" + pincode + "/"
                    + dlystation + "/" + totpkt + "/" + basis + "/" + totfrt + "/"
                    + actwt + "/" + chrgwt + "/" + code + "/" + codcollectdata
                    + "/" + permit + "/" + selectstickers + "/" + name + "/"
                    + branchname + "/" + bacode + "/" + divcode + "/" + goodscode);

        } catch (Exception e) {
            // TODO: handle exception
            totpkt = "5";
        }
        numberLabel.setText(PickupProposedActivity.simplifiedList.size() + "/"
                + Integer.parseInt(totpkt));
        // r1.setOnCheckedChangeListener(new OnCheckedChangeListener()
        // {
        arrayAdapter = new ArrayAdapter<String>(TabProposed.this,
                R.layout.sticker_list, PickupProposedActivity.simplifiedList);

        liststicker.setAdapter(arrayAdapter);

        r1.setOnCheckedChangeListener(new OnCheckedChangeListener() {

            @Override
            public void onCheckedChanged(RadioGroup group, int checkedId) {
                //  NOTE ::
                // Initialize sticker for all...
                PickupProposedActivity.simplifiedList = null;
                PickupProposedActivity.simplifiedList = new ArrayList<String>();

                liststicker.setAdapter(null);

                switch (checkedId) {
                    case R.id.checkBox1_yes_sticker_201:
                        codcheck = "Series";
                        btn.setText("Add " + totpkt + " Packets");
                        // Log.d("codcheck", codcheck);
                        toLinear.setVisibility(View.VISIBLE);
                        fromStickerSeries.setVisibility(View.VISIBLE);
                        btn.setVisibility(View.VISIBLE);
                        numberLabel.setVisibility(View.VISIBLE);
                        editTo.setText("");
                        // e-stciker check
                        PickupProposedActivity.isSoftSticker = "N";
                        break;
                    case R.id.checkBox2_no_sticker_202:
                        codcheck = "Single";
                        btn.setText("Add Single Packet");
                        // Log.d("codcheck", codcheck);
                        toLinear.setVisibility(View.GONE);
                        fromStickerSeries.setVisibility(View.VISIBLE);
                        btn.setVisibility(View.VISIBLE);
                        numberLabel.setVisibility(View.VISIBLE);
                        // e-stciker check
                        PickupProposedActivity.isSoftSticker = "N";
                        break;
                    case R.id.chk_eSticker:
                        codcheck = "e-Sticker";
                        toLinear.setVisibility(View.GONE);
                        fromStickerSeries.setVisibility(View.GONE);
                        btn.setText("Add e-Stickers");
                        btn.setVisibility(View.GONE);
                        numberLabel.setVisibility(View.GONE);
                        // e-stciker check
                        PickupProposedActivity.isSoftSticker = "Y";
                        break;
                }

            }
        });

       editTo.addTextChangedListener(new TextWatcher() {

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                // TODO Auto-generated method stub
                Log.d("editTo", count + "|" + s);
                if (s.length() == 10) {
                    String brcodedatavalue = s.toString();
                    try {
                        String asubstring = brcodedatavalue.substring(0, 9);

                        String hh = brcodedatavalue.substring(9, 10);
                        lastvalue = Integer.parseInt(hh.toString());
                        lastvalueTo = lastvalue;
                        Log.d("l", hh + "|" + asubstring);

                        myNum = Integer.parseInt(asubstring.toString());

                        value = myNum % 7;
                        valueTo= value;
                        Log.e("value", String.valueOf(value));

                        if (value != lastvalue) {
//                            AlertDialog alertDialog = new AlertDialog.Builder(TabProposed.this)
//                                    .create();
//                            alertDialog.setTitle("Error!");
//                            alertDialog.setMessage("Sticker is not valid");
//                            alertDialog.setButton("OK",
//                                    new DialogInterface.OnClickListener() {
//                                        public void onClick(DialogInterface dialog,
//                                                            int which) {
//                                            editTo.setText("");
//                                            dialog.cancel();
//                                        }
//                                    });
//                            alertDialog.show();
                            Toast.makeText(TabProposed.this,"10 digit sticker is not valid",Toast.LENGTH_LONG).show();

                        }
                    }catch (Exception e){
                        e.getMessage();
                    }
                }
                else if (s.length() == 12) {
                    String brcodedatavalue = s.toString();
                    String substring_TE = brcodedatavalue.substring(0, 2);
                    if(substring_TE.equalsIgnoreCase("TE")){
                        String asubstring = brcodedatavalue.substring(2, 11);
                        String hh = brcodedatavalue.substring(11, 12);
                        lastvalue = Integer.parseInt(hh.toString());
                        Log.d("l", hh + "|" + asubstring);

                        myNum = Integer.parseInt(asubstring.toString());

                        value = myNum % 7;

                        Log.e("value", String.valueOf(value));

                        if (value != lastvalue) {
                            AlertDialog alertDialog = new AlertDialog.Builder(TabProposed.this)
                                    .create();
                            alertDialog.setTitle("Error!");
                            alertDialog.setMessage("Sticker is not valid");
                            alertDialog.setButton("OK",
                                    new DialogInterface.OnClickListener() {
                                        public void onClick(DialogInterface dialog,
                                                            int which) {
                                            editTo.setText("");
                                            dialog.cancel();
                                        }
                                    });
                            alertDialog.show();

                        }
                    }
                }
            }

            @Override
            public void beforeTextChanged(CharSequence s, int start, int count,
                                          int after) {
                // TODO Auto-generated method stub

            }

            @Override
            public void afterTextChanged(Editable s) {
                // TODO Auto-generated method stub

            }
        });
       edt1.addTextChangedListener(new TextWatcher() {
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                // TODO Auto-generated method stub
                Log.d("l", count + "|" + s);
                if (s.length() == 10) {
                   try{
                       String brcodedatavalue = s.toString();
                       String asubstring = brcodedatavalue.substring(0, 9);

                       String hh = brcodedatavalue.substring(9, 10);
                       lastvalue = Integer.parseInt(hh.toString());
                       Log.d("l", hh + "|" + asubstring);

                       myNum = Integer.parseInt(asubstring.toString());

                       value = myNum % 7;

                       Log.e("value", String.valueOf(value));

                       if (value != lastvalue) {
//                           AlertDialog alertDialog = new AlertDialog.Builder(TabProposed.this).create();
//                           alertDialog.setTitle("Error!");
//                           alertDialog.setMessage("Sticker is not valid");
//                           alertDialog.setButton("OK",
//                                   new DialogInterface.OnClickListener() {
//                                       public void onClick(DialogInterface dialog,
//                                                           int which) {
//                                           edt1.setText("");
//                                           dialog.cancel();
//                                       }
//                                   });
//                           alertDialog.show();
                           Toast.makeText(TabProposed.this,"10 digit sticker is not valid",Toast.LENGTH_LONG).show();
                       }
                   }catch (Exception e){
                       e.getMessage();
                   }
                }
                else if (s.length() == 12) {
                    String brcodedatavalue = s.toString();
                    String substring_TE = brcodedatavalue.substring(0, 2);
                    if(substring_TE.equalsIgnoreCase("TE")){
                        try{
                            String asubstring = brcodedatavalue.substring(2, 11);

                            String hh = brcodedatavalue.substring(11, 12);
                            lastvalue = Integer.parseInt(hh.toString());
                            Log.d("l", hh + "|" + asubstring);

                            myNum = Integer.parseInt(asubstring.toString());

                            value = myNum % 7;

                            Log.e("value", String.valueOf(value));

                            if (value != lastvalue) {
                                AlertDialog alertDialog = new AlertDialog.Builder(TabProposed.this).create();
                                alertDialog.setTitle("Error!");
                                alertDialog.setMessage("Sticker is not valid");
                                alertDialog.setButton("OK",
                                        new DialogInterface.OnClickListener() {
                                            public void onClick(DialogInterface dialog,
                                                                int which) {
                                                edt1.setText("");
                                                dialog.cancel();
                                            }
                                        });
                                alertDialog.show();

                            }
                        }catch (Exception e){
                            e.getMessage();
                        }
                    }
                }
            }

            @Override
            public void beforeTextChanged(CharSequence s, int start, int count,
                                          int after) {
                // TODO Auto-generated method stub

            }

            @Override
            public void afterTextChanged(Editable s) {
                // TODO Auto-generated method stub

            }
        });

        barcodeform.setOnClickListener(new OnClickListener() {

            @Override
            public void onClick(View v) {
                barcode();

            }
        });

        btn.setOnClickListener(new OnClickListener() {

            @SuppressWarnings("deprecation")
            @Override
            public void onClick(View v) {
                // new AsyncTaskStickerVerify(context).execute();
//                edt1.setText("");
//                if (toLinear.getVisibility() == View.VISIBLE) {
//                    editTo.setText("");
//                }
                int lastint = 0;
                int zz1 = 0;
                int zz2 = 0;
                int zz3 = 0;
                brcodedatavalue = edt1.getText().toString();
                brCodeDataValueTO = editTo.getText().toString();
                if (codcheck.equalsIgnoreCase("Series")) {
                    if (brcodedatavalue.toString() == ""|| brCodeDataValueTO.equalsIgnoreCase("")) {
                        AlertDialog alertDialog = new AlertDialog.Builder(context)
                                .create();
                        alertDialog.setTitle("Error!");
                        alertDialog.setMessage("Please Input Sticker No");
                        alertDialog.setButton("OK",
                                new DialogInterface.OnClickListener() {
                                    public void onClick(DialogInterface dialog,
                                                        int which) {
                                        dialog.cancel();
                                    }
                                });
                        alertDialog.show();
                    } else if ((brcodedatavalue.toString().length() != 10 || brCodeDataValueTO.length() != 10) &&
                            (brcodedatavalue.toString().length() != 12 || brCodeDataValueTO.length() != 12)) {
                        AlertDialog alertDialog = new AlertDialog.Builder(context)
                                .create();
                        alertDialog.setTitle("Error!");
                        alertDialog
                                .setMessage("Please Input valid 10 or 12 digit Sticker No");
                        alertDialog.setButton("OK",
                                new DialogInterface.OnClickListener() {
                                    public void onClick(DialogInterface dialog,
                                                        int which) {
                                        dialog.cancel();
                                    }
                                });
                        alertDialog.show();
                    } else {
                        /**
                         * Add one more condition for checking if series valid or not  5326897645,5326897641
                         *
                         */
                        int from=0,to = 0;
                        if(brcodedatavalue.toString().length()==10){
                            if (value != lastvalue) {
                                AlertDialog alertDialog = new AlertDialog.Builder(TabProposed.this).create();
                                alertDialog.setTitle("Error!");
                                alertDialog.setMessage("Sticker is not valid");
                                alertDialog.setButton("OK",
                                        new DialogInterface.OnClickListener() {
                                            public void onClick(DialogInterface dialog,
                                                                int which) {
                                                edt1.setText("");
                                                dialog.cancel();
                                            }
                                        });
                                alertDialog.show();
                            }else if (valueTo != lastvalueTo) {
                                AlertDialog alertDialog = new AlertDialog.Builder(TabProposed.this).create();
                                alertDialog.setTitle("Error!");
                                alertDialog.setMessage("Sticker is not valid");
                                alertDialog.setButton("OK",
                                        new DialogInterface.OnClickListener() {
                                            public void onClick(DialogInterface dialog,
                                                                int which) {
                                                editTo.setText("");
                                                dialog.cancel();
                                            }
                                        });
                                alertDialog.show();
                            }else {
                                from = Integer.parseInt(brcodedatavalue.substring(0, 9));
                                to = Integer.parseInt(brCodeDataValueTO.substring(0, 9));
                            }
                        } else if(brcodedatavalue.toString().length()==12){
                            String val_TE = brcodedatavalue.substring(0, 2);
                            if(val_TE.equalsIgnoreCase("TE")){
                                from = Integer.parseInt(brcodedatavalue.substring(2, 11));
                                to = Integer.parseInt(brCodeDataValueTO.substring(2, 11));
                            }
                        }

                        int pkt = Integer.parseInt(totpkt);
                        pkt = (to - from) + 1;

                        Log.d("Tab1", "onClick: " + "pkt:: " + pkt + "totpkt:: " + totpkt);


                        if (pkt > Integer.parseInt(totpkt)) {
                            AlertDialog.Builder alert = new AlertDialog.Builder(
                                    TabProposed.this);
                            alert.setMessage("Range can't be more than total packets");
                            alert.setPositiveButton("Ok",
                                    new DialogInterface.OnClickListener() {

                                        @Override
                                        public void onClick(
                                                DialogInterface dialog,
                                                int which) {
                                            // TODO Auto-generated method stub
                                            dialog.dismiss();
                                        }
                                    });
                            alert.show();
                        } else if (pkt <= 0) {
                            AlertDialog.Builder alert = new AlertDialog.Builder(
                                    TabProposed.this);
                            alert.setMessage("Please check Sticker series");
                            alert.setPositiveButton("Ok",
                                    new DialogInterface.OnClickListener() {

                                        @Override
                                        public void onClick(
                                                DialogInterface dialog,
                                                int which) {
                                            // TODO Auto-generated method stub
                                            dialog.dismiss();
                                        }
                                    });
                            alert.show();
                        } else {
                            addPackets(pkt);

                            checkForDuplicateAndAddToList();

                            //PickupProposedActivity.simplifiedList.add(brcodedatavalue);
//                            arrayAdapter = new ArrayAdapter<String>(Tab1.this,
//                                    R.layout.sticker_list,
//                                    PickupProposedActivity.simplifiedList);
//
//                            liststicker.setAdapter(arrayAdapter);

                            liststicker.setChoiceMode(ListView.CHOICE_MODE_SINGLE);
                        }
                    }
                } else if (codcheck.equalsIgnoreCase("e-Sticker")) {
                    if (Util.isNetworkAvailable(TabProposed.this)) {
                        new eStckerAsync(branchSticker, baCodeSticker, custCodeStciker, totpkt, TabProposed.this).execute();
                    } else {
                        String title = getResources().getString(R.string.title_internet_connection);
                        String msg = getResources().getString(R.string.check_internet_connection);
                        Util.showAlertMessage(TabProposed.this, title, msg, R.drawable.wirelessntwrk);
                    }
                } else {

                    if (brcodedatavalue.toString() == "") {
                        AlertDialog alertDialog = new AlertDialog.Builder(context)
                                .create();
                        alertDialog.setTitle("Error!");
                        alertDialog.setMessage("Please Input Sticker No");
                        alertDialog.setButton("OK",
                                new DialogInterface.OnClickListener() {
                                    public void onClick(DialogInterface dialog,
                                                        int which) {
                                        dialog.cancel();
                                    }
                                });
                        alertDialog.show();
                    } else if (brcodedatavalue.toString().length() != 10 && brcodedatavalue.toString().length() != 12) {
                        AlertDialog alertDialog = new AlertDialog.Builder(context)
                                .create();
                        alertDialog.setTitle("Error!");
                        alertDialog.setMessage("Please Input valid 10 or 12 digit Sticker No");
                        alertDialog.setButton("OK",
                                new DialogInterface.OnClickListener() {
                                    public void onClick(DialogInterface dialog,
                                                        int which) {
                                        dialog.cancel();

                                        // Reset Edittext to empty
                                        edt1.setText("");
                                    }
                                });
                        alertDialog.show();
                    } else {
                        if (PickupProposedActivity.simplifiedList.size() < Integer.parseInt(totpkt)) {

                            PickupProposedActivity.simplifiedList.add(brcodedatavalue);

                            checkForDuplicateAndAddToList();
                            // Reset Edittext to empty
                            edt1.setText("");
                        } else {
                            AlertDialog.Builder alert = new AlertDialog.Builder(
                                    TabProposed.this);
                            alert.setMessage("Can't exceed more than Total packets");
                            alert.setPositiveButton("Ok",
                                    new DialogInterface.OnClickListener() {

                                        @Override
                                        public void onClick(
                                                DialogInterface dialog,
                                                int which) {
                                            // TODO Auto-generated method stub
                                            dialog.dismiss();
                                        }
                                    });
                            alert.show();

                        }
                    }
                }


                numberLabel.setText(PickupProposedActivity.simplifiedList.size()
                        + "/" + Integer.parseInt(totpkt));

            }
        });
    }

    protected void addPackets(int pkt) {
        int x1 = 0;
        int x2 = 0;
        int x3 = 0;
        double a = 0;
        double b = 0;
        double c = 0;
        int k = 0;
        String str = null;

        PickupProposedActivity.simplifiedList = new ArrayList<>();
        PickupProposedActivity.simplifiedList.add(brcodedatavalue);
        Log.d("paket", pkt + "");
        for (int p = 1; p < pkt; p++) {
            if (brcodedatavalue.trim().length() == 10) {

                a = (Double.parseDouble(brcodedatavalue
                        .substring(0, 9)) + 1);
                b = (Double.parseDouble(brcodedatavalue
                        .substring(0, 9)) + 1);
                c = ((Math.floor((Double
                        .parseDouble(brcodedatavalue.substring(
                                0, 9)) + 1) / 7)) * 7);
                Double dble1 = new Double(a);
                Double dble2 = new Double(b);
                Double dble3 = new Double(c);

                x1 = dble1.intValue();
                x2 = dble2.intValue();
                x3 = dble3.intValue();

                k = (x1 + (x2 - x3));
                String z1;
                String z2;
                // String z3;
                z1 = String.valueOf(x1);
                z2 = String.valueOf(x2 - x3);

                str = z1 + z2;

                brcodedatavalue = str;

                PickupProposedActivity.simplifiedList.add(brcodedatavalue);
                Log.e("B", str.toString());

            }
            else if(brcodedatavalue.trim().length() == 12){
                String substring_TE = brcodedatavalue.substring(0, 2);
                if(substring_TE.equalsIgnoreCase("TE")) {
                    try {

                        a = (Double.parseDouble(brcodedatavalue.substring(2, 11)) + 1);
                        b = (Double.parseDouble(brcodedatavalue.substring(2, 11)) + 1);
                        c = ((Math.floor((Double.parseDouble(brcodedatavalue.substring(2, 11)) + 1) / 7)) * 7);
                        Double dble1 = new Double(a);
                        Double dble2 = new Double(b);
                        Double dble3 = new Double(c);

                        x1 = dble1.intValue();
                        x2 = dble2.intValue();
                        x3 = dble3.intValue();

                        k = (x1 + (x2 - x3));
                        String z1;
                        String z2;
                        // String z3;
                        z1 = String.valueOf(x1);
                        z2 = String.valueOf(x2 - x3);

                        str = z1 + z2;

                        brcodedatavalue = substring_TE+str;

                        PickupProposedActivity.simplifiedList.add(brcodedatavalue);
                        Log.e("B", str.toString());
                    }catch (Exception e){

                    }
                }
            }
        }
    }

    // Author @ Navdeep Singh
    protected void checkForDuplicateAndAddToList() {
        Set<String> stickerSet = new HashSet<String>();

        boolean notDuplicate = false;
        try {
            int size = PickupProposedActivity.simplifiedList.size();
            for (int i = 0; i < size; i++) {
                if (stickerSet.add(PickupProposedActivity.simplifiedList.get(i))) {
                    // Unique element got added in Hashset
                    notDuplicate = true;
                } else {
                    notDuplicate = false;
                    // Remove that duplicate sticker from list
                    PickupProposedActivity.simplifiedList.remove(i);
                }
            }
            //notDuplicate = stickerSet.addAll(PickupProposedActivity.simplifiedList);

        } catch (Exception e) {
            String title = getResources().getString(R.string.alert_title_label_sticker_duplicate);
            String msg = getResources().getString(R.string.alert_msg_label_sticker_duplicate);
            Util.showAlertMessage(context, title, msg, 0);
        }
        if (notDuplicate) {
            arrayAdapter = new ArrayAdapter<String>(TabProposed.this,
                    R.layout.sticker_list,
                    PickupProposedActivity.simplifiedList);
            liststicker.setAdapter(arrayAdapter);
        } else {
            String title = getResources().getString(R.string.alert_title_label_sticker_duplicate);
            String msg = getResources().getString(R.string.alert_msg_label_sticker_duplicate);
            Util.showAlertMessage(context, title, msg, 0);
        }
    }

    public void barcode() {

        Intent i = new Intent(this, CaptureActivity.class);
        startActivityForResult(i, 1);
    }

    // public void barcode1()
    // {
    // Intent intent = new Intent(this, CaptureActivity.class);
    // startActivityForResult(intent, 2);
    // }
    // //
    @SuppressLint("UseValueOf")
    @SuppressWarnings("deprecation")
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {

        if (requestCode == 1) {
            if (resultCode == RESULT_OK) {
                // String exmpl="2794768690";
                brcodedatavalue = data.getStringExtra("BarCodeValue");

                Log.e("BrCode", brcodedatavalue);

                if (brcodedatavalue.toString().length() == 10) {
                    edt1.setText(brcodedatavalue);

                    String asubstring = brcodedatavalue.substring(0, 9);

                    String hh = brcodedatavalue.substring(9, 10);
                    lastvalue = Integer.parseInt(hh.toString());
                    Log.d("l", hh + "|" + asubstring);

                    myNum = Integer.parseInt(asubstring.toString());

                    value = myNum % 7;

                    Log.e("value", String.valueOf(value));

                    if (value != lastvalue) {
                        AlertDialog alertDialog = new AlertDialog.Builder(this)
                                .create();
                        alertDialog.setTitle("Error!");
                        alertDialog.setMessage("Sticker is not valid");
                        alertDialog.setButton("OK",
                                new DialogInterface.OnClickListener() {
                                    public void onClick(DialogInterface dialog,
                                                        int which) {
                                        dialog.cancel();
                                    }
                                });
                        alertDialog.show();

                    } else {
                        // brcodedatavalue="2794768690";
                        // String tpt="5";

                        edt1.setText(brcodedatavalue);
                        /*
                         * int x1=0; int x2=0; int x3=0; double a=0; double b=0;
						 * double c=0; int k=0; String str=null; int
						 * pkt=Integer.parseInt(totpkt); for (int p = 1; p <
						 * pkt; p++) { if (brcodedatavalue.trim().length() ==
						 * 10) {
						 * 
						 * a=(Double.parseDouble(brcodedatavalue.substring(0,
						 * 9))+1);
						 * b=(Double.parseDouble(brcodedatavalue.substring(0,
						 * 9))+1);
						 * c=((Math.floor((Double.parseDouble(brcodedatavalue
						 * .substring(0, 9)) + 1) / 7)) * 7); Double dble1=new
						 * Double(a); Double dble2=new Double(b); Double
						 * dble3=new Double(c);
						 * 
						 * x1=dble1.intValue(); x2=dble2.intValue();
						 * x3=dble3.intValue();
						 * 
						 * k=(x1+(x2-x3)); String z1; String z2; //String z3;
						 * z1=String.valueOf(x1); z2=String.valueOf(x2-x3);
						 * 
						 * str = z1+z2;
						 * 
						 * 
						 * brcodedatavalue=str;
						 * 
						 * //
						 * PickupProposedActivity.simplifiedList.add(brcodedatavalue
						 * ); Log.e("B", str.toString());
						 * 
						 * 
						 * } else { Log.e("x1","dckjashka");
						 * 
						 * 
						 * Log.d("Elase", "String.valueOf(brcodedata)"); } //
						 * ll2.setVisibility(View.VISIBLE);
						 * //PickupProposedActivity.
						 * simplifiedList.add(brcodedatavalue);
						 * PickupProposedActivity
						 * .simplifiedList.add(brcodedatavalue);
						 * 
						 * arrayAdapter = new ArrayAdapter<String>(Tab1.this,
						 * R.layout
						 * .sticker_list,PickupProposedActivity.simplifiedList);
						 * 
						 * liststicker.setAdapter(arrayAdapter);
						 * 
						 * liststicker.setChoiceMode(ListView.CHOICE_MODE_SINGLE)
						 * ; Log.e("BARcode",PickupProposedActivity.simplifiedList.
						 * toString()); }
						 */

                    }
                }
                else  if (brcodedatavalue.toString().length() == 12) {
                    edt1.setText(brcodedatavalue);

                    String substring_TE = brcodedatavalue.substring(0, 2);
                    if(substring_TE.equalsIgnoreCase("TE")){
                        String asubstring = brcodedatavalue.substring(2, 11);

                        String hh = brcodedatavalue.substring(11, 12);
                        lastvalue = Integer.parseInt(hh.toString());
                        Log.d("l", hh + "|" + asubstring);

                        myNum = Integer.parseInt(asubstring.toString());

                        value = myNum % 7;

                        Log.e("value", String.valueOf(value));

                        if (value != lastvalue) {
                            AlertDialog alertDialog = new AlertDialog.Builder(this)
                                    .create();
                            alertDialog.setTitle("Error!");
                            alertDialog.setMessage("Sticker is not valid");
                            alertDialog.setButton("OK",
                                    new DialogInterface.OnClickListener() {
                                        public void onClick(DialogInterface dialog,
                                                            int which) {
                                            dialog.cancel();
                                        }
                                    });
                            alertDialog.show();

                        } else {
                            // brcodedatavalue="2794768690";
                            // String tpt="5";

                            edt1.setText(brcodedatavalue);
                           /*
                             * int x1=0; int x2=0; int x3=0; double a=0; double b=0;
                             * double c=0; int k=0; String str=null; int
                             * pkt=Integer.parseInt(totpkt); for (int p = 1; p <
                             * pkt; p++) { if (brcodedatavalue.trim().length() ==
                             * 10) {
                             *
                             * a=(Double.parseDouble(brcodedatavalue.substring(0,
                             * 9))+1);
                             * b=(Double.parseDouble(brcodedatavalue.substring(0,
                             * 9))+1);
                             * c=((Math.floor((Double.parseDouble(brcodedatavalue
                             * .substring(0, 9)) + 1) / 7)) * 7); Double dble1=new
                             * Double(a); Double dble2=new Double(b); Double
                             * dble3=new Double(c);
                             *
                             * x1=dble1.intValue(); x2=dble2.intValue();
                             * x3=dble3.intValue();
                             *
                             * k=(x1+(x2-x3)); String z1; String z2; //String z3;
                             * z1=String.valueOf(x1); z2=String.valueOf(x2-x3);
                             *
                             * str = z1+z2;
                             *
                             *
                             * brcodedatavalue=str;
                             *
                             * //
                             * PickupProposedActivity.simplifiedList.add(brcodedatavalue
                             * ); Log.e("B", str.toString());
                             *
                             *
                             * } else { Log.e("x1","dckjashka");
                             *
                             *
                             * Log.d("Elase", "String.valueOf(brcodedata)"); } //
                             * ll2.setVisibility(View.VISIBLE);
                             * //PickupProposedActivity.
                             * simplifiedList.add(brcodedatavalue);
                             * PickupProposedActivity
                             * .simplifiedList.add(brcodedatavalue);
                             *
                             * arrayAdapter = new ArrayAdapter<String>(Tab1.this,
                             * R.layout
                             * .sticker_list,PickupProposedActivity.simplifiedList);
                             *
                             * liststicker.setAdapter(arrayAdapter);
                             *
                             * liststicker.setChoiceMode(ListView.CHOICE_MODE_SINGLE)
                             * ; Log.e("BARcode",PickupProposedActivity.simplifiedList.
                             * toString()); }
                             */

                        }
                    }

                }
                else {
                    AlertDialog alertDialog = new AlertDialog.Builder(this)
                            .create();
                    alertDialog.setTitle("Error!");
                    alertDialog.setMessage("Sticker is not valid");
                    alertDialog.setButton("OK",
                            new DialogInterface.OnClickListener() {
                                public void onClick(DialogInterface dialog,
                                                    int which) {
                                    dialog.cancel();
                                }
                            });
                    alertDialog.show();
                }

            }

        } else if (requestCode == 2) {
            if (resultCode == RESULT_OK) {
                // String exmpl="2794768690";
                String brcodedatavalue = data.getStringExtra("BarCodeValue");
                editTo.setText(brcodedatavalue);
                Log.e("BrCode", brcodedatavalue);

               if (brcodedatavalue.toString().length() == 10) {
                    String asubstring = brcodedatavalue.substring(0, 9);

                    String hh = brcodedatavalue.substring(9, 10);
                    lastvalue = Integer.parseInt(hh.toString());
                    Log.d("l", hh + "|" + asubstring);

                    myNum = Integer.parseInt(asubstring.toString());

                    value = myNum % 7;

                    Log.e("value", String.valueOf(value));

                    if (value != lastvalue) {
                        AlertDialog alertDialog = new AlertDialog.Builder(this)
                                .create();
                        alertDialog.setTitle("Error!");
                        alertDialog.setMessage("Sticker is not valid");
                        alertDialog.setButton("OK",
                                new DialogInterface.OnClickListener() {
                                    public void onClick(DialogInterface dialog,
                                                        int which) {
                                        dialog.cancel();
                                    }
                                });
                        alertDialog.show();

                    } else {
                        // brcodedatavalue="2794768690";
                        // String tpt="5";

                        editTo.setText(brcodedatavalue);
                    }
                }
                else if (brcodedatavalue.toString().length() == 12) {
                    String substring_TE = brcodedatavalue.substring(0, 2);
                    if(substring_TE.equalsIgnoreCase("TE")){
                        String asubstring = brcodedatavalue.substring(2, 11);
                        String hh = brcodedatavalue.substring(11, 12);
                        lastvalue = Integer.parseInt(hh.toString());
                        Log.d("l", hh + "|" + asubstring);

                        myNum = Integer.parseInt(asubstring.toString());

                        value = myNum % 7;

                        Log.e("value", String.valueOf(value));

                        if (value != lastvalue) {
                            AlertDialog alertDialog = new AlertDialog.Builder(this)
                                    .create();
                            alertDialog.setTitle("Error!");
                            alertDialog.setMessage("Sticker is not valid");
                            alertDialog.setButton("OK",
                                    new DialogInterface.OnClickListener() {
                                        public void onClick(DialogInterface dialog,
                                                            int which) {
                                            dialog.cancel();
                                        }
                                    });
                            alertDialog.show();

                        } else {
                            // brcodedatavalue="2794768690";
                            // String tpt="5";

                            editTo.setText(brcodedatavalue);
                        }
                    }
                }
                else {
                    AlertDialog alertDialog = new AlertDialog.Builder(this)
                            .create();
                    alertDialog.setTitle("Error!");
                    alertDialog.setMessage("Sticker is not valid");
                    alertDialog.setButton("OK",
                            new DialogInterface.OnClickListener() {
                                public void onClick(DialogInterface dialog,
                                                    int which) {
                                    dialog.cancel();
                                }
                            });
                    alertDialog.show();
                }

            }
        }

    }

    // ///
    public boolean onCreateOptionsMenu(Menu menu) {

        menu.add(name.toString()).setShowAsAction(1);
        // Log.d("Err", tableRow.getProperty(0).toString());

        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        switch (item.getItemId()) {

            case android.R.id.home:
                TabProposed.this.finish();
                return true;
        }
        return super.onOptionsItemSelected(item);
    }


    // ///////////////////////////////////////////////////////////////////
    public class AsyncTaskSticker_Submit extends
            AsyncTask<String, String, ArrayList<String>> {
        // String String_URL =
        // "http://www.m.tcixps.com/Android_Mobile_Application/Service.asmx";
        String String_URL = Util.TestURL(TabProposed.this);// Test
        final String NAMESPACE = "http://tempuri.org/";
        final String METHOD = "Sticker_Series_Submit";
        public Context context;
        public ProgressDialog dialog;
        String resultstickersubmit;
        public ArrayList<String> values;
        public String result = "";

        public AsyncTaskSticker_Submit(Context context) {
            this.context = context;
        }

        @Override
        protected void onPreExecute() {
            // TODO Auto-generated method stub
            super.onPreExecute();
            // dialog = new ProgressDialog(context);
            dialog = new ProgressDialog(context, R.style.MyTheme);
            dialog.setMessage("Request is under process please wait");
            dialog.setCancelable(false);
            dialog.show();

        }

        protected ArrayList<String> doInBackground(String... params) {

            try {

                SoapSerializationEnvelope envelop = new SoapSerializationEnvelope(
                        SoapEnvelope.VER11);
                SoapObject request = new SoapObject(NAMESPACE, METHOD);

                PropertyInfo pi = new PropertyInfo();

                pi.setName("branch_code");
                pi.setValue(branchname);
                pi.setType(String.class);
                request.addProperty(pi);

                pi = new PropertyInfo();
                pi.setName("cust_code");
                pi.setValue(custcode.toString());
                pi.setType(String.class);
                request.addProperty(pi);

                pi = new PropertyInfo();
                pi.setName("docket_no");
                pi.setValue(docketno.toString());
                pi.setType(String.class);
                request.addProperty(pi);

                pi = new PropertyInfo();
                pi.setName("pincode");
                pi.setValue(pincode.toString());
                pi.setType(String.class);
                request.addProperty(pi);

                pi = new PropertyInfo();
                pi.setName("dlybrn");
                pi.setValue(dlystation.toString());

                pi.setType(String.class);
                request.addProperty(pi);

                pi = new PropertyInfo();
                pi.setName("basis");
                pi.setValue(basis.toString());
                pi.setType(String.class);
                request.addProperty(pi);

                pi = new PropertyInfo();
                pi.setName("tot_pk");
                pi.setValue(totpkt.toString());
                pi.setType(String.class);
                request.addProperty(pi);

                pi = new PropertyInfo();
                pi.setName("actwt");
                pi.setValue(actwt.toString());
                pi.setType(String.class);
                request.addProperty(pi);

                pi = new PropertyInfo();
                pi.setName("chgwt");
                pi.setValue(chrgwt);
                pi.setType(String.class);
                request.addProperty(pi);

                pi = new PropertyInfo();
                pi.setName("totfrt");
                pi.setValue(totfrt.toString());
                pi.setType(String.class);
                request.addProperty(pi);

                pi = new PropertyInfo();
                pi.setName("codyn");
                pi.setValue(code.toString());
                pi.setType(String.class);
                request.addProperty(pi);

                pi = new PropertyInfo();
                pi.setName("codamt");
                pi.setValue(codcollectdata.toString());
                pi.setType(String.class);
                request.addProperty(pi);

                pi = new PropertyInfo();
                pi.setName("permit");
                pi.setValue(permit.toString());
                pi.setType(String.class);
                request.addProperty(pi);

                pi = new PropertyInfo();
                pi.setName("from_ser");
                pi.setValue(brcodedatavalue.toString());
                pi.setType(String.class);
                request.addProperty(pi);

                pi = new PropertyInfo();
                pi.setName("to_ser");
                pi.setValue(brc.toString());
                pi.setType(String.class);
                request.addProperty(pi);

                pi = new PropertyInfo();
                pi.setName("aud_user");
                pi.setValue(bacode.toString());
                pi.setType(String.class);
                request.addProperty(pi);

                pi = new PropertyInfo();
                pi.setName("bacode");
                pi.setValue(bacode.toString());
                pi.setType(String.class);
                request.addProperty(pi);

                pi = new PropertyInfo();
                pi.setName("division_code");
                pi.setValue(divcode.toString());
                pi.setType(String.class);
                request.addProperty(pi);

                pi = new PropertyInfo();
                pi.setName("goods_code");
                pi.setValue(goodscode.toString());
                pi.setType(String.class);
                request.addProperty(pi);

                request.addProperty(pi);

                envelop.dotNet = true;

                envelop.setOutputSoapObject(request);

                HttpTransportSE httpTransport = new HttpTransportSE(String_URL);
                // ArrayList<String> response=null;
                try {
                    httpTransport.call(NAMESPACE + METHOD, envelop);

                    SoapObject resultSoap = (SoapObject) envelop.bodyIn;

                    // Log.d("D:EmpLoyeCode", "" + resultSoap.toString());

                    resultstickersubmit = resultSoap.getProperty(0).toString();

                    Log.d("EResult", "" + result.toString());

                } catch (XmlPullParserException e) {
                    e.printStackTrace();
                }
            } catch (Exception e) {
                e.printStackTrace();

            }
            return values;

        }

        protected void onPostExecute(ArrayList<String> result1) {

            super.onPostExecute(result1);
            if (dialog.isShowing())
                dialog.dismiss();

            try {
                if (resultstickersubmit.equalsIgnoreCase("SUCCESS")) {
                    AlertDialog.Builder alertDialogBuilder = new AlertDialog.Builder(
                            context);
                    alertDialogBuilder.setTitle(" Successfully Submitted!");
                    alertDialogBuilder
                            .setMessage("Sticker Data Submitted Successfully!")
                            .setCancelable(false)
                            .setNegativeButton("OK",
                                    new DialogInterface.OnClickListener() {
                                        public void onClick(
                                                DialogInterface dialog, int id) {
                                            // Intent i=new
                                            // Intent(UserRegistration_Page.this,Verify_OTP.class);
                                            // startActivity(i);

                                            // MapsMainActivity.stopApp = true;

                                            // onDestroy();

                                            TabProposed.this.finish();

                                            // System.exit(0);

                                            // android.os.Process.killProcess(android.os.Process.myPid());

                                        }
                                    });
                    AlertDialog alertDialog = alertDialogBuilder.create();

                    // show it
                    alertDialog.show();
                } else {
                    AlertDialog.Builder alertDialogBuilder = new AlertDialog.Builder(
                            context);
                    alertDialogBuilder.setTitle("Error!");
                    alertDialogBuilder
                            .setMessage(resultstickersubmit)
                            .setCancelable(false)
                            .setNegativeButton("OK",
                                    new DialogInterface.OnClickListener() {
                                        public void onClick(
                                                DialogInterface dialog, int id) {
                                            // Intent i=new
                                            // Intent(UserRegistration_Page.this,Verify_OTP.class);
                                            // startActivity(i);

                                            // MapsMainActivity.stopApp = true;

                                            // onDestroy();

                                            TabProposed.this.finish();

                                            // System.exit(0);

                                            android.os.Process
                                                    .killProcess(android.os.Process
                                                            .myPid());

                                        }
                                    });
                    AlertDialog alertDialog = alertDialogBuilder.create();

                    // show it
                    alertDialog.show();
                }
            } catch (ActivityNotFoundException e) {
                // Chrome is probably not installed
            }
        }
    }

    // //////////////////////////////////////////////////////////////////

    @Override
    public void onClick(View v) {
        // TODO Auto-generated method stub
        if (v == clear) {
            PickupProposedActivity.simplifiedList = new ArrayList<>();

            arrayAdapter = new ArrayAdapter<String>(TabProposed.this,
                    R.layout.sticker_list, PickupProposedActivity.simplifiedList);

            liststicker.setAdapter(arrayAdapter);
            numberLabel.setText(PickupProposedActivity.simplifiedList.size() + "/"
                    + Integer.parseInt(totpkt));

            edt1.setText("");
            if (editTo.getVisibility() == View.VISIBLE) {
                editTo.setText("");
            }
        }
        if (v == btnReturn) {
            // if
            // (PickupProposedActivity.simplifiedList.size()==Integer.parseInt(totpkt))
            // {
            finish();
            /*
             * }else /{ AlertDialog.Builder alert=new
			 * AlertDialog.Builder(Tab1.this); alert.setMessage("Add packets");
			 * alert.setPositiveButton("Ok", new
			 * DialogInterface.OnClickListener() {
			 * 
			 * @Override public void onClick(DialogInterface dialog, int which)
			 * { // TODO Auto-generated method stub dialog.dismiss(); } });
			 * alert.show(); }
			 */
        }
        if (v == barcodeto) {
            Intent i = new Intent(this, CaptureActivity.class);
            startActivityForResult(i, 2);
        }
    }


    /**
     * o/p:     [{"STICKER_NO":"4311850325","MESSAGE":"OK"},{"STICKER_NO":"4311850340","MESSAGE":"OK"},{"STICKER_NO":"4311850351","MESSAGE":"OK"},{"STICKER_NO":"4311850362","MESSAGE":"OK"},{"STICKER_NO":"4311850373","MESSAGE":"OK"}]
     * error:   [{"STICKER_NO":"No. E-Sticker Found","MESSAGE":"NOTFOUND"}]
     */

    public static class eStckerAsync extends AsyncTask<Void, Void, String> {
        final String localUrl = String_URL;
        final String NAMESPACE = "http://tempuri.org/";
        final String METHOD = MethodsConstants.METHOD_SOFT_STICKERS;
        public ProgressDialog dialog;
        public ArrayList<String> values;
        public String result = "";
        private WeakReference<Activity> ref;
        private String bramchCode, baCode, custCode, totPackets;

        public eStckerAsync(String bramchCode, String baCode, String custCode, String totPackets, Activity activity) {
            this.bramchCode = bramchCode;
            this.baCode = baCode;
            this.custCode = custCode;
            this.totPackets = totPackets;
            this.ref = new WeakReference<Activity>(activity);
        }

        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            // dialog = new ProgressDialog(context);
            dialog = new ProgressDialog(ref.get(), R.style.MyTheme);
            dialog.setMessage("Request is under process please wait");
            dialog.setCancelable(false);
            dialog.show();
        }

        @Override
        protected String doInBackground(Void... voids) {
            String resp = null;
            try {
                String baCode = Util.getStringPreferences(ref.get(), Util.PREFS_SESSION_BA_CODE, "");
                CRMSoapCall soapCall = new CRMSoapCall();
                HashMap<String, String> param = new HashMap<>(1);
                param.put("branch_code", bramchCode);
                param.put("ba_code", baCode);
                param.put("cust_code", custCode);
                param.put("tot_pkgs", totPackets);
                resp = soapCall.SoapCallingSTR(localUrl, METHOD, Util.NameSpace(), param);
            } catch (Exception e) {
                e.printStackTrace();
            }
            return resp;
        }

        @Override
        protected void onPostExecute(String resp) {
            if (ref.get().isFinishing())
                return;
            Util.dismissProgressDialog(dialog);

            Context context = ref.get();
            if (resp != null) {
                parseResponseAndGetSticker(resp);
            } else {
                String msg = context.getResources().getString(R.string.alert_msg_server_error);
                Toast.makeText(context, msg, Toast.LENGTH_SHORT).show();
            }
        }

        private void parseResponseAndGetSticker(String result) {
            try {
                if (result != null) {
                    JSONArray jArr = new JSONArray(result);
                    int len = jArr.length();
                    String msg = "";
                    String firstStickerMsg = "";
                    ArrayList<String> stcikerList = null;

                    if (jArr.length() > 0) {
                        JSONObject obj = jArr.getJSONObject(0);
                        msg = obj.getString("MESSAGE");
                        firstStickerMsg = obj.getString("STICKER_NO");

                        if (msg.equalsIgnoreCase("NOTFOUND")) {
                            Toast.makeText(ref.get(), firstStickerMsg, Toast.LENGTH_LONG).show();
                        } else if (msg.equalsIgnoreCase("ERROR")) {
                            Toast.makeText(ref.get(), firstStickerMsg, Toast.LENGTH_LONG).show();
                        }
                        stcikerList = new ArrayList<>();
                    }

                    for (int i = 0; i < len; i++) {
                        JSONObject jObj = jArr.getJSONObject(i);
                        String stciker = jObj.getString("STICKER_NO");

                        stcikerList.add(stciker);
                    }

                    if (stcikerList != null && !stcikerList.isEmpty()) {
                        PickupProposedActivity.simplifiedList = null;
                        PickupProposedActivity.simplifiedList = new ArrayList<>(stcikerList);
                        Log.d("eStickers:: ", "parseResponseAndGetSticker: " + PickupProposedActivity.simplifiedList.toString());

                        String message = "e-Stcikers added : " + PickupProposedActivity.simplifiedList.toString();
                        Util.showAlertMessage(ref.get(), "e-Sticker added successfully", message, 0);
                    }
                } else {
                    String msg = ref.get().getResources().getString(R.string.alert_msg_server_error);
                    Toast.makeText(ref.get(), msg, Toast.LENGTH_SHORT).show();
                }
            } catch (JSONException e) {
                e.printStackTrace();
            }
        }
    }
}
