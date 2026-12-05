package com.tciexp.ba.user.commons;

import java.util.ArrayList;

import org.ksoap2.SoapEnvelope;
import org.ksoap2.serialization.PropertyInfo;
import org.ksoap2.serialization.SoapObject;
import org.ksoap2.serialization.SoapSerializationEnvelope;
import org.ksoap2.transport.HttpTransportSE;
import org.xmlpull.v1.XmlPullParserException;

import com.tciexp.ba.R;

import android.annotation.SuppressLint;
import android.app.ActionBar;
import android.app.Activity;
import android.app.AlertDialog;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.AsyncTask;
import android.os.Bundle;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.View.OnClickListener;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;

public class TrackConsignment extends Activity implements OnClickListener
{
	String URL = "http://www.tcil.com/WebServices/TCIL_DocTrack/CNS_Tracking.asmx";
	final String NAMESPACE = "http://tempuri.org/";
	final String METHOD = "CNSTrackStatus";
	ArrayAdapter<String> arrayAdapter;
	EditText ed1;
	Button search,cancel;
	String var;
	String nodatafound;
	Context context;
	public String ba_name_dt;
	//String ba_name_r=BA_Login.ba_name;
	public static String value1,value2;
	
	public static String value3;	                  
	public static String value4;
	public static String value5;
	public static String value6;
	public static String value7;
	public static String value8;
	public static String value9;
	public static String value10;
	public static boolean stopApp = false;
	public  static  String track_logo;
	
	
	public   ArrayList<String> simplifiedList= new ArrayList<String>();
	@SuppressLint("NewApi")
	protected void onCreate(Bundle savedInstanceState) 
	{
		super.onCreate(savedInstanceState);
		setContentView(R.layout.track_consignment);
		
		context=this;
		ActionBar actionBar = getActionBar();
	    actionBar.setIcon(R.drawable.tci_express_logo_main);
	    actionBar.show();
	    actionBar.setDisplayShowTitleEnabled(false);
	    getActionBar().setDisplayHomeAsUpEnabled(true);
		actionBar.setBackgroundDrawable(new ColorDrawable(Color.parseColor("#FFFFFF")));
		
		ed1=(EditText)findViewById(R.id.editText1_rahul_ba101);
		search=(Button)findViewById(R.id.cons_101_rahulok);
		cancel=(Button)findViewById(R.id.cons_can_rahul102);
		cancel.setOnClickListener(this);
		 Intent intent = getIntent();
		 ba_name_dt= intent.getExtras().getString("BA_Name_dt");
		
		search.setOnClickListener(new OnClickListener() 
		{
			
			
			@SuppressWarnings("deprecation")
			@Override
			public void onClick(View arg0) 
			{
				// TODO Auto-generated method stub
				var=ed1.getText().toString();
				
				try
				{
					//value2="#";
					if(ed1.getText().toString().length()< 7)
					{
						ed1.setError("Please enter correct Consignment No");
						
					    
					}
					
					else if(isNetworkAvailable(context))
					{
					
				                 AsyncTaskRunner runner = new AsyncTaskRunner(context);
			                     runner.execute();
			                     
					}	
					else
					{
						AlertDialog alertDialog = new AlertDialog.Builder(context).create();
						alertDialog.setTitle("Network !");
						alertDialog.setMessage("Internet Connection Not Availabe !"
								+ "Please Check Internet Connection");
						alertDialog.setButton("OK", new DialogInterface.OnClickListener() 
						{
						   public void onClick(DialogInterface dialog, int which) 
						   {
						      // TODO Add your code for the button here.
						   }
						});
						// Set the Icon for the Dialog
						alertDialog.setIcon(R.drawable.ntw);
						alertDialog.show();
					}
				    	        
				}catch(Exception ex)
				{
					ex.printStackTrace();
					ex.getMessage();
				}
				
			}
			
		});
			
		ed1.setText("");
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
	       TrackConsignment.this.finish();
	        return true;
	    }
	    return super.onOptionsItemSelected(item);
	}
	 public class AsyncTaskRunner extends AsyncTask<String, String, ArrayList<String>>{
			
			
			public Context context;
			public ArrayList<String> values;
			public ProgressDialog dialog;
			public AsyncTaskRunner(Context context)
			{
				this.context = context;
			}
			
			@Override
			protected void onPreExecute() 
			{
				// TODO Auto-generated method stub
				super.onPreExecute();
				//dialog = new ProgressDialog(context);
				dialog = new ProgressDialog(context);
				dialog.setMessage("Request is under process please wait");
				dialog.setCancelable(false);
				dialog.show();
				simplifiedList=new ArrayList<String>();
			}
			 @Override
	 		   protected ArrayList<String> doInBackground(String... params) 
	 		   {
				 Log.d("rahul","in Do in background");
	 		     publishProgress("Track"); // Calls onProgressUpdate()
	 		     
	 		     try {
	 		       // SoapEnvelop.VER11 is SOAP Version 1.1 constant
	 		       SoapSerializationEnvelope envelop = new SoapSerializationEnvelope(SoapEnvelope.VER11);                                              
	 		       SoapObject request = new SoapObject(NAMESPACE, METHOD);
	 		       
	 		       PropertyInfo pi=new PropertyInfo();
	 		   	                pi.setName("DocNo"); 
			   	                pi.setValue(ed1.getText().toString());
			   	                pi.setType(String.class);
			   	                request.addProperty(pi);
	 		   	                envelop.dotNet = true;  
	 		   	        // "107940416"
	 			   		envelop.setOutputSoapObject(request);

	 			   		HttpTransportSE httpTransport = new HttpTransportSE(URL);
	 			   		//ArrayList<String> response=null;
	 			   		try
	 			   		{
	 			   		httpTransport.call(NAMESPACE  + METHOD, envelop);
	 			   		Log.d("webservive called","called");
	 			   		
	 			   		SoapObject result = (SoapObject)envelop.bodyIn;
	 			   		
	 			   		Log.d("result", "result is: "+result.getProperty(0));
	 			   		
	 			   		SoapObject array = (SoapObject)result.getProperty(0);   
	 			   		
	 			   	    
                       track_logo=array.getProperty(0).toString();
                       
	 			       	  value1= array.getProperty(0).toString();
	 			       	  
	 			       	  if(value1.equalsIgnoreCase("anyType{}"))
	 			       	  {
	 			       		value1="Not Available";
			       		  }
		                  nodatafound=value2= array.getProperty(1).toString();
		                  if(value2.equalsIgnoreCase("anyType{}"))
	 			       	  {
	 			       		value2="Not Available";
			       		  }
		                  value3= array.getProperty(2).toString();
		                  if(value3.equalsIgnoreCase("anyType{}"))
	 			       	  {
	 			       		value3="Not Available";
			       		  }
		                  value4= array.getProperty(3).toString();
		                  if(value4.equalsIgnoreCase("anyType{}"))
	 			       	  {
	 			       		value4="Not Available";
			       		  }
			              value5= array.getProperty(4).toString();
			              if(value5.equalsIgnoreCase("anyType{}"))
	 			       	  {
	 			       		value5="Not Available";
			       		  }
			              value6= array.getProperty(5).toString();
			              if(value6.equalsIgnoreCase("anyType{}"))
	 			       	  {
	 			       		value6="Not Available";
			       		  }
		                  value7= array.getProperty(6).toString();
		                  if(value7.equalsIgnoreCase("anyType{}"))
	 			       	  {
	 			       		value7="Not Available";
			       		  }
			              value8= array.getProperty(7).toString();
			              if(value8.equalsIgnoreCase("anyType{}"))
	 			       	  {
	 			       		value8="Not Available";
			       		  }
			              value9= array.getProperty(8).toString();
			              if(value9.equalsIgnoreCase("anyType{}"))
	 			       	  {
	 			       		value9="Not Available";
			       		  }
			              value10=array.getProperty(9).toString();
			              if(value10.equalsIgnoreCase("anyType{}"))
	 			       	  {
			            	  value10="Not Available";
			       		  }
                        
	 			   		
	   			   		}
	 			   		catch (XmlPullParserException e) 
	   			   		{
	   			         e.printStackTrace();
	   			     }
	   		         } catch (Exception e) 
	   		         {
	   				   e.printStackTrace();
	   				   
	   				 }
	   				
				return values;
	   				}
	   		   
	 		  protected void onPostExecute(ArrayList<String> result) 
	 		  {
	 			// TODO Auto-generated method stub
	 			
	 			 super.onPostExecute(result);
	 			if (dialog.isShowing())
	 				dialog.dismiss();
	 			 try
	 			 {
	 				 if(nodatafound.equals("#"))
	 				 {
	 					AlertDialog.Builder builder1 = new AlertDialog.Builder(context);
	 		            builder1.setMessage("Data Not Found !"
	 		            		+"  "+ "Please Enter Valid No.");
	 		            builder1.setCancelable(true);
	 		            builder1.setPositiveButton("OK",
	 		                new DialogInterface.OnClickListener() 
	 		            {
	 		                public void onClick(DialogInterface dialog, int id) 
	 		                {
	 		                    dialog.cancel();
	 		                }
	 		            });
	 		           

	 		            AlertDialog alert11 = builder1.create();
	 		            alert11.show(); 
	 				 }
	 				 else
	 				 {
	 	               Intent i = new Intent(TrackConsignment.this,Consignment_Track_Detail.class);
	 	               i.putExtra("BA_Name_dt", ba_name_dt.toString());
			           Bundle b = new Bundle();
			           //String h="username";
			           b.putString("search", var); // string value
			           //b.putString("UserName", a3);
			           b.putString("TrackLogo", track_logo);
			          // Log.d("Divison code------------------>", track_logo);
			           i.putExtras(b);
	    	           startActivity(i);
	 				  }
	 			 }catch(Exception ex)
	 			 {
	 				 ex.printStackTrace();
	 			 }
	 			
		}
	 		 
	         
	 }
	 
	 public boolean isNetworkAvailable(Context ctx)
	 {
	     ConnectivityManager cm = (ConnectivityManager)ctx.getSystemService(Context.CONNECTIVITY_SERVICE);
	     NetworkInfo netInfo = cm.getActiveNetworkInfo();
	     if (netInfo != null && netInfo.isConnectedOrConnecting()&& cm.getActiveNetworkInfo().isAvailable()&& cm.getActiveNetworkInfo().isConnected()) 
	     {
	         return true;
	     }
	     else
	     {
	         return false;
	     }
	 }
	@Override
	public void onClick(View v) {
		// TODO Auto-generated method stub
		if (v==cancel) {
			finish();
		}
		
	}
}