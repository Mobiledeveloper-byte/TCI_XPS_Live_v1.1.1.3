package com.tciexp.ba.util;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.SharedPreferences.Editor;

public class CRMSharedValues {
	Context context;
	SharedPreferences sPreferences;
	String MyPREFERENCES = "PREFERENCES";

	public CRMSharedValues(Context context) {
		// TODO Auto-generated constructor stub
		this.context = context;
		sPreferences = context.getSharedPreferences(MyPREFERENCES,
				Context.MODE_PRIVATE);
	}

	public void AddSharedValues(String Key, String Value) {
		Editor edit = sPreferences.edit();
		edit.putString(Key, Value);
		edit.commit();
	}

	public String GetSharedValues(String Key) {
		return sPreferences.getString(Key, "");
	}
}
