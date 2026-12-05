package com.tciexp.ba.tcixps.delevery;

import com.tciexp.ba.R;

import android.annotation.SuppressLint;
import android.app.ActionBar;
import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.view.View;
import android.view.View.OnClickListener;
import android.widget.Button;
import android.widget.TextView;

public class Custome_Message extends Activity
{
	Button c_Ok;
	TextView tv1;
	Context context;
	@SuppressLint("NewApi")
	protected void onCreate(Bundle savedInstanceState) 
	{
		super.onCreate(savedInstanceState);
		setContentView(R.layout.custome_message);
		
		context=this;
		ActionBar actionBar = getActionBar();
	    actionBar.setIcon(R.drawable.tci_express_logo_main);
	    actionBar.show();
	    actionBar.setDisplayShowTitleEnabled(false);
	    getActionBar().setDisplayHomeAsUpEnabled(true);
		actionBar.setBackgroundDrawable(new ColorDrawable(Color.parseColor("#FFFFFF")));
		
		c_Ok=(Button)findViewById(R.id.custok);
		tv1=(TextView)findViewById(R.id.text_view_c2__line1);

		// message Change in version 1.0.0.8

		Intent extra = getIntent();
		String msg = extra.getStringExtra("message") == null ? "" : extra.getStringExtra("message");
		tv1.setText(msg);

//		tv1.setText("Your Registration is Pending for Aprroval by Regional Office! Please contact it.");
		
		c_Ok.setOnClickListener(new OnClickListener() 
		{
			
			@Override
			public void onClick(View v) 
			{
				    MainActivity.stopApp = true;
			       
					onDestroy();
					
					Custome_Message.this.onDestroy();
					
					System.exit(0);
					
					android.os.Process.killProcess(android.os.Process.myPid());
				 
			}
		});
}
	
	
	
	
}