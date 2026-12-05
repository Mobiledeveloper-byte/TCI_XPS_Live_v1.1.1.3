package com.tciexp.ba.tcixps.delevery;

import com.tciexp.ba.R;

import android.os.Bundle;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.TabHost;
import android.annotation.SuppressLint;
import android.app.ActionBar;
import android.app.TabActivity;
import android.widget.TabHost.OnTabChangeListener;

@SuppressWarnings("deprecation")
public class TabBar extends TabActivity implements OnTabChangeListener{

	/** Called when the activity is first created. */
	  TabHost tabHost;
	  
	  @SuppressLint("NewApi")
	@Override
	  public void onCreate(Bundle savedInstanceState) {
	      super.onCreate(savedInstanceState);
	      setContentView(R.layout.tab_bar);
	      
	       ActionBar actionBar = getActionBar();
			
		    actionBar.setIcon(R.drawable.tci_express_logo_main);
		    
		    actionBar.show();
		    
		    actionBar.setDisplayShowTitleEnabled(false);
			
			actionBar.setBackgroundDrawable(new ColorDrawable(Color.parseColor("#FFFFFF")));
			
			getActionBar().setDisplayHomeAsUpEnabled(true);
			
			
	      tabHost = getTabHost();
	      
	      // Set TabChangeListener called when tab changed
	      tabHost.setOnTabChangedListener(this);
	  
	      TabHost.TabSpec spec;
	      Intent intent;
	
	       /************* TAB1 ************/
	      // Create  Intents to launch an Activity for the tab (to be reused)
	      intent = new Intent().setClass(this, Tab1.class);
	      spec = tabHost.newTabSpec("First").setIndicator("SERIES")
	                    .setContent(intent);
	      
	      //Add intent to tab
	      tabHost.addTab(spec);
	
	      /************* TAB2 ************/
	      intent = new Intent().setClass(this, Tab2.class);
	      spec = tabHost.newTabSpec("Second").setIndicator("RANDOM").setContent(intent);  
	      tabHost.addTab(spec);

		  tabHost.getTabWidget().getChildAt(1).setBackgroundResource(R.drawable.rahul102);
		 	
	      tabHost.getTabWidget().setCurrentTab(0);
	      tabHost.getTabWidget().getChildAt(0).setBackgroundResource(R.drawable.rahul101);
	      
	
	   }
	  public boolean onCreateOptionsMenu(Menu menu) 
		{
			
			menu.add("BARCODE").setShowAsAction(1);
			// Log.d("Err", tableRow.getProperty(0).toString());
			
		    return true;
		}
		@Override
		public boolean onOptionsItemSelected(MenuItem item) 
		{
		    switch (item.getItemId()) 
		    {
		   
		    case android.R.id.home:
		       TabBar.this.finish();
		        return true;
		    }
		    return super.onOptionsItemSelected(item);
		}

    @Override
	public void onTabChanged(String tabId) {
    	
    	
	    for(int i=0;i<tabHost.getTabWidget().getChildCount();i++)
		{
	    	if(i==0)
	    	    tabHost.getTabWidget().getChildAt(i).setBackgroundResource(R.drawable.rahul102);
	    	else if(i==1)
	    		tabHost.getTabWidget().getChildAt(i).setBackgroundResource(R.drawable.rahul102);

	    }
	    
	    
	    Log.i("tabs", "CurrentTab: "+tabHost.getCurrentTab());
	    
	    if(tabHost.getCurrentTab()==0)
	    	tabHost.getTabWidget().getChildAt(tabHost.getCurrentTab()).setBackgroundResource(R.drawable.rahul101);
	    else if(tabHost.getCurrentTab()==1)
	    	tabHost.getTabWidget().getChildAt(tabHost.getCurrentTab()).setBackgroundResource(R.drawable.rahul101);
//	    else if(tabHost.getCurrentTab()==2)
//	    	tabHost.getTabWidget().getChildAt(tabHost.getCurrentTab()).setBackgroundResource(R.drawable.tab3_over);
	    
	}

}
