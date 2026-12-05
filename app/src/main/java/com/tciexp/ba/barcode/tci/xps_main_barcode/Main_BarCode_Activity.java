package com.tciexp.ba.barcode.tci.xps_main_barcode;

import com.tciexp.ba.R;

import android.app.ActionBar;
import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.View;
import android.view.View.OnClickListener;
import android.widget.Button;

public class Main_BarCode_Activity extends Activity
{
	Context context;
	protected void onCreate(Bundle savedInstanceState) 
	{
		super.onCreate(savedInstanceState);
		setContentView(R.layout.barcode_activity_main);
		
        context=this;
		
		ActionBar actionBar = getActionBar();
		
	    //actionBar.setIcon(R.drawable.tci_xps_i_radio);
	    
	    actionBar.show();
	    
	    actionBar.setDisplayShowTitleEnabled(false);
		
	    getActionBar().setDisplayHomeAsUpEnabled(true);
	    
		
		
		Button scan=(Button)findViewById(R.id.scan_button_101);
		scan.setOnClickListener(new OnClickListener() 
		{
			
			@Override
			public void onClick(View v) 
			{
				Intent i=new Intent(Main_BarCode_Activity.this,CaptureActivity.class);
				startActivity(i);
				
			}
		});
}
	
	public boolean onCreateOptionsMenu(Menu menu) 
	{
		
		menu.add("BAR CODE").setShowAsAction(1);
		// Log.d("Err", tableRow.getProperty(0).toString());
		
	    return true;
	}
}