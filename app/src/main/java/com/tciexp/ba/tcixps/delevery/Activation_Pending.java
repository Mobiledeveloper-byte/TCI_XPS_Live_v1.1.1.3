package com.tciexp.ba.tcixps.delevery;

import com.tciexp.ba.R;

import android.annotation.SuppressLint;
import android.app.ActionBar;
import android.app.Activity;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.view.View;
import android.view.View.OnClickListener;
import android.widget.Button;
import android.widget.TextView;

public class Activation_Pending extends Activity
{
	Button c_Ok;
	TextView tv1;
	Context context;
	@SuppressLint("NewApi")
	protected void onCreate(Bundle savedInstanceState) 
	{
		super.onCreate(savedInstanceState);
		setContentView(R.layout.activation_pending);
		
		context=this;
		ActionBar actionBar = getActionBar();
	    actionBar.setIcon(R.drawable.tci_express_logo_main);
	    actionBar.show();
	    actionBar.setDisplayShowTitleEnabled(false);
	    getActionBar().setDisplayHomeAsUpEnabled(true);
		actionBar.setBackgroundDrawable(new ColorDrawable(Color.parseColor("#FFFFFF")));
		
		c_Ok=(Button)findViewById(R.id.custok_activation);
		tv1=(TextView)findViewById(R.id.text_activation_102);
		
		tv1.setText("Thank You for using Application! Please wait for Approval.");
		
		c_Ok.setOnClickListener(new OnClickListener() 
		{
			
			@Override
			public void onClick(View v) 
			{
				   Verify_OTP.stopApp12 = true;
			       
					onDestroy();
					
					android.os.Process.killProcess(android.os.Process.myPid());
				 
			}
		});
}
	
	
	
	
}