package com.tciexp.ba.user.ba.pickup.helper;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ListView;
import android.widget.SearchView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;

import com.tciexp.ba.R;
import com.tciexp.ba.soap_sync_data.GetBkgDlyCustForLocationAsync;
import com.tciexp.ba.tab.pager.Cust_Code_ID;
import com.tciexp.ba.tab.pager.DBHandler_Cl;
import com.tciexp.ba.user.ba.Data_Sync_Submenu;
import com.tciexp.ba.util.StringResponseAsync;
import com.tciexp.ba.util.Util;

import java.util.List;

/**
 * Created by IT_NAVDEEP on 12/13/2017.
 */

public class AllCustomerSearchActivity extends Activity {
    private static final String TAG = "AllCustSearchActivity";
    private ListView mCustomerListview;
    private SearchView mSearchCustomer;
    private TextView mHeading;
    private AllCustomersHelpAdapter adapter = null;
    private List<Cust_Code_ID>custList;
    String customersForLocation;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.all_customers_help);

        Util.orientationForOreo(this);

        mHeading = (TextView) findViewById(R.id.txt_custom_dialog_title);
        mCustomerListview = (ListView) findViewById(R.id.list_customers);
        mSearchCustomer = (SearchView) findViewById(R.id.search_Customer);
        // Change SearchView text color
        int id = mSearchCustomer.getContext().getResources().getIdentifier("android:id/search_src_text", null, null);
        TextView textView = (TextView) mSearchCustomer.findViewById(id);
        textView.setTextColor(Color.BLACK);
        setCustomerSearchListner();

        Intent intent = getIntent();
        customersForLocation = intent.getStringExtra("custForLocation");
        String customersType = intent.getStringExtra("customersType");

/*        Gson gson = new Gson();

//        List<Cust_Code_ID> custList = gson.fromJson(cutomerStr, String.class);

        List<Cust_Code_ID> custList = (List<Cust_Code_ID>) gson.fromJson(cutomerStr, List.class);

        Log.d(TAG, "customer: " + custList.toString());

        adapter = new AllCustomersHelpAdapter(this, custList);*/

        if(customersForLocation.equals("custForLocationFlag")){
            if(!Util.getStringPreferences(this, "searchBranch_forLocation", "").equalsIgnoreCase(customersType)){
                setAdaptorForLocationData(this,customersType);
            }else {
                DBHandler_Cl handler = new DBHandler_Cl(this);
                final List<Cust_Code_ID> custList = handler.getAllCustomers("L");
                adapter = new AllCustomersHelpAdapter(AllCustomerSearchActivity.this, custList);
                mCustomerListview.setAdapter(adapter);
            }
        }else {
            DBHandler_Cl handler = new DBHandler_Cl(this);
            if(customersType.equals("CounterBkg")){
                custList = handler.getAllCustomers("Y");
            }else {
                custList = handler.getAllCustomers("N");
            }
            adapter = new AllCustomersHelpAdapter(this, custList);
            mCustomerListview.setAdapter(adapter);
        }

        mCustomerListview.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                Intent intent = getIntent();
                intent.putExtra("custCode", adapter.getSearchList().get(position).getCustCode());
                intent.putExtra("custName", adapter.getSearchList().get(position).getCustName());
                intent.putExtra("custAddress", adapter.getSearchList().get(position).getCustAddress());

                Cust_Code_ID allCusts = (Cust_Code_ID) adapter.getItem(position);
                String tbbFlag = allCusts.getCustTbbFlag();
                intent.putExtra("custTbbFlag", tbbFlag);
                intent.putExtra(Data_Sync_Submenu.MOBILE, allCusts.getCnorMobile());
                setResult(RESULT_OK, intent);
                finish();
            }
        });

        if(customersForLocation.equals("pickupCustLocation")){
            runOnUiThread(new Runnable() {
                @Override
                public void run() {
                    String custCode =  Util.getStringPreferences(AllCustomerSearchActivity.this,"selectedCustCode","");
                    mSearchCustomer.setQuery(custCode,false);
                }
            });
        }
    }

    private void setCustomerSearchListner() {
        mSearchCustomer.setOnCloseListener(new SearchView.OnCloseListener() {
            @Override
            public boolean onClose() {
                mHeading.setText("Cust Name");
                return false;
            }
        });

        mSearchCustomer.setOnSearchClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                mHeading.setText("");
            }
        });

        mSearchCustomer.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                return false;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                if (adapter != null) {
                    adapter.filter(newText);
                    adapter.notifyDataSetChanged();
                }
                return false;
            }
        });
    }


    public void setAdaptorForLocationData(Context context, String custSearchType){
        new GetBkgDlyCustForLocationAsync(context, custSearchType, new StringResponseAsync() {
            @Override
            public void onApiResult(String result) {
                try{
                    if(result.equals("null")) {
                        getCustData(context);
                        Util.saveStringPreferences( context,"searchBranch_forLocation",custSearchType);
                    }else {
                        Util.customToastView(context,result);
                        finish();
                    }
                }catch (Exception e){
                    Toast.makeText(context,"Please try again.. location gating some issue.",Toast.LENGTH_LONG).show();
                }
            }
        }).execute();
    }
    public void getCustData(Context context){
        DBHandler_Cl handler = new DBHandler_Cl(context);
        final List<Cust_Code_ID> custList = handler.getAllCustomers("L");
        adapter = new AllCustomersHelpAdapter(AllCustomerSearchActivity.this, custList);
        mCustomerListview.setAdapter(adapter);
    }
}
