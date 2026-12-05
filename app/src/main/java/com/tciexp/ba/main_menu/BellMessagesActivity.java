package com.tciexp.ba.main_menu;

import android.app.ActionBar;
import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.webkit.WebView;
import android.widget.ListView;


import androidx.annotation.Nullable;

import com.tciexp.ba.R;
import com.tciexp.ba.model.NameValueModel;
import com.tciexp.ba.util.Util;

import java.util.ArrayList;

/**
 * Created by IT_NAVDEEP on 3/28/2018.
 */

public class BellMessagesActivity extends Activity {
    private ListView mMessageList;
    private ArrayList<ArrayList<NameValueModel>> result;
    private static final String TAG = BellMessagesActivity.class.getName();
    private String HtmlData;
    WebView loadHtmlData;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        //setContentView(R.layout.generic_listview);
        setContentView(R.layout.bell_msg_row);

        ActionBar actionBar = getActionBar();
        Util.setCustomNewActionBar(actionBar);
        getActionBar().setDisplayHomeAsUpEnabled(true);



        loadHtmlData = findViewById(R.id.loadHtmlData);
        loadHtmlData.getSettings().setBuiltInZoomControls(true);
        Intent extra = getIntent();
        HtmlData = extra.getExtras().getString("result");
        loadHtmlData.loadData(HtmlData, "text/HTML", "UTF-8");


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
                finish();
                break;
        }
        return super.onOptionsItemSelected(item);
    }

}
