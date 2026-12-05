package com.tciexp.ba.tcixps.delevery;


import java.util.List;

import com.tciexp.ba.R;

import android.annotation.SuppressLint;
import android.app.ActionBar;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.drawable.ColorDrawable;
import android.location.Geocoder;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.View.OnClickListener;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

public class TCI_Branch_Detail extends Activity
{
	//String ba_name_r=BA_Login.ba_name;
	String divsn,city,activity,address,pincode,brnchact;
	TextView txt;
	ListView br_detail;
	String Divison_Name;
	String City_Detail;
	String Activity_Br;
	String Addrerss_Detail;
	String PinCode_detail;
	String Division_Name;
    String Branch_Name;
    String Address;
    String City_Name;
    String State_Code;
    String Pin_Code;
    String Telephone_No;
    String Mobile_No;
    String Email_Id;
    String TollFree_No;
    String STD_Code;
    String Lattitue;
    String Longitude;
    String Activity_Desc;
    String result_data;
    ImageView imglogo;
    String Lat,Long;
    Double doubleVal;
    Double doubleVa2;
    TextView tv0,tv2,tv3,tv4,tv5,tv6,tv7,tv9,tv10;
    EditText tv1,tv8;
    
    double L = 0;
    double La=0;
    double lat=0;
    double lng=0;
    Geocoder geoCoder;
    String HOLD_DIV_DATA;
	String s1,s2,s3,s4,s5,s6,s7,s8,s9,s10,s11,s12,s13;
	String s0_DivisonName_TCI,
	       s1_BranchName_TCI,
	       s6_TelephoneNo_TCI,
	       s7_MobileNo_TCI,
	       s8_EmailId_TCI,
	       s9_ActivityDesk_TCI,
	       s10_TollfreeNo_TCI,
	       s11_STDCode_TCI,
	       s12_Lattitue_TCI,
	       s13_Longitude_TCI;
	
	 String s2_AddressName_TCI,
	        s5_PinCodeName_TCI,
	        s3_CityName_TCI,
	        s4_StateCode_TCI;
	 String streetAddress;
	 
