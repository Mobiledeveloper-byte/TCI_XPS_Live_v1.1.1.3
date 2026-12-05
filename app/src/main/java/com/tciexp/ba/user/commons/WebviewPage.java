package com.tciexp.ba.user.commons;

import android.app.ActionBar;
import android.app.Activity;
import android.app.AlertDialog;
import android.app.ProgressDialog;
import android.content.DialogInterface;
import android.content.DialogInterface.OnClickListener;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.util.Log;
import android.view.MenuItem;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Toast;

import androidx.appcompat.widget.Toolbar;

import com.tciexp.ba.R;


public class WebviewPage extends Activity {

    WebView webview;
    String url, strHeading, strLink;
    private static final String TAG = "Main";
    private ProgressDialog progressBar;
    private Toolbar mToolbar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // TODO Auto-generated method stub
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_webview);
//        mToolbar = (Toolbar) findViewById(R.id.toolbar);
//        setSupportActionBar(mToolbar);
//        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
//        mToolbar.setBackgroundColor(getResources().getColor(R.color.colorPrimary));
        webview = (WebView) findViewById(R.id.activity_webview);
        WebSettings settings = webview.getSettings();
        settings.setJavaScriptEnabled(true);
        webview.setScrollBarStyle(WebView.SCROLLBARS_OUTSIDE_OVERLAY);
        settings.setBuiltInZoomControls(true);
        settings.setSupportZoom(true);
        try {
            strHeading = getIntent().getStringExtra("heading");
//			getSupportActionBar().setTitle(strHeading);
            strLink = getIntent().getStringExtra("link");
        } catch (Exception e) {
            // TODO: handle exception

        }
        // Set ActionBar
        ActionBar actionBar = getActionBar();
        if (actionBar != null) {
            actionBar.setIcon(R.drawable.tci_express_logo_main);
            actionBar.setDisplayShowTitleEnabled(false);
            actionBar.setDisplayHomeAsUpEnabled(true);
            actionBar.setBackgroundDrawable(new ColorDrawable(getResources().getColor(R.color.white)));
            actionBar.show();
        }


        final AlertDialog alertDialog = new AlertDialog.Builder(WebviewPage.this).create();
        progressBar = ProgressDialog.show(WebviewPage.this, null, "Loading...");
        webview.setWebViewClient(new WebViewClient() {
            public boolean shouldOverrideUrlLoading(WebView view, String url) {
                Log.i(TAG, "Processing webview url click...");
                view.loadUrl(url);
                return true;
            }

            public void onPageFinished(WebView view, String url) {
                Log.i(TAG, "Finished loading URL: " + url);
                if (progressBar.isShowing()) {
                    progressBar.dismiss();
                }
            }

            public void onReceivedError(WebView view, int errorCode, String description, String failingUrl) {
                Log.e(TAG, "Error: " + description);
                Toast.makeText(WebviewPage.this, "Oh no! " + description, Toast.LENGTH_SHORT).show();
                alertDialog.setTitle("Error");
                alertDialog.setMessage(description);
                alertDialog.setButton("OK", new OnClickListener() {
                    public void onClick(DialogInterface dialog, int which) {
                        return;
                    }
                });
                alertDialog.show();
            }
        });
        webview.loadUrl(strLink);
        //new GetLink().execute();

    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        // Handle action bar item clicks here. The action bar will
        // automatically handle clicks on the Home/Up button, so long
        // as you specify a parent activity in AndroidManifest.xml.
        int id = item.getItemId();

        //noinspection SimplifiableIfStatement
        if (id == android.R.id.home) {
            finish();
            return true;
        }

        return super.onOptionsItemSelected(item);
    }
    /*class GetLink extends AsyncTask<Void, Void, Void>
    {
    	ProgressDialog pDialog;
    	String response;
    	@Override
    	protected void onPreExecute() {
    		// TODO Auto-generated method stub
    		pDialog=new ProgressDialog(WebviewPage.this);
    		pDialog.setMessage("Please Wait...");
    		pDialog.show();
    		super.onPreExecute();
    	}
    	@Override
    	protected Void doInBackground(Void... params) {
    		// TODO Auto-generated method stub
    		JSONObject jsonObject=null;
    		EmpDetails empDetails=new EmpDetails();
    		String strEmpDetails=empDetails.GetEmpDetails(WebviewPage.this);
    		try {
    			jsonObject=new JSONObject();
        		jsonObject.put("LinkType", strLinkType);
        		
			} catch (Exception e) {
				// TODO: handle exception
				e.printStackTrace();
			}
    		HashMap<String, String> map=new HashMap<>();
    		map.put("strParam", jsonObject.toString());
    		map.put("EmpParam", strEmpDetails);
    		CRMSoapCall crmsoap=new CRMSoapCall();
    		response=crmsoap.SoapCalling(CRMwebservice.URL(), "AppWebLink", CRMwebservice.NameSpace(), map);
    		
    		return null;
    	}
    	@Override
    	protected void onPostExecute(Void result) {
    		// TODO Auto-generated method stub
    		pDialog.dismiss();
    		
    		
    		if (response.equalsIgnoreCase("null")) {
				CRMAlertBox alert=new CRMAlertBox(WebviewPage.this);
				alert.setMessage("Your Dashboard is UnderDevelopment try some other time..");
				alert.setButton("Ok", new OnClickListener() {
					
					@Override
					public void onClick(DialogInterface dialog, int which) {
						// TODO Auto-generated method stub
						finish();
					}
				});
				alert.show();
			}



    		 
    		super.onPostExecute(result);
    	}
    }*/
}
