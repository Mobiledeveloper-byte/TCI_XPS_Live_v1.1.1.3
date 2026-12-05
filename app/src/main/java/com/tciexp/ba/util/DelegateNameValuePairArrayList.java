package com.tciexp.ba.util;


import com.tciexp.ba.model.NameValueModel;
import java.util.ArrayList;

/**
 * Created by IT_NAVDEEP on 12/19/2018.
 */

public interface DelegateNameValuePairArrayList {
//    public void onResult(ArrayList<ArrayList<NameValueModel>> response, Exception error,
//                         String IS_SUCCESS, String ERROR_MSG, String TOAST_ERROR);

    public void onResult(ArrayList<ArrayList<NameValueModel>> response, Exception error,
                         String IS_SUCCESS, String ERROR_MSG, String TOAST_ERROR,
                         String MESSAGE, String HEADING);
}
