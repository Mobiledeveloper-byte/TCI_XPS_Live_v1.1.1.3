package com.tciexp.ba.main_menu.bod_customer;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.ListView;
import android.widget.SearchView;
import android.widget.TextView;

import androidx.annotation.Nullable;

import com.tciexp.ba.R;
import com.tciexp.ba.main_menu.bod_customer.model.BodCustomerModel;

import java.util.ArrayList;

/**
 * Created by IT_NAVDEEP on 1/30/2018.
 */

public class BodCustomerListActivity extends Activity {
    private ListView mCustomerListview;
    private SearchView mSearchCustomer;
    private TextView mHeading, mTbbTitle,txt_title_Gstin;
    private AllBodCustomerHelpAdapter adapter = null;
    private Intent extras;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.all_customers_help);

        mHeading = findViewById(R.id.txt_custom_dialog_title);
        mTbbTitle = findViewById(R.id.txt_title_TBB);
        txt_title_Gstin = findViewById(R.id.txt_title_Gstin);
        mCustomerListview = findViewById(R.id.list_customers);
        mSearchCustomer = findViewById(R.id.search_Customer);
        // Change SearchView text color
        int id = mSearchCustomer.getContext().getResources().getIdentifier("android:id/search_src_text", null, null);
        TextView textView = mSearchCustomer.findViewById(id);
        textView.setTextColor(Color.BLACK);
        setCustomerSearchListner();

        mTbbTitle.setVisibility(View.GONE);
        txt_title_Gstin.setVisibility(View.VISIBLE);
        // Get Intent Extras
        extras = getIntent();
        @SuppressWarnings("handled") @SuppressLint("handled")
        ArrayList<BodCustomerModel> custList = (ArrayList<BodCustomerModel>)
                extras.getSerializableExtra("bodCustList");
        adapter = new AllBodCustomerHelpAdapter(this, custList);
        mCustomerListview.setAdapter(adapter);

        // SET Heading Text
        String branchCode = extras.getStringExtra("branchCode");
        if (branchCode != null) {
            mHeading.setText(new StringBuilder("").append(branchCode).append(" - ").append("BOD CUSTOMER"));
        } else {
            mHeading.setText(new StringBuilder("").append("BOD CUSTOMER"));
        }

        // For SDC(Special Delivery Customer)
        if (isSdcCustomer()) {
            if (branchCode != null) {
                mHeading.setText(new StringBuilder("").append(branchCode).append(" - ").append("SDC CUSTOMER"));
            } else {
                mHeading.setText(new StringBuilder("").append("SDC CUSTOMER"));
            }
        }
    }

    public boolean isSdcCustomer() {
        return extras.getBooleanExtra("isSdcCustomer", false);
    }

    private void setCustomerSearchListner() {
        mSearchCustomer.setOnCloseListener(new SearchView.OnCloseListener() {
            @Override
            public boolean onClose() {
                if (isSdcCustomer()) {
                    mHeading.setText("SDC Customer List");
                } else {
                    mHeading.setText("BOD Customer List");
                }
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
}
