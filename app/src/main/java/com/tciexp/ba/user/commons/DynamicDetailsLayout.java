package com.tciexp.ba.user.commons;

import android.content.Context;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.tciexp.ba.R;

/**
 * Created by IT_NAVDEEP on 8/22/2017.
 */

public class DynamicDetailsLayout {

    public void setDamrageDetailsLayout(Context context, int detailsItemsCount) {
        for (int i = 0; i < detailsItemsCount; i++) {
            // ROOT VIEW
            LinearLayout itemDetail = new LinearLayout(context);
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            params.setMargins(5, 5, 5, 0);
            itemDetail.setLayoutParams(params);
            itemDetail.setPadding(0, 10, 0, 10);
            itemDetail.setOrientation(LinearLayout.HORIZONTAL);
            itemDetail.setBackground(context.getResources().getDrawable(R.drawable.card_layout_drawable));
            // TITTLE TEXT
            TextView title = new TextView(context);
            LinearLayout.LayoutParams titleParams = new LinearLayout.LayoutParams(0,
                    ViewGroup.LayoutParams.WRAP_CONTENT, 3);
            titleParams.gravity = Gravity.CENTER;
            title.setLayoutParams(titleParams);
            title.setTextColor(context.getResources().getColor(R.color.theme_color));
            // VALUE OF TITLE
            TextView value = new TextView(context);
            LinearLayout.LayoutParams valueParams = new LinearLayout.LayoutParams(0,
                    ViewGroup.LayoutParams.WRAP_CONTENT, 7);
            valueParams.gravity = Gravity.CENTER;
            valueParams.setMargins(5, 0, 0, 0);
            value.setLayoutParams(valueParams);
            value.setTextColor(context.getResources().getColor(R.color.theme_color));
        }
    }
}
