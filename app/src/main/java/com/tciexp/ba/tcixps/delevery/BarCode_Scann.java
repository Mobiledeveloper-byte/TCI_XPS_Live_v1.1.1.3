package com.tciexp.ba.tcixps.delevery;


import com.tciexp.ba.R;

import com.tciexp.ba.barcode.util.IntentIntegrator;
import com.tciexp.ba.barcode.util.IntentResult;

import android.os.Bundle;
import android.annotation.SuppressLint;
import android.app.ActionBar;
import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.View.OnClickListener;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;


public class BarCode_Scann extends Activity implements OnClickListener 
{

	//UI instance variables
	private Button scanBtn;
	private TextView formatTxt, contentTxt;
	 String branchrs_code,bars_rcode,ba_name_dt;
	@SuppressLint("NewApi")
	@Override
	protected void onCreate(Bundle savedInstanceState) 
	{
		super.onCreate(savedInstanceState);
		setContentView(R.layout.barcode_scann);

		
		scanBtn = (Button)findViewById(R.id.scan_button);
		formatTxt = (TextView)findViewById(R.id.scan_format);
		contentTxt = (TextView)findViewById(R.id.scan_content);

		Intent intent = getIntent();
		 
	    branchrs_code = intent.getExtras().getString("BRANCH_CODE");
	    
	    bars_rcode = intent.getExtras().getString("BA_CODE");
	    
	    ba_name_dt=intent.getExtras().getString("BA_NAME");
		
        ActionBar actionBar = getActionBar();
		
	    actionBar.setIcon(R.drawable.tci_express_logo_main);
	    
	    actionBar.show();
	    
	    actionBar.setDisplayShowTitleEnabled(false);
		
		actionBar.setBackgroundDrawable(new ColorDrawable(Color.parseColor("#FFFFFF")));
		
		getActionBar().setDisplayHomeAsUpEnabled(true);
		  
		  scanBtn.setOnClickListener(this);
	}

	
	
	public void onClick(View v)
	{
		//check for scan button
		if(v.getId()==R.id.scan_button)
		{
			//instantiate ZXing integration class
			IntentIntegrator scanIntegrator = new IntentIntegrator(this);
			//start scanning
			scanIntegrator.initiateScan();
		}
	}

	public void onActivityResult(int requestCode, int resultCode, Intent intent) 
	{
		//retrieve result of scanning - instantiate ZXing object
		IntentResult scanningResult = IntentIntegrator.parseActivityResult(requestCode, resultCode, intent);
		//check we have a valid result
		if (scanningResult != null) {
			//get content from Intent Result
			String scanContent = scanningResult.getContents();
			//get format name of data scanned
			String scanFormat = scanningResult.getFormatName();
			//output to UI
			formatTxt.setText("FORMAT: "+scanFormat);
			contentTxt.setText("CONTENT: "+scanContent);
		}
		else{
			//invalid scan data or scan canceled
			Toast toast = Toast.makeText(getApplicationContext(), 
					"No scan data received!", Toast.LENGTH_SHORT);
			toast.show();
		}
	}
	
	public boolean onCreateOptionsMenu(Menu menu) 
	{
		
		menu.add(ba_name_dt.toString()).setShowAsAction(1);
		// Log.d("Err", tableRow.getProperty(0).toString());
		
	    return true;
	}
	@Override
	public boolean onOptionsItemSelected(MenuItem item) 
	{
	    switch (item.getItemId()) 
	    {
	   
	    case android.R.id.home:
	       BarCode_Scann.this.finish();
	        return true;
	    }
	    return super.onOptionsItemSelected(item);
	}

}

