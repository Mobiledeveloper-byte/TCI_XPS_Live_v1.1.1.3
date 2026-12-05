package com.tciexp.ba.user.commons;


import com.tciexp.ba.R;

import android.annotation.SuppressLint;
import android.app.ActionBar;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.View.OnClickListener;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

public class Consignment_Track_Detail extends Activity
{
	//String ba_name_r=BA_Login.ba_name;
	ImageView imglogo;
	Context context;
	String get,track_logo_d;
	LinearLayout ll;
    TextView tv_c0,tv_c1,tv_c2,tv_c3,tv_c4,tv_c5,tv_c6,tv_c7,tv_c8,tv_c9;
	String h1="frieght";
   	String h2="scm";
   	String h3="xps";
   	String h4="all";
   	String s1="Status :";
    String s2="Date :";
    String s3="Number :";
    String s4="Origin :";
    String s5="Destination :";
    String s6="Origin Email :";
    String s7="Destination Email :";
    String s8="Toll Free Number :";
   	String logo_track= TrackConsignment.value1;
    String Status= TrackConsignment.value6;
    String Date= TrackConsignment.value3;
    String Number= TrackConsignment.value2;
    String Origin= TrackConsignment.value4;
    String Destination= TrackConsignment.value5;
    String OriginEmail= TrackConsignment.value7;
    String DestinationEmail= TrackConsignment.value8;
    String TollFree_Number= TrackConsignment.value9;
    String Track_URL= TrackConsignment.value10;
    String ba_name_dt;
	@SuppressLint("NewApi")
	protected void onCreate(Bundle savedInstanceState) 
	{
		super.onCreate(savedInstanceState);
		setContentView(R.layout.consignment_track_rahul);
		
		context=this;
		ActionBar actionBar = getActionBar();
	    actionBar.setIcon(R.drawable.tci_express_logo_main);
	    actionBar.show();
	    actionBar.setDisplayShowTitleEnabled(false);
	    getActionBar().setDisplayHomeAsUpEnabled(true);
		actionBar.setBackgroundDrawable(new ColorDrawable(Color.parseColor("#FFFFFF")));
		
		Intent intent = getIntent();
		 ba_name_dt= intent.getExtras().getString("BA_Name_dt");
		
       Bundle b = getIntent().getExtras();
		
         if( b != null )
		 {
		      get = b.getString("search");
		     
		      track_logo_d=b.getString("TrackLogo");
		      Log.d("Track", track_logo_d);
		  }

 		imglogo=(ImageView)findViewById(R.id.imageconsign_rahul101);
         
         tv_c0=(TextView)findViewById(R.id.consign_name_R_001);
		 tv_c1=(TextView)findViewById(R.id.consign_name_R_002);
		 tv_c2=(TextView)findViewById(R.id.consign_name_R_003);
		 tv_c3=(TextView)findViewById(R.id.consign_name_R_004);
		 tv_c4=(TextView)findViewById(R.id.consign_name_R_005);
		 tv_c5=(TextView)findViewById(R.id.consign_name_R_006);
		 tv_c6=(TextView)findViewById(R.id.consign_name_R_007);
		 tv_c7=(TextView)findViewById(R.id.consign_name_R_008);
		 tv_c8=(TextView)findViewById(R.id.consign_name_R_009);
		 
		 ll=(LinearLayout)findViewById(R.id.track_id01);
		 tv_c0.setText(Status.toString()); 
		 tv_c1.setText(Date.toString()); 
		 tv_c2.setText(Number.toString()); 
		 tv_c3.setText(Origin.toString()); 
		 tv_c4.setText(Destination.toString()); 
		 tv_c5.setText(OriginEmail.toString()); 
		 tv_c6.setText(DestinationEmail.toString()); 
		 tv_c7.setText(TollFree_Number.toString());
		    
		 
		 if(logo_track.equalsIgnoreCase("TCI-FREIGHT"))
		    {
				imglogo.setBackgroundResource(R.drawable.tci_freight_track);	        
		    }
			else if(logo_track.equalsIgnoreCase("TCI-SUPPLY CHAIN SOLUTIONS"))
		    {			
				imglogo.setBackgroundResource(R.drawable.tci_scs_i_track);
		    }
			else if(logo_track.equalsIgnoreCase("TCI-XPS"))
		    {			
				imglogo.setBackgroundResource(R.drawable.tci_express_logo_home);
		    }
			else
			{     
			   //imglogo.setBackgroundResource(R.drawable.tci_splash_screen);
				
			}
		 
		if(Track_URL.equalsIgnoreCase("Not Available"))
		{
			ll.setVisibility(View.GONE);
		    tv_c8.setVisibility(View.GONE);
		}
		else
		 {
			 tv_c8.setText("Get Full Tracking Detail"); 
		 }
		 
		 
		 tv_c5.setOnClickListener(new OnClickListener() 
		 {
			@Override
			public void onClick(View v) 
			{
				// TODO Auto-generated method stub
				sendEmail();
			}
		});
		 tv_c6.setOnClickListener(new OnClickListener() 
		 {
				
				@Override
				public void onClick(View v) 
				{
					// TODO Auto-generated method stub
					sendEmail();
				}
			});
		 tv_c7.setOnClickListener(new OnClickListener() 
		 {
				
				@Override
				public void onClick(View v) 
				{
					// TODO Auto-generated method stub
					AlertDialog.Builder builder = new AlertDialog.Builder(context);
			        builder.setIcon(R.drawable.call);
				    builder.setTitle(TollFree_Number);
				    builder.setMessage("");
				    builder.setNegativeButton("Cancel",
				    new DialogInterface.OnClickListener() 
				    {
				     public void onClick(DialogInterface dialog,int which) 
				     {
				      Log.e("info", "NO");
				     }
				    });
				    builder.setPositiveButton("Call",
				    new DialogInterface.OnClickListener() 
				    {
				     public void onClick(DialogInterface dialog,int which) 
				     {
				       Log.e("info", "YES");
				       
				       if(TollFree_Number.equalsIgnoreCase("Not Available"))
				       {
				    	   AlertDialog.Builder builder1 = new AlertDialog.Builder(context);
					    	 
				            builder1.setMessage("Number Not Available!"
				            		+"  "+ " ");
				            builder1.setCancelable(true);
				           
				            builder1.setPositiveButton("OK",new DialogInterface.OnClickListener() 
				            {
				                public void onClick(DialogInterface dialog, int id) 
				                {
				                	 dialog.cancel();
				                	 //Consignment_Track.this.finish();  
				                   
				                }
				            });
				           
                            AlertDialog alert11 = builder1.create();
				            alert11.show(); 
				       }
				       else
				       {
				        callPhone();
				       }
				       
				     }
				    });
				    
				    builder.show();
				   }
				
			});
		tv_c8.setOnClickListener(new OnClickListener() 
		{
			
			@Override
			public void onClick(View v) 
			{
				// TODO Auto-generated method stub
				Uri uri = Uri.parse(Track_URL);
				Intent intent = new Intent(Intent.ACTION_VIEW, uri);
				intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
				startActivity(intent);
				
				
//				Intent i=new Intent(Consignment_Track.this,MapClassTCI.class);
//				startActivity(i);
			}
		});



		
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
	       Consignment_Track_Detail.this.finish();
	        return true;
	    }
	    return super.onOptionsItemSelected(item);
	}   
         private void sendEmail()
         {
                String subject="Subject:";
                String order="Order Enquiry";
        	    Intent emailIntent = new Intent(Intent.ACTION_SENDTO);
        	    emailIntent.setData(Uri.parse("mailto:" + "")); 
        	    emailIntent.putExtra(Intent.EXTRA_SUBJECT, subject+order+" "+"|"+" "+Number);
        	    emailIntent.putExtra(Intent.EXTRA_TEXT,"");

        	    try 
        	    {
        	        startActivity(Intent.createChooser(emailIntent, "Send email using..."));
        	    } catch (android.content.ActivityNotFoundException ex) 
        	    {
        	        Toast.makeText(context, "No email clients installed.", Toast.LENGTH_SHORT).show();
        	    }

        	}
         
       public int callPhone()
       {
	    try 
	     {
		 
		 
	      String uri = "tel:"+TollFree_Number.toString();
          Intent callIntent = new Intent(Intent.ACTION_CALL, Uri.parse(uri));
          startActivity(callIntent);
		  return 0;
	 
	     }
	   catch(Exception e) 
	   {
		 Toast.makeText(getApplicationContext(),"Your call has failed...",Toast.LENGTH_LONG).show();
		 e.printStackTrace();
		
       }
	     return 0;
     		
         }
}