	 String branch_name_d;
	 ArrayAdapter<String> arrayAdapter;
	
	
	Context context;
	@SuppressLint("NewApi")
	protected void onCreate(Bundle savedInstanceState) 
	{
		super.onCreate(savedInstanceState);
		setContentView(R.layout.branch_det_view);
		
		context=this;
		
		ActionBar actionBar = getActionBar();
	    actionBar.setIcon(R.drawable.tci_express_logo_main);
	    actionBar.show();
	    actionBar.setDisplayShowTitleEnabled(false);
	    getActionBar().setDisplayHomeAsUpEnabled(true);
		actionBar.setBackgroundDrawable(new ColorDrawable(Color.parseColor("#FFFFFF")));
		
        Intent intent = getIntent();
	    
	    branch_name_d = intent.getExtras().getString("BA_Name_dt");
		
		imglogo=(ImageView)findViewById(R.id.imagebranch_logo_detail101);
		 
		
		 
	     tv0=(TextView)findViewById(R.id.rs001);
		 tv1=(EditText)findViewById(R.id.rs002);
		 tv2=(TextView)findViewById(R.id.rs003);
		 tv3=(TextView)findViewById(R.id.rs004);
		 tv4=(TextView)findViewById(R.id.rs005);
		 tv5=(TextView)findViewById(R.id.rs006);
		 tv6=(TextView)findViewById(R.id.rs007);
		 tv7=(TextView)findViewById(R.id.rs008);
		 tv8=(EditText)findViewById(R.id.rs009);
		 tv9=(TextView)findViewById(R.id.rs0010);
		 
		 Log.d("Jai", "Tere Aisi k Taisi");

		    Bundle b = getIntent().getExtras();
			if (b != null) {
				s0_DivisonName_TCI = b.getString("DivisonName_TCI");
				s1_BranchName_TCI = b.getString("BranchName_TCI");
				s2_AddressName_TCI = b.getString("AddressName_TCI");
				s3_CityName_TCI = b.getString("CityName_TCI");
				s4_StateCode_TCI = b.getString("StateCode_TCI");
				s5_PinCodeName_TCI = b.getString("PinCodeName_TCI");
				s6_TelephoneNo_TCI = b.getString("TelephoneNo_TCI");
				s7_MobileNo_TCI = b.getString("MobileNo_TCI");
				s8_EmailId_TCI = b.getString("EmailId_TCI");
				s9_ActivityDesk_TCI = b.getString("ActivityDesk_TCI");
				s10_TollfreeNo_TCI = b.getString("TollfreeNo_TCI");
				s11_STDCode_TCI = b.getString("STDCode_TCI");
				s12_Lattitue_TCI = b.getString("Lattitue_TCI");
				s13_Longitude_TCI = b.getString("Longitude_TCI");
//				s12_Lattitue_TCI="28.643068000000000000";
//				s13_Longitude_TCI="77.222283000000060000";
				 Log.e("Branch Detail--","Rahul");

			
			}
			

			tv1.setEnabled(false);
			tv8.setEnabled(false);
			tv0.setText(s1_BranchName_TCI.toString()); 
			tv1.setText(s2_AddressName_TCI.toString()); 
			tv2.setText(s3_CityName_TCI.toString()); 
			tv3.setText(s4_StateCode_TCI.toString()); 
			tv4.setText(s5_PinCodeName_TCI.toString()); 
			tv5.setText(s11_STDCode_TCI+"-"+s6_TelephoneNo_TCI.toString()); 
			tv7.setText(s8_EmailId_TCI.toString()); 
			tv8.setText(s9_ActivityDesk_TCI.toString()); 
			tv9.setText(s10_TollfreeNo_TCI.toString()); 
		
			if(s6_TelephoneNo_TCI.equalsIgnoreCase("Not Available")||(s11_STDCode_TCI.equalsIgnoreCase("Not Available")))
			{
				tv5.setText(s6_TelephoneNo_TCI.toString());
			}
			else
			{
				tv5.setText(s11_STDCode_TCI+"-"+s6_TelephoneNo_TCI.toString());
			}
			
			if(s7_MobileNo_TCI.equalsIgnoreCase("Not Available"))
			{
				tv6.setText(s7_MobileNo_TCI.toString());
				//tv6.setBackgroundColor(Color.GRAY);
				tv6.setTextColor(Color.DKGRAY);
			}
			else
			{
				tv6.setText(s7_MobileNo_TCI.toString());
				tv6.setPaintFlags(tv6.getPaintFlags()|Paint.UNDERLINE_TEXT_FLAG);
			}
			
			
			 if(s10_TollfreeNo_TCI.toString().equalsIgnoreCase("Not Available"))
	           {
				 tv9.setEnabled(false);
	           }
	           else
	           {
               tv9.setOnClickListener(new OnClickListener() 
             {
			
			    @Override
			     public void onClick(View v) 
			     {
				
				   AlertDialog.Builder builder = new AlertDialog.Builder(context);
		           builder.setIcon(R.drawable.call);
			       builder.setTitle(s10_TollfreeNo_TCI);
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

			    	 callPhone();
			        }
			    });
			         builder.show();
			   }
		   });
	   }    
         if(s7_MobileNo_TCI.equalsIgnoreCase("Not Available"))
         {
      	   tv6.setEnabled(false);
         }
         else
         {
          tv6.setOnClickListener(new OnClickListener() 
          {
			
			@Override
			public void onClick(View v) 
			{
				
				
				AlertDialog.Builder builder = new AlertDialog.Builder(context);
		        builder.setIcon(R.drawable.call);
			    builder.setTitle(s7_MobileNo_TCI);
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
			       callMobile();
			     }
			    });			    
			    builder.show();
			
			}
				
			
		});
     }
         
         if(s8_EmailId_TCI.equalsIgnoreCase("Not Available"))
        {
      	   tv7.setEnabled(false);
        }
        else
        {
         tv7.setOnClickListener(new OnClickListener() 
         {
			
			@Override
			public void onClick(View v) 
			{

				 sendEmail();

			}
		});
        }
         
         
         try
         {
         if(s0_DivisonName_TCI.toString().equalsIgnoreCase("TCI-FREIGHT"))
		    {
				imglogo.setBackgroundResource(R.drawable.tci_freight_track);	        
		    }
			else if(s0_DivisonName_TCI.toString().equalsIgnoreCase("TCI-SUPPLY CHAIN SOLUTIONS"))
		    {			
				imglogo.setBackgroundResource(R.drawable.tci_scs_i_track);
		    }
			else if(s0_DivisonName_TCI.toString().equalsIgnoreCase("TCI-XPS"))
		    {			
				imglogo.setBackgroundResource(R.drawable.tci_express_logo_home);
		    }
         }catch(Exception e)
         {
      	  e.getMessage();
      	  Log.d("LogError", e.getMessage());
         }
         
}
//	public boolean onCreateOptionsMenu(Menu menu) 
//	{
//		
//		menu.add(branch_name_d.toString()).setShowAsAction(1);
//		// Log.d("Err", tableRow.getProperty(0).toString());
//		
//	    return true;
//	}
//	  @Override
//	    public boolean onCreateOptionsMenu(Menu menu) 
//	    {
//	        try
//	        {
//	           menu.add(branch_name_d.toString()).setShowAsAction(1);
////	           MenuInflater inflater = getMenuInflater();
////	           inflater.inflate(R.menu.item, menu);
//	           return super.onCreateOptionsMenu(menu);
//	        }
//	         catch(Throwable i)
//	        {
//	        	i.getMessage();
//	        }
//			return true;
//
//	    }
//	public boolean onCreateOptionsMenu(Menu menu) 
//	{
//		
//		menu.add(branch_name_d.toString()).setShowAsAction(1);
//		// Log.d("Err", tableRow.getProperty(0).toString());
//		
//	    return true;
//	}
	
	@Override
    public boolean onCreateOptionsMenu(Menu menu) 
    {
        
           menu.add(branch_name_d.toString()).setShowAsAction(1);
           return true;
     }
