package com.tciexp.ba.tcixps.delevery;

import com.tciexp.ba.R;
import com.tciexp.ba.util.Util;

import android.annotation.SuppressLint;
import android.app.ActionBar;
import android.app.Activity;
import android.app.Dialog;
import android.app.DownloadManager;
import android.app.ProgressDialog;
import android.app.DownloadManager.Request;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.util.Log;
import android.view.View;
import android.view.View.OnClickListener;
import android.widget.TextView;
import android.widget.Toast;

public class Download_APK extends Activity{
	private ProgressDialog pDialog;
	public static final int progress_bar_type = 0; 
	public static final int progress_bar_complet = 0; 
	Context context;
	String url_link=null;
	TextView downloadapk, titleba_download101;
	@SuppressLint("NewApi")
	protected void onCreate(Bundle savedInstanceState) 	{
		super.onCreate(savedInstanceState);
		setContentView(R.layout.download_apk);
		
		context=this;
		
		ActionBar actionBar = getActionBar();
		
	    actionBar.setIcon(R.drawable.tci_express_logo_main);
	    
	    actionBar.show();
	    
	    actionBar.setDisplayShowTitleEnabled(false);
		
	    getActionBar().setDisplayHomeAsUpEnabled(true);
	    
		actionBar.setBackgroundDrawable(new ColorDrawable(Color.parseColor("#FFFFFF")));
		
        Intent intent = getIntent();
		
        url_link = intent.getExtras().getString("URL_APK");

        Log.e("url_link", Util.APP_VERSION);

		titleba_download101=(TextView)findViewById(R.id.titleba_download101);
		titleba_download101.setText("New Version("+ Util.APP_VERSION +")");

        downloadapk=(TextView)findViewById(R.id._dnload_102);

        downloadapk.setOnClickListener(new OnClickListener()
        {
			
			@Override
			public void onClick(View v) 
			{
				startDownload();
				//checkUpdateAndRedirectPlayStore();
				
			}
		});
}
	
	
	@Override
	protected Dialog onCreateDialog(int id) 
	{
		switch (id) 
		{
		case progress_bar_type:
			//pDialog = new ProgressDialog(context, R.style.MyTheme);
			pDialog = new ProgressDialog(context);
			pDialog.setMessage("APK is downloading please wait a moment...");
			pDialog.setCancelable(false);
			pDialog.show();
			return pDialog;
			
		default:
			//pDialog.setMessage("Download is Completed");
			return null;
		}
	}
	
	@SuppressWarnings("deprecation")
	public void startDownload() 
	{   
		//String line4="http://www.tcil.com/tcil_application/tcil_mobile_app/tcil_mobile_app.apk";
		String ak = url_link.substring(url_link.lastIndexOf("/"));
		//String url = line4;
		Log.d("ak", ak);
		Log.d("url", url_link);
        @SuppressWarnings("unused")
		DownloadManager mManager = (DownloadManager) getSystemService(Context.DOWNLOAD_SERVICE);
        Request mRqRequest = new Request(
                Uri.parse(url_link));
        mRqRequest.setDescription("TCIL MOBILE APP");
        
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.BASE) {
        	mRqRequest.allowScanningByMediaScanner();
        	mRqRequest.setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED);
		}
        mRqRequest.setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, ak);
//        mRqRequest.setDestinationUri(Uri.parse("give your local path"));
        DownloadManager manager = (DownloadManager) getSystemService(Context.DOWNLOAD_SERVICE);
		manager.enqueue(mRqRequest);
        //long idDownLoad=mManager.enqueue(mRqRequest);
       showDialog(progress_bar_type);
    }
	DownLoadComplte mDownload;

   
	@Override
    protected void onStart() {
        super.onStart();
        mDownload = new DownLoadComplte();
        registerReceiver(mDownload, new IntentFilter(
                DownloadManager.ACTION_DOWNLOAD_COMPLETE));
       //dismissDialog(progress_bar_type);

    }

    @SuppressWarnings("deprecation")
	protected void onDestroy1() {
        super.onDestroy();
        unregisterReceiver(mDownload);
       dismissDialog(progress_bar_type);
    }

    private class DownLoadComplte extends BroadcastReceiver 
    {
		@SuppressWarnings("deprecation")
		@Override
        public void onReceive(Context context, Intent intent) 
        {
            if (intent.getAction().equalsIgnoreCase(
                    DownloadManager.ACTION_DOWNLOAD_COMPLETE)) 
            {
            	Toast.makeText(context, "APK is downloaded.Please click and install new APK", Toast.LENGTH_LONG).show();
               viewDownload();
            }
            dismissDialog(progress_bar_type);
            viewDownload();
        }
    }


     public void viewDownload() 
     {
      Intent mView = new Intent();
       mView.setAction(DownloadManager.ACTION_VIEW_DOWNLOADS);
       startActivity(mView);
       //android.os.Process.killProcess(android.os.Process.myPid()); 
     }

	private void checkUpdateAndRedirectPlayStore(){
		try {
			startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("https://play.google.com/store/apps/details?id=com.tciexp.ba")));
		} catch (Exception e) {
			e.getMessage();
		}
	}
}