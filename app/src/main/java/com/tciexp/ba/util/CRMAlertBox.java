package com.tciexp.ba.util;

import android.app.AlertDialog;
import android.content.Context;
import android.graphics.drawable.Drawable;
import android.os.Message;

/**
 * Created by tci1 on 3/31/2015.
 */
public class CRMAlertBox extends AlertDialog {
	public CRMAlertBox(Context context) {
		super(context);
	}

	@Override
	public void setTitle(CharSequence title) {

		super.setTitle(title);
	}

	@Override
	public void setMessage(CharSequence message) {
		super.setMessage(message);
	}

	@Override
	public void setIcon(Drawable icon) {
		// TODO Auto-generated method stub
		super.setIcon(icon);
	}

	@Override
	public void setButton(int whichButton, CharSequence text, Message msg) {
		super.setButton(whichButton, text, msg);
	}
}
