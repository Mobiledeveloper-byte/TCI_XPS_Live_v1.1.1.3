package com.tciexp.ba.user.ba.sticker_scanning.async;

import java.io.Serializable;
import java.util.ArrayList;

public interface DelegateArrayListResponse {

    void onApiResult(ArrayList<? extends Serializable> response);
}
