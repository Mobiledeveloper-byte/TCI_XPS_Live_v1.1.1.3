package com.tciexp.ba.user.ba.pickup;

import android.app.ActionBar;
import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.app.ProgressDialog;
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
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.AdapterView;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.SearchView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.tciexp.ba.R;
import com.tciexp.ba.commons.MethodsConstants;
import com.tciexp.ba.db.DBHandler_Delivery;
import com.tciexp.ba.soap_sync_data.GetAddedStickerWithCFTAsync;
import com.tciexp.ba.tab.pager.DBHandler_Cl;
import com.tciexp.ba.user.ba.pickup.async.IsValidPickupCustAsync;
import com.tciexp.ba.user.ba.pickup.model.PrintDocketDetailsListModel;
import com.tciexp.ba.user.ba.pickup.model.PrintSoftStickersListModel;
import com.tciexp.ba.util.Util;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.ksoap2.SoapEnvelope;
import org.ksoap2.serialization.SoapObject;
import org.ksoap2.serialization.SoapPrimitive;
import org.ksoap2.serialization.SoapSerializationEnvelope;
import org.ksoap2.transport.HttpTransportSE;
import org.xmlpull.v1.XmlPullParserException;

import java.io.IOException;
import java.io.Serializable;
import java.lang.ref.WeakReference;
import java.util.ArrayList;

import static android.text.TextUtils.isEmpty;

/**
 * Created by IT_NAVDEEP on 6/29/2018.
 */

