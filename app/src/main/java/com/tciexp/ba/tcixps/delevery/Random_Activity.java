package com.tciexp.ba.tcixps.delevery;


import com.tciexp.ba.R;
import com.tciexp.ba.user.ba.pickup.PickupNewActivity;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.View.OnClickListener;
import android.widget.Button;

public class Random_Activity extends Activity
{
	Context context;
	Button randome,series;
	protected void onCreate(Bundle savedInstanceState) 
	{
		super.onCreate(savedInstanceState);
		setContentView(R.layout.randome_layout);
		context=this;
		
		
  }
	
	protected void onResume()
	  {
		  super.onResume();
		  
		  series.setOnClickListener(new OnClickListener() 
		  {
			
			@Override
			public void onClick(View v) 
			{
				Intent pickup=new Intent(Random_Activity.this,PickupNewActivity.class);
				startActivity(pickup);
				
			}
		});
		  
		  
	  }
}
