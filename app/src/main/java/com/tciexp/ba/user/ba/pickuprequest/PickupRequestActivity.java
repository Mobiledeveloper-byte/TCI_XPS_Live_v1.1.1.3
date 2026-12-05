package com.tciexp.ba.user.ba.pickuprequest;

import android.content.Context;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.SearchView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.tciexp.ba.R;
import com.tciexp.ba.model.NameValueModel;
import com.tciexp.ba.util.Util;

import java.util.ArrayList;

public class PickupRequestActivity extends AppCompatActivity {
    // ActionBar widgets
    private TextView tbTxtUserName;
    private ImageButton imgBack;
    private ReportListAdapter adapter;
    private ListView pickupReqList;
    private TextView mHeading;
    private SearchView mSearchView;
    private LinearLayout customToolbar;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.generic_listview);

        initViews();
        setHeadingBar();
        getPickupRequestDetails();
        setBellMsgVisibilityInMainMenu();
    }

    private void setHeadingBar() {
        imgBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
        String userName = Util.getStringPreferences(this, Util.PREFS_SESSION_BA_NAME, "");
        tbTxtUserName.setText(userName);
    }

    private void initViews() {
        // Toolbar
        customToolbar = findViewById(R.id.ll_custom_toolbar);
        customToolbar.setVisibility(View.VISIBLE);

        mHeading = findViewById(R.id.txt_generic_heading);
        mHeading.setText("Pickup Request Detail");

        imgBack = findViewById(R.id.ibtn_toolbar_go_back);
        tbTxtUserName = findViewById(R.id.txt_toolbar_employee_name);
        pickupReqList = findViewById(R.id.generic_listview);
        mSearchView = findViewById(R.id.search_damrage_list);
        mSearchView.setVisibility(View.GONE);
    }

    private void setBellMsgVisibilityInMainMenu() {
        Util.saveBoolPreferences(this, Util.PREFS_BELL_MSG_COUNTER_INVISIBILE, true);
    }

    private void getPickupRequestDetails() {
        new PickupReqAsync(this, (response, error, IS_SUCCESS, ERROR_MSG, TOAST_ERROR, MESSAGE, HEADING) -> {
            onResponseFromApi(response, error, IS_SUCCESS, ERROR_MSG, TOAST_ERROR, MESSAGE, HEADING);
        }).execute();
    }

    private void onResponseFromApi(ArrayList<ArrayList<NameValueModel>> result, Exception error,
                                   String IS_SUCCESS, String ERROR_MSG, String TOAST_ERROR,
                                   String MESSAGE, String HEADING) {
        Context context = this;
        if (result != null) {
            if (error == null) {
                if (!IS_SUCCESS.equals("SUCCESS")) {
                    Util.showAlertMessage(this, MESSAGE, MESSAGE, 0);
                } else {
                    // Set heading of option
                    mHeading.setText(HEADING != null ? HEADING : "Pickup Request Detail");

                    if (result.size() > 0) {
                        populatePickupReqList(result);
                    } else {
                        // Show method from webservice
                        Util.showAlertMessage(this, "", "No record exist", 0);
//                        Toast.makeText(context, TOAST_ERROR, Toast.LENGTH_SHORT).show();
                    }
                }
            } else {
//                String msg = context.getResources().getString(R.string.alert_someting_wrong);
                Toast.makeText(context, error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        } else {
            String msg = context.getResources().getString(R.string.alert_msg_server_error);
            Util.showAlertMessage(context, "", msg, 0);
        }
    }

    private void populatePickupReqList(ArrayList<ArrayList<NameValueModel>> result) {
        if (result.size() > 0) {
            adapter = new ReportListAdapter(this, result);
            pickupReqList.setAdapter(adapter);
        } else {
            Toast.makeText(this, "No item to show", Toast.LENGTH_SHORT).show();
        }
    }
}