//	@Override
//	public boolean onOptionsItemSelected(MenuItem item) 
//	{
//	    switch (item.getItemId()) 
//	    {
//	   
//	    case android.R.id.home:
//	       Branch_Hold_Class.this.finish();
//	        return true;
//	    }
//	    return super.onOptionsItemSelected(item);
//	}
	  public boolean onOptionsItemSelected(MenuItem item) 
	  {
		 try
		 {
			 
			 int id = item.getItemId();
			 {
		       if(id==R.id.map)
		       {
		    	      MapClassView();
		        	// TCI_Branch_Detail.this.finish();
		        	
		       }
		      
		       else {

		    	      TCI_Branch_Detail.this.finish();
		            }

			   
			 }
		 }catch(Exception ex)
		 {
			 ex.getMessage();
			 ex.printStackTrace();
			 //Log.d("Error", ex.toString());
			 System.out.println(ex.toString());
			 System.out.println("HEllo");
		 }
		return true;
	  }
	 
	  
	private void MapClassView() 
	 {
		 try
    	{
    	Uri location = Uri.parse("http://maps.google.co.in/maps?q="+s2_AddressName_TCI.toString()+","+s3_CityName_TCI.toString()+","+s5_PinCodeName_TCI);
    	
		    Intent mapview=new Intent(Intent.ACTION_VIEW,location);
    	
    	PackageManager packageManager = getPackageManager();
    	List<ResolveInfo> activities = packageManager.queryIntentActivities(mapview, 0);
    	boolean isIntentSafe = activities.size() > 0;
    	 
    	
    	if (isIntentSafe) 
    	{
    	   startActivity(mapview);
    	}
    	}catch (Exception e) 
    	{
			e.getMessage();
		}
	}

    public int callPhone()
    {
	    try 
	     {
		 
		 String uri = "tel:"+s10_TollfreeNo_TCI.toString();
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

	 public int callMobile()
    {
	    try 
	     {
		 String uri = "tel:"+s7_MobileNo_TCI.toString();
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
	 private void sendEmail()
    {
           String subject="Subject:";
           String order="Branch Enquiry";
   	    Intent emailIntent = new Intent(Intent.ACTION_SENDTO);
   	    emailIntent.setData(Uri.parse("mailto:" + s8_EmailId_TCI));
   	    
   	    emailIntent.putExtra(Intent.EXTRA_SUBJECT, subject+order);
   	    emailIntent.putExtra(Intent.EXTRA_TEXT,"");
   	    emailIntent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);

   	    try 
   	    {
   	        startActivity(Intent.createChooser(emailIntent, "Send email using..."));
   	        //finish();
   	    } catch (android.content.ActivityNotFoundException ex) 
   	    {
   	        Toast.makeText(context, "No email clients installed.", Toast.LENGTH_SHORT).show();
   	    }

   	}
	 
}