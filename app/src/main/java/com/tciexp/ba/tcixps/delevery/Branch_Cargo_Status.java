package com.tciexp.ba.tcixps.delevery;

import java.util.ArrayList;

import com.tciexp.ba.R;

import android.annotation.SuppressLint;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;

public class Branch_Cargo_Status extends BaseAdapter
{
	private int[] colors = new int[] { 0x30ffffff, 0x30808080 };
	Context context;
	ArrayList<String> branch;
	private static LayoutInflater inflater = null;
	public Branch_Cargo_Status(Context context,ArrayList<String> string)
	{
		this.context = context;
		this.branch = string;
		inflater = (LayoutInflater) context.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
	}
	
    public Branch_Cargo_Status(ArrayList<String> n) 
	{
		 this.branch = n;
	}


	@Override
	public int getCount() 
	{
		// TODO Auto-generated method stub
		int loopCount = branch.size()/3;
		//Log.d("rAHUL", "TCIL "+loopCount);
		return loopCount;
	}

	@Override
	public Object getItem(int position) 
	{
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public long getItemId(int position) 
	{
		// TODO Auto-generated method stub
		return 0;
	}

	
	@SuppressLint({ "ViewHolder", "InflateParams" })
	@Override
	public View getView(int position, View convertView, ViewGroup parent) 
	{
		// TODO Auto-generated method stub
		View vi = inflater.inflate(R.layout.search_branch_text_view, null);
		TextView textView_one = (TextView) vi.findViewById(R.id.rahul001); 
		TextView textView_two = (TextView) vi.findViewById(R.id.rahul002);
		TextView textView_three = (TextView) vi.findViewById(R.id.rahul003);

		
		
	        
			     //Log.d("rAHUL != 0", "rAHULsINGH "+position*3);
			     
				 textView_one.setText(branch.get(position*3)) ;
				 textView_two.setText(branch.get(position*3+1)) ;
				 textView_three.setText(branch.get(position*3+2)); 
			    
			    
				 int colorPos = position % colors.length;
				 vi.setBackgroundColor(colors[colorPos]);
				 if (position % 1 == 0)
				 {
				   vi.setBackgroundResource(R.drawable.diffrent_color);
				 }
				 if (position % 2 == 0)
				 {
				   vi.setBackgroundResource(R.drawable.diffrent_color2);
				 }
				 if (position % 3 == 0)
				 {
				   vi.setBackgroundResource(R.drawable.diffrent_color3);
				 }
		return vi;
	}

	}