public class PrintDocketWiseListActivity extends Activity implements AdapterView.OnItemClickListener {
    private SearchView searchView;
    private DocketDetailsAdapter adapter;
    private TextView heading;
    LinearLayout parentLinearLayout,llCftHeadLine;
    public boolean createChildViewFlag = true;
    DBHandler_Cl handlerdata;
    String suppCftRate,suppCftCompulsory="N",suppCftDefaultRate;
    private String cft_LBHJsonData="";
    int charge_actualWt=0;
    public boolean submitStickerWithCft =false;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.generic_listview);

        ListView stickerListview = findViewById(R.id.generic_listview);
        stickerListview.setOnItemClickListener(this);

        SwipeRefreshLayout swipeRefresh = findViewById(R.id.swipeRefresh);
        swipeRefresh.setEnabled(false);
        swipeRefresh.setRefreshing(false);

        Intent extras = getIntent();
        ArrayList<PrintDocketDetailsListModel> dwbDtlList = (ArrayList<PrintDocketDetailsListModel>) extras.getSerializableExtra("docketDtlList");

        adapter = new DocketDetailsAdapter(dwbDtlList);
        stickerListview.setAdapter(adapter);

        ActionBar actionBar = getActionBar();
        setCustomActionBar(actionBar);

        renderViews(dwbDtlList);

        handlerdata = new DBHandler_Cl(this);
    }

    public class SearchDocketNo extends SearchView {

        public SearchDocketNo(Context context) {
            super(context);
        }

        @Override
        public void setOnQueryTextListener(OnQueryTextListener listener) {
            super.setOnQueryTextListener(new OnQueryTextListener() {
                @Override
                public boolean onQueryTextSubmit(String query) {
                    return false;
                }

                @Override
                public boolean onQueryTextChange(String newText) {
                    return false;
                }
            });
        }

        @Override
        public void setOnSearchClickListener(OnClickListener listener) {
            super.setOnSearchClickListener(new OnClickListener() {
                @Override
                public void onClick(View v) {
                    heading.setText("");
                }
            });
        }

        @Override
        public void setOnCloseListener(OnCloseListener listener) {
            super.setOnCloseListener(new OnCloseListener() {
                @Override
                public boolean onClose() {
                    return false;
                }
            });
        }
    }


    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        String userName = Util.getStringPreferences(this, Util.PREFS_SESSION_BA_NAME, "");
        menu.add(userName).setShowAsAction(MenuItem.SHOW_AS_ACTION_ALWAYS);
        return super.onCreateOptionsMenu(menu);
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        switch (item.getItemId()) {

            case android.R.id.home:
                PrintDocketWiseListActivity.this.finish();
                return true;
        }
        return super.onOptionsItemSelected(item);
    }


    @Override
    public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
        DocketDetailsAdapter.DocketListItemHolder holder = (DocketDetailsAdapter.DocketListItemHolder) view.getTag();
        String docketNo = holder.docketNo.getText().toString();
        callNextActivity(docketNo);
        //new GetStickerFromDbAsync(this, docketNo, false).execute();    //// Arun
    }
    public void callNextActivity(String docket){
        Intent intent = new Intent(PrintDocketWiseListActivity.this, PrintStickerWiseListActivity.class);
        intent.putExtra("docketNo", docket);
        startActivity(intent);
    }

    private void renderViews(ArrayList<PrintDocketDetailsListModel> stickerDtlList) {
        // Hide Searchview
        searchView = findViewById(R.id.search_damrage_list);
        TextView title = findViewById(R.id.txt_generic_heading);
        heading = findViewById(R.id.txt_generic_heading);

        searchView.setVisibility(View.GONE);
        StringBuilder builder = new StringBuilder();
        builder.append("Docket Details ").append("(").append(stickerDtlList.size()).append(")");
        title.setText(builder);
    }

    private void setCustomActionBar(ActionBar actionBar) {
        actionBar.setIcon(R.drawable.tci_express_logo_main);
        actionBar.show();
        actionBar.setDisplayShowTitleEnabled(false);
        getActionBar().setDisplayHomeAsUpEnabled(true);
        actionBar.setBackgroundDrawable(new ColorDrawable(Color.parseColor("#FFFFFF")));
    }

    private class DocketDetailsAdapter extends BaseAdapter {
        private ArrayList<PrintDocketDetailsListModel> dwbDtlList;
        private ArrayList<PrintDocketDetailsListModel> filteredList;

        public DocketDetailsAdapter(ArrayList<PrintDocketDetailsListModel> dwbDtlList) {
            this.dwbDtlList = dwbDtlList;
            this.filteredList = dwbDtlList;
        }

        @Override
        public int getCount() {
            return dwbDtlList.size();
        }

        @Override
        public Object getItem(int position) {
            return null;
        }

        @Override
        public long getItemId(int position) {
            return position;
        }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            final DocketListItemHolder holder;
            if (convertView == null) {
                convertView = LayoutInflater.from(PrintDocketWiseListActivity.this).inflate(R.layout.print_docket_row, null);
                holder = new DocketListItemHolder();
                holder.docketNo = convertView.findViewById(R.id.print_dwb_no);
                holder.bkgDate = convertView.findViewById(R.id.print_bkg_date);
                holder.bkgTime = convertView.findViewById(R.id.print_bkg_time);
                holder.bkgBrn = convertView.findViewById(R.id.print_bkg_brn);
                holder.dlyBrn = convertView.findViewById(R.id.print_delivery_brn);
                holder.basis = convertView.findViewById(R.id.print_basis);
                holder.totFrt = convertView.findViewById(R.id.print_tot_frt);
                holder.totStickers = convertView.findViewById(R.id.print_tot_stickers);
                holder.add_more_sticker = convertView.findViewById(R.id.add_more_sticker);
                convertView.setTag(holder);
            } else {
                holder = (DocketListItemHolder) convertView.getTag();
            }

            PrintDocketDetailsListModel model = dwbDtlList.get(position);
            holder.docketNo.setText(model.getDocketNo());
           // holder.bkgDate.setText(model.getBkgDate());
            holder.bkgDate.setText(model.getDateOnly());

//            String formattedTime = "(" + model.getTimeOnly() + ")";
//            holder.bkgTime.setText(formattedTime);
            holder.bkgBrn.setText(model.getPickupBrn());
            holder.dlyBrn.setText(model.getDlyBrn());
            holder.basis.setText(model.getBasis());
            holder.totStickers.setText(model.getTotPacket());
            holder.totFrt.setText(model.getTotFrt());

            holder.add_more_sticker.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    createChildViewFlag = true;
                    openAddStickerUIPopup(model);
                }
            });

            return convertView;
        }

        private class DocketListItemHolder {
            private TextView docketNo, bkgDate, bkgTime, bkgBrn, dlyBrn, basis, totStickers, totFrt,add_more_sticker;
            private Button printBtn;
        }

        private void filter(String text, int pos) {
            if (!text.equals("")) {
                if (!dwbDtlList.isEmpty()) {
                    filteredList = null;
                    if (dwbDtlList.get(pos).getDocketNo().contains(text)) {

                    }
                }
            }
        }
    }


    public static class GetStickerFromDbAsync extends AsyncTask<Void, Void, ArrayList<PrintSoftStickersListModel>> {
        private WeakReference<Activity> ref;
        private ProgressDialog dialog;
        private String dwbNo;
        private boolean wantToFinishActivity;
        ArrayList<PrintSoftStickersListModel> stickersList ;

        public GetStickerFromDbAsync(Activity activity, String dwbNo, boolean wantToFinishActivity) {
            this.ref = new WeakReference<Activity>(activity);
            this.dwbNo = dwbNo;
            this.wantToFinishActivity = wantToFinishActivity;
        }

        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            dialog = new ProgressDialog(ref.get());
            dialog.setMessage("Getting stickers of docket..");
            dialog.setCancelable(false);
            dialog.show();
        }

        @Override
        protected ArrayList<PrintSoftStickersListModel> doInBackground(Void... voids) {
//            ArrayList<PrintSoftStickersListModel> stickersDtls = null;
            //ArrayList<PrintSoftStickersListModel> stickersList = null;                          //Arun
            try {
                DBHandler_Delivery handler = new DBHandler_Delivery(ref.get());
               //stickersDtls =  handler.getAllStickers();
                stickersList = handler.getAllStickersOfADocket(dwbNo);

            } catch (Exception e) {
                e.printStackTrace();
            }

            return stickersList;
        }

        @Override
        protected void onPostExecute(ArrayList<PrintSoftStickersListModel> stickers_List) {
            super.onPostExecute(stickers_List);
            if (ref.get().isFinishing()) return;

            dialog.dismiss();

            // Stickers List Logic
            if (stickers_List != null) {
                if (!stickers_List.isEmpty()) {             //Arun
                    // Refresh Activity if needed
                    if (wantToFinishActivity) {
//                    ref.get().finish();
                        Activity activity = ref.get();
                        Intent intent = activity.getIntent();
                        activity.finish();
                        intent.addFlags(Intent.FLAG_ACTIVITY_NO_ANIMATION);
                        activity.startActivity(intent);
                    }
                    Bundle args = new Bundle();
                    Intent intent = new Intent(ref.get(), PrintStickerWiseListActivity.class);
                    args.putSerializable("stickerData",(Serializable)stickers_List);
                    intent.putExtra("BUNDLE",args);
                    //intent.putExtra("stickerData", stickers_List);
                    ref.get().startActivity(intent);
                } else {                          //Arun
                    Toast.makeText(ref.get(), "Please go to back screen nad again open!", Toast.LENGTH_SHORT).show();
                }
            } else {
                Toast.makeText(ref.get(), "Error getting stickers", Toast.LENGTH_SHORT).show();
            }
        }
    }


    public void openAddStickerUIPopup(PrintDocketDetailsListModel model){
        final Dialog dialog = new Dialog(PrintDocketWiseListActivity.this);
        dialog.setCancelable(false);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.add_sticker_more);
        dialog.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        final TextView tv_bkg_branch = dialog.findViewById(R.id.tv_bkg_branch);
        final TextView tv_dly_branch = dialog.findViewById(R.id.tv_dly_branch);
        final TextView tv_docket_no = dialog.findViewById(R.id.tv_docket_no);
        final TextView tv_before_packet = dialog.findViewById(R.id.tv_before_packet);
        final TextView tv_after_packet = dialog.findViewById(R.id.tv_after_packet);
        final EditText editTextTitle = dialog.findViewById(R.id.edit_add_sticker);
        final EditText edit_freight = dialog.findViewById(R.id.edit_freight);
        TextView tv_chrgWT = dialog.findViewById(R.id.tv_chrgWT);
        TextView textViewChgrWt = dialog.findViewById(R.id.textViewChgrWt);
        TextView textViewAdd = dialog.findViewById(R.id.textViewAdd);
        TextView textViewCancel = dialog.findViewById(R.id.textViewCancel);
        llCftHeadLine=(LinearLayout)dialog.findViewById(R.id.llCftHeadLine);
        parentLinearLayout=(LinearLayout)dialog.findViewById(R.id.parent_linear_layout);
        EditText  L_edit_static = dialog.findViewById(R.id.L_edit_static);
        EditText  B_edit_static = dialog.findViewById(R.id.B_edit_static);
        EditText  H_edit_static = dialog.findViewById(R.id.H_edit_static);
        EditText  no_of_pkts_edit_static = dialog.findViewById(R.id.no_of_pkts_edit_static);



        tv_docket_no.setText("Add PKTS("+model.getDocketNo()+")");
        tv_dly_branch.setText(model.getDlyBrn());
        tv_bkg_branch.setText(model.getPickupBrn());
        edit_freight.setText(model.getFrt());
        tv_before_packet.setText("Total Sticker: "+model.getTotPacket());

        /*if(model.getBasis().equals("2")){
            llCftHeadLine.setVisibility(View.GONE);
            parentLinearLayout.setVisibility(View.GONE);
            textViewChgrWt.setVisibility(View.GONE);
            edit_freight.setFocusable(false);
            createChildViewFlag = false;
        }else {
            llCftHeadLine.setVisibility(View.VISIBLE);
            parentLinearLayout.setVisibility(View.VISIBLE);
            textViewChgrWt.setVisibility(View.VISIBLE);
            edit_freight.setFocusable(false);
            edit_freight.setFocusableInTouchMode(true);
        }*/


        editTextTitle.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) { }
            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {
                String val = String.valueOf(charSequence);
                if(val.equals("0") || val.equals(0)){
                    editTextTitle.setText("");
                }
            }
            @Override
            public void afterTextChanged(Editable editable) {
                if(!editable.toString().equals("")){
                    if(Integer.parseInt(editable.toString())>0){
                        int val = 0;
                        try{
                            val = Integer.valueOf(model.getTotPacket())+Integer.valueOf(editable.toString());
                        }catch (Exception e){
                            val = Integer.valueOf(model.getTotPacket())+Integer.valueOf("0");
                        }
                        tv_after_packet.setText("After Add Total Sticker: "+String.valueOf(val));
                        if(createChildViewFlag) {
                            createChildViewFlag = false;
                            CftCalculationAccessWebService(model.getFrt(),model.getCgdWt(),model.getActWt(),model.getCustCode(), model.getDocketNo(), String.valueOf(val), L_edit_static, B_edit_static, H_edit_static, no_of_pkts_edit_static);
                        }
                    }else {
                    Util.customToastView(PrintDocketWiseListActivity.this,"Please enter greater than 0 value!");
                    }
                }

            }
        });

        textViewAdd.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String packet = editTextTitle.getText().toString();
                if(!packet.equals("")){
                    if(!isEmpty(L_edit_static.getText().toString().trim()) && !isEmpty(B_edit_static.getText().toString().trim()) && !isEmpty(H_edit_static.getText().toString().trim())
                            && !isEmpty(no_of_pkts_edit_static.getText().toString().trim()) ){
                        try{
                            int val_packet;
                            try {
                                val_packet = Integer.valueOf(model.getTotPacket())+Integer.valueOf(editTextTitle.getText().toString());
                            }catch (Exception e){
                                val_packet = Integer.valueOf(model.getTotPacket())+Integer.valueOf("0");
                            }

                            calculateChargeWtInCFT(model, String.valueOf(val_packet), L_edit_static, B_edit_static, H_edit_static, no_of_pkts_edit_static,tv_chrgWT);

                            //Log.d("allData=>", packet+", "+model.getDocketNo()+", "+model.getPickupBrn()+", "+model.getDlyBrn()+", "+model.getCustCode()+", "+cft_LBHJsonData+", "+String.valueOf(charge_actualWt));
                            if(submitStickerWithCft){
                                AlertDialog.Builder alertDialogBuilder = new AlertDialog.Builder(PrintDocketWiseListActivity.this);
                                alertDialogBuilder
                                        .setMessage("Are you sure to add "+packet+" packets.")
                                        .setCancelable(false)
                                        .setPositiveButton("Yes",new DialogInterface.OnClickListener() {
                                            public void onClick(DialogInterface dg, int id) {
                                                createChildViewFlag = true;
                                                submitStickerWithCft = false;
                                                dg.dismiss();
                                                new addMoreStickerWithCFT(PrintDocketWiseListActivity.this,packet,model.getDocketNo(),model.getPickupBrn(),model.getDlyBrn(),model.getCustCode(),cft_LBHJsonData,model.getActWt(),String.valueOf(charge_actualWt),"S",edit_freight.getText().toString().trim(),dialog).execute();
                                            }
                                        });
                                alertDialogBuilder.setNegativeButton("No", new DialogInterface.OnClickListener() {
                                    @Override
                                    public void onClick(DialogInterface dialogInterface, int i) {
                                        dialogInterface.cancel();
                                        submitStickerWithCft = false;
                                        //dialog.dismiss();
                                    }
                                });
                                AlertDialog alertDialog = alertDialogBuilder.create();
                                // show it
                                alertDialog.show();
                            }
                        }catch (Exception e){
                            e.getMessage();
                            Util.showAlertMessage(PrintDocketWiseListActivity.this, "Issue ", e.getMessage(), 0);
                        }

                    }else {
                        if(suppCftCompulsory.equals("Y") && !model.getBasis().equals("2")){
                            Util.customToastView(PrintDocketWiseListActivity.this,"CFT fields are mandatory!");
                            return;
                        }else {
                            AlertDialog.Builder alertDialogBuilder = new AlertDialog.Builder(PrintDocketWiseListActivity.this);
                            alertDialogBuilder
                                    .setMessage("Are you sure to add "+packet+" packets.")
                                    .setCancelable(false)
                                    .setPositiveButton("Yes",new DialogInterface.OnClickListener() {
                                        public void onClick(DialogInterface dg, int id) {
                                            createChildViewFlag = true;
                                            dg.dismiss();
                                            new addMoreStickerWithCFT(PrintDocketWiseListActivity.this,packet,model.getDocketNo(),model.getPickupBrn(),model.getDlyBrn(),model.getCustCode(),"",model.getActWt(),model.getCgdWt(),"S",edit_freight.getText().toString().trim(),dialog).execute();
                                        }
                                    });
                            alertDialogBuilder.setNegativeButton("No", new DialogInterface.OnClickListener() {
                                @Override
                                public void onClick(DialogInterface dialogInterface, int i) {
                                    dialogInterface.cancel();
                                    //dialog.dismiss();
                                }
                            });
                            AlertDialog alertDialog = alertDialogBuilder.create();
                            // show it
                            alertDialog.show();
                        }
                    }

                }else {
                    Toast.makeText(PrintDocketWiseListActivity.this,"Please enter packets!",Toast.LENGTH_LONG).show();
                }
            }
        });

        textViewCancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog.dismiss();
                createChildViewFlag = true;
            }
        });

        textViewChgrWt.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                try{
                    int val_packet;
                    try {
                         val_packet = Integer.valueOf(model.getTotPacket())+Integer.valueOf(editTextTitle.getText().toString());
                    }catch (Exception e){
                         val_packet = Integer.valueOf(model.getTotPacket())+Integer.valueOf("0");
                    }
                    tv_chrgWT.setVisibility(View.VISIBLE);
                    calculateChargeWtInCFT(model, String.valueOf(val_packet), L_edit_static, B_edit_static, H_edit_static, no_of_pkts_edit_static,tv_chrgWT);
                }catch (Exception e){
                    e.getMessage();
                }
            }
        });

        dialog.show();
    }

    public void onAddMoreField(View view){
        LayoutInflater inflater=(LayoutInflater)getSystemService(Context.LAYOUT_INFLATER_SERVICE);
        final View rowView=inflater.inflate(R.layout.cft_pickup_add_more_layout, null);
        // Add the new row before the add field button.
        parentLinearLayout.addView(rowView, parentLinearLayout.getChildCount() - 1);

    }
    public void onDeleteItem(View view){
        parentLinearLayout.removeView((View) view.getParent());
    }

    private void CftCalculationAccessWebService(String FRTMSR,String chrgwt,String actwt,String cust_Code,String docket_no,String tot_pkgs,EditText  L_edit_static,EditText  B_edit_static,EditText  H_edit_static,EditText  no_of_pkts_edit_static){

       String pickupBranch = Util.getStringPreferences(PrintDocketWiseListActivity.this, Util.PREFS_SESSION_BRANCH_CODE_PICKUP, "");
        //String pickupBranch="XSUL";
        if (Util.isNetworkAvailable(PrintDocketWiseListActivity.this)) {
            ProgressDialog pd = new ProgressDialog(PrintDocketWiseListActivity.this);
            String msg = getResources().getString(R.string.api_loading);
            pd.setMessage(msg);
            pd.setCancelable(false);

            new IsValidPickupCustAsync(PrintDocketWiseListActivity.this, pd, pickupBranch, cust_Code, response -> {
                if (response == null) {
                    Util.showNoResponseFromServer(PrintDocketWiseListActivity.this);
                } else {
                    try {
                        JSONArray jArr = new JSONArray(response);
                        JSONObject jObj = jArr.getJSONObject(0);
                        String flag = jObj.getString("FLAG");
                        String custCode = jObj.getString("CUST_CODE");
                        if (flag.equals("ERROR")) {
                            //Util.showAlertMessage(PrintDocketWiseListActivity.this, "Alert", custCode, 0);
                        } else {
                             suppCftRate = jObj.getString("CFT_RATE");
                             suppCftCompulsory = jObj.getString("CFT_COMPULSORY");
                             suppCftDefaultRate = jObj.getString("CFT_DEFAULT_RATE");
                            // Log.d("cft=>",suppCftRate+", "+suppCftCompulsory+", "+suppCftDefaultRate);
                        }
                    } catch (Exception e) {
                        Util.showAlertMessage(PrintDocketWiseListActivity.this, "Server Issue ", e.getMessage(), 0);
                    }
                }
            }).execute();

            new GetAddedStickerWithCFTAsync(PrintDocketWiseListActivity.this, pd,docket_no,cust_Code,tot_pkgs,FRTMSR,chrgwt,actwt, response -> {
                    if (response == null) {
                        Util.showNoResponseFromServer(PrintDocketWiseListActivity.this);
                    } else {
                        //createChildViewFlag = false;
                        try {
                            JSONObject jsonObj = new JSONObject(response);
                            String flag = jsonObj.getString("FLAG");
                            String FINAL = jsonObj.getString("FINAL");
                            if(flag.equals("SUCCESS")){
                                //Util.customToastView(PrintDocketWiseListActivity.this,FINAL);
                                int size = parentLinearLayout.getChildCount();
                                Log.d("size=>", String.valueOf(size));

                                try {
                                    JSONArray jsonArray = new JSONArray(FINAL);
                                    EditText L_edit = null,B_edit = null,H_edit= null,no_of_pkts_edit= null;
                                    Button onDeleteItem;
                                    Log.d("Length=>", String.valueOf(jsonArray.length()));
                                    for(int i=0; i<jsonArray.length(); i++){
                                        JSONObject jsonObject = jsonArray.getJSONObject(i);
                                        if(i==0){
                                            L_edit_static.setText(jsonObject.getString("length"));
                                            B_edit_static.setText(jsonObject.getString("breadth"));
                                            H_edit_static.setText(jsonObject.getString("height"));
                                            no_of_pkts_edit_static.setText(jsonObject.getString("tot_pkgs"));
                                        }else {
                                            LayoutInflater inflater=(LayoutInflater)getSystemService(Context.LAYOUT_INFLATER_SERVICE);
                                            final View rowView =inflater.inflate(R.layout.cft_pickup_add_more_layout, null);
                                            parentLinearLayout.addView(rowView, parentLinearLayout.getChildCount() - 1);
                                            for(int j=0; j<i; j++){
                                                View view1 = parentLinearLayout.getChildAt(i);
                                                L_edit = view1.findViewById(R.id.L_edit);
                                                B_edit = view1.findViewById(R.id.B_edit);
                                                H_edit = view1.findViewById(R.id.H_edit);
                                                no_of_pkts_edit = view1.findViewById(R.id.no_of_pkts_edit);
                                                onDeleteItem = view1.findViewById(R.id.onDeleteItem1);
                                                onDeleteItem.setVisibility(View.INVISIBLE);
                                                L_edit.setText(jsonObject.getString("length"));
                                                B_edit.setText(jsonObject.getString("breadth"));
                                                H_edit.setText(jsonObject.getString("height"));
                                                no_of_pkts_edit.setText(jsonObject.getString("tot_pkgs"));
                                            }
                                        }
                                    }
                                } catch (JSONException e) {
                                    e.printStackTrace();
                                }
                            }
                        } catch (Exception e) {
                            Util.showAlertMessage(PrintDocketWiseListActivity.this, "Server Issue ", e.getMessage(), 0);
                        }
                    }
                }).execute();


        }else {
            Util.showAlertMessage(PrintDocketWiseListActivity.this,"","Check your Internet",0);
        }
    }

    private String LBHJsonData(ArrayList<Double> list_L,ArrayList<Double> list_B,ArrayList<Double> list_H,ArrayList<Double> list_pkts) {
        JSONArray jArr = new JSONArray();
        for (int i = 0; i < list_L.size(); i++) {
            JSONObject jObj = new JSONObject();
            try {
                jObj.put("length", String.valueOf(list_L.get(i).intValue()));
                jObj.put("breadth", String.valueOf(list_B.get(i).intValue()));
                jObj.put("height", String.valueOf(list_H.get(i).intValue()));
                jObj.put("tot_pkgs", String.valueOf(list_pkts.get(i).intValue()));
                jArr.put(jObj);

            } catch (JSONException e) {
                e.printStackTrace();
                Toast.makeText(PrintDocketWiseListActivity.this, e.getMessage(), Toast.LENGTH_SHORT).show();
            } catch (Exception e) {
                e.printStackTrace();
                Toast.makeText(PrintDocketWiseListActivity.this, e.getMessage(), Toast.LENGTH_SHORT).show();
            }
        }
       return jArr.toString();
        //Log.d("cft_LBHJsonData=>", cft_LBHJsonData);
    }

    private void calculateChargeWtInCFT(PrintDocketDetailsListModel model,String tot_pkgs,EditText  L_edit_static,EditText  B_edit_static,EditText  H_edit_static,EditText  no_of_pkts_edit_static,TextView tv_chrgWT){
        if(!tot_pkgs.equals("")){
            if(!isEmpty(L_edit_static.getText().toString().trim()) && !isEmpty(B_edit_static.getText().toString().trim()) && !isEmpty(H_edit_static.getText().toString().trim())
                    && !isEmpty(no_of_pkts_edit_static.getText().toString().trim()) ){
                ArrayList<Double> list_L = new ArrayList<Double>();
                ArrayList<Double> list_B = new ArrayList<Double>();
                ArrayList<Double> list_H = new ArrayList<Double>();
                ArrayList<Double> list_pkts = new ArrayList<Double>();
                try{
                    Double calculateCFT = 0.00;
                    double cftRate_air = 0,cftRate_surface = 0,cftRate_def_air = 0,cftRate_def_surface = 0;
                    //int charge_actualWt;

                    String[] cftRate_val = suppCftRate.split(",");
                    for(int i=0;i<cftRate_val.length;i++){
                        String[] cftRate_array = cftRate_val[i].split("-");
                        if(cftRate_array[0].equalsIgnoreCase("SURFACE")){
                            cftRate_surface = Double.parseDouble(cftRate_array[1]);
                        }else if(cftRate_array[0].equalsIgnoreCase("AIR")){
                            cftRate_air = Double.parseDouble(cftRate_array[1]);
                        }
                    }
                    String[] cftRate_def_val = suppCftDefaultRate.split(",");
                    for(int i=0;i<cftRate_def_val.length;i++){
                        String[] cftRate_def_array = cftRate_def_val[i].split("-");
                        if(cftRate_def_array[0].equalsIgnoreCase("SURFACE")){
                            cftRate_def_surface = Double.parseDouble(cftRate_def_array[1]);
                        }else if(cftRate_def_array[0].equalsIgnoreCase("AIR")){
                            cftRate_def_air = Double.parseDouble(cftRate_def_array[1]);
                        }
                    }
                    //Log.d("valData=>", String.valueOf(cftRate_surface)+","+String.valueOf(cftRate_air));

                    double finalCftRate_surface = cftRate_surface;
                    double finalCftRate_air = cftRate_air;
                    double finalCftRate_default_surface = cftRate_def_surface;
                    double finalCftRate_default_air = cftRate_def_air;

                    int size = parentLinearLayout.getChildCount();
                    list_L.add(Double.valueOf(L_edit_static.getText().toString()));
                    list_B.add(Double.valueOf(B_edit_static.getText().toString()));
                    list_H.add(Double.valueOf(H_edit_static.getText().toString()));
                    list_pkts.add(Double.valueOf(no_of_pkts_edit_static.getText().toString()));
                    for (int i=1 ; i < size-1 ; i++){
                        View view1 = parentLinearLayout.getChildAt(i);
                        EditText L_edit = view1.findViewById(R.id.L_edit);
                        EditText B_edit = view1.findViewById(R.id.B_edit);
                        EditText H_edit = view1.findViewById(R.id.H_edit);
                        EditText no_of_pkts_edit = view1.findViewById(R.id.no_of_pkts_edit);
                        if(!isEmpty(L_edit.getText().toString()) && !isEmpty(B_edit.getText().toString()) && !isEmpty(H_edit.getText().toString()) && !isEmpty(no_of_pkts_edit.getText().toString())){
                            list_L.add(Double.valueOf(L_edit.getText().toString()));
                            list_B.add(Double.valueOf(B_edit.getText().toString()));
                            list_H.add(Double.valueOf(H_edit.getText().toString()));
                            list_pkts.add(Double.valueOf(no_of_pkts_edit.getText().toString()));
                        }else {
                            Util.showAlertMessage(PrintDocketWiseListActivity.this,"","All fields are mandatory!",0);
                            return;
                        }
                    }
                    for(int i=0;i<list_L.size();i++){
                        calculateCFT = Double.parseDouble(String.format("%.2f",calculateCFT + ((list_L.get(i) * list_B.get(i) * list_H.get(i) * list_pkts.get(i))/1728)));
                    }
                    int chargeWt_val = 0;
                    if(model.getDivCode().equalsIgnoreCase("21") || model.getDivCode().equalsIgnoreCase("24") || model.getDivCode().equalsIgnoreCase("25")){
                        if(finalCftRate_surface != 0.0 || finalCftRate_surface != 0){
                            chargeWt_val = (int)  Math.ceil(calculateCFT * finalCftRate_surface);
                        }else {
                            chargeWt_val = (int)  Math.ceil(calculateCFT * finalCftRate_default_surface);
                        }
                    }else {
                        if(finalCftRate_air != 0.0 || finalCftRate_air != 0){
                            chargeWt_val = (int)  Math.ceil(calculateCFT * finalCftRate_air);
                        }else {
                            chargeWt_val = (int)  Math.ceil(calculateCFT * finalCftRate_default_air);
                        }
                    }
                    ///////// calculate total pkts  //////
                    int LBH_Total_pkts_val=0;
                    for(int j =0;j<list_pkts.size();j++){
                        LBH_Total_pkts_val += list_pkts.get(j);
                    }
                    charge_actualWt=0;
                    if(LBH_Total_pkts_val == Integer.parseInt(tot_pkgs)){
                        if(chargeWt_val <= Integer.parseInt(model.getActWt())){
                            charge_actualWt= Integer.parseInt(model.getActWt());
                        }else {
                            charge_actualWt = chargeWt_val;
                        }
                        submitStickerWithCft = true;
                        cft_LBHJsonData="";
                        cft_LBHJsonData = LBHJsonData(list_L,list_B,list_H,list_pkts);
                        tv_chrgWT.setText("Charge Weight: "+charge_actualWt);
                    }else {
                        submitStickerWithCft = false;
                        Util.customToastView(PrintDocketWiseListActivity.this,"Please enter valid CFT total pkts!");
                        return;
                    }
                }catch (Exception e){
                    e.getMessage();
                    Util.showAlertMessage(PrintDocketWiseListActivity.this, "cft calculate issue ", e.getMessage(), 0);
                }
            }else {
                Util.customToastView(PrintDocketWiseListActivity.this,"Please enter CFT!");
                return;
            }
        }else {
            Util.customToastView(PrintDocketWiseListActivity.this,"Please enter packets!");
            return;
        }
    }

    public class addMoreStickerWithCFT extends AsyncTask<String, Void, ArrayList<String>> {
        String packetNo,dwbNo,bkgBranch,dlyBranch,cust_code,actwt,chrgwt,dim,submitFlag,frtMsr;
        ProgressDialog dialog;
        final String NAMESPACE = "http://tempuri.org/";
        final String METHOD = MethodsConstants.METHOD_Add_Sticker_Dim;
        public String responce;
        public ArrayList<String> values;
        private WeakReference<Activity> ref;
        private Dialog dg;


        public addMoreStickerWithCFT(Activity activity,String packetNo,String dwbNo, String bkgBranch,String dlyBranch,String cust_code,String dim,String actwt,String chrgwt,String submitFlag,String frtMsr,Dialog dg){
            this.packetNo = packetNo;
            this.dwbNo = dwbNo;
            this.bkgBranch = bkgBranch;
            this.dlyBranch = dlyBranch;
            this.cust_code = cust_code;
            this.actwt  = actwt;
            this.chrgwt  = chrgwt;
            this.dim = dim;
            this.submitFlag = submitFlag;
            this.dg = dg;
            this.frtMsr = frtMsr;
            this.ref = new WeakReference<Activity>(activity);
        }
        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            dialog = new ProgressDialog(ref.get());
            dialog.setMessage("Packet add please wait...");
            dialog.setCancelable(false);
            dialog.show();
        }

        @Override
        protected ArrayList<String> doInBackground(String... strings) {
            SoapSerializationEnvelope envelope = new SoapSerializationEnvelope(SoapEnvelope.VER11);
            SoapObject request = new SoapObject(NAMESPACE, METHOD);
            request.addProperty("imei_no", Util.getStringPreferences(ref.get(), Util.PREFS_IMEI, ""));
            request.addProperty("sim_no", Util.getStringPreferences(ref.get(), Util.PREFS_SIMID, ""));
            request.addProperty("docket_no",dwbNo);
            request.addProperty("cust_code",cust_code);
            request.addProperty("tot_pkgs",packetNo);
            request.addProperty("bkg_branch",Util.getStringPreferences(ref.get(), Util.PREFS_SESSION_BRANCH_CODE_PICKUP, ""));
            request.addProperty("bkg_ba",Util.getStringPreferences(ref.get(), Util.PREFS_SESSION_BA_CODE_PICKUP, ""));
            request.addProperty("dim",dim);
            request.addProperty("actwt",actwt);
            request.addProperty("chrgwt",chrgwt);
            request.addProperty("flag",submitFlag);
            request.addProperty("FRTMSR",frtMsr);

            Log.d("addpacketNo=>", request.toString());
            envelope.dotNet = true;
            envelope.setAddAdornments(false);
            envelope.setOutputSoapObject(request);
            HttpTransportSE httpTransport = new HttpTransportSE(Util.TestURL(ref.get()));
            try {
                httpTransport.call(NAMESPACE + METHOD, envelope);

                SoapPrimitive response = (SoapPrimitive) envelope.getResponse();
                Log.d("addpacketNo=>", response.toString());
                responce = response.toString();
            } catch (IOException e) {
                e.printStackTrace();
            } catch (XmlPullParserException e) {
                e.printStackTrace();
            }
            return values;
        }
        @Override
        protected void onPostExecute(ArrayList<String> aVoid) {
            super.onPostExecute(aVoid);
            dialog.dismiss();
            if(responce != null) {
                try {
                    JSONObject jsonObj = new JSONObject(responce);
                    String flag = jsonObj.getString("FLAG");
                    String FINAL = jsonObj.getString("FINAL");
                    if(flag.equals("SUCCESS")){
                        Util.customToastView(ref.get(),FINAL);
                        //new PickUp_Summary_Report().syncEstickersAfterAddPacket(ref.get());
                        dg.dismiss();
                        finish();

                    }else {
                        Util.customToastView(ref.get(),FINAL);
                    }

                }catch (Exception e){
                    Toast.makeText(ref.get(),"some issue from server side!",Toast.LENGTH_LONG).show();
                }
            }else {
                Toast.makeText(ref.get(),"some issue from server side!!",Toast.LENGTH_LONG).show();
            }
        }
    }


}
