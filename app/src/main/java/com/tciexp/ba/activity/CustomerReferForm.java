package com.tciexp.ba.activity;

import static android.text.TextUtils.isEmpty;

import static com.tciexp.ba.tcixps.delevery.MainMenu_VBA.checkDepositFlag;

import androidx.appcompat.app.AppCompatActivity;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import com.tciexp.ba.R;
import com.tciexp.ba.soap_sync_data.SubmitCustomerReference;
import com.tciexp.ba.util.StringResponseAsync;
import com.tciexp.ba.util.Util;

import org.json.JSONObject;

public class CustomerReferForm extends AppCompatActivity {

    private EditText name,email,monthly_bus, contact_per,contact_no,OtherRows;
    private Button submit_cust_ref;
    Spinner provider;
    String[] ServiceProvider = { "Select provider","Gati Ltd", "SafeExpress Ltd",
            "Spoton", "Bluedart",
            "Fedex", "Delhivery","VRL Logistics","Other" };
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setTheme(R.style.IncompatibleTheme);
        setContentView(R.layout.activity_customer_refer_form);
        name = findViewById(R.id.et_name);
        contact_per =findViewById(R.id.contact_person);
        contact_no = findViewById(R.id.et_contact_no);
        email = findViewById(R.id.et_email);
        monthly_bus = findViewById(R.id.expected_buss);
        provider = findViewById(R.id.spin_time);
        submit_cust_ref = findViewById(R.id.btn_submit_grievance);
        OtherRows = findViewById(R.id.OtherRow);

        ArrayAdapter<String> ad = new ArrayAdapter<>(this,R.layout.custom_spinner_item,ServiceProvider);

        ad.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        provider.setAdapter(ad);

        provider.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                String selectedItem = parent.getItemAtPosition(position).toString();
                if (selectedItem.equals("Other")) {
                    OtherRows.setVisibility(View.VISIBLE);
                }
                else {
                    OtherRows.setVisibility(View.GONE);
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });

        submit_cust_ref.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if(isEmpty(name.getText().toString().trim())){
                    Util.customToastView(CustomerReferForm.this,"Please enter Customer name!");
                }
                else if (isEmpty(contact_per.getText().toString().trim())){
                    Util.customToastView(CustomerReferForm.this,"Please enter Contact person name!");
                }
                else if (contact_no.getText().toString().trim().length() != 10){
                    Util.customToastView(CustomerReferForm.this,"Please enter Correct Contact Number!");
                }
                else if (isEmpty(email.getText().toString().trim())){
                    Util.customToastView(CustomerReferForm.this,"Please enter Email id!");
                }
                else if(!isValidemail(email.getText().toString().trim())){
                    Util.customToastView(CustomerReferForm.this,"Please enter Correct Email id!");
                }
                else if (isEmpty(monthly_bus.getText().toString().trim())){
                    Util.customToastView(CustomerReferForm.this,"Please enter Monthly Business!");
                }
                else if (isEmpty(provider.getSelectedItem().toString().trim())){
                    Util.customToastView(CustomerReferForm.this,"Please enter Service Provider name!");
                }
                else if(provider.getSelectedItem().toString().equals("Select provider")){
                    Util.customToastView(CustomerReferForm.this,"Please Select service provider!!");
                }
                else if(provider.getSelectedItem().toString().equals(("Other")) && isEmpty(OtherRows.getText().toString().trim())){
                    Util.customToastView(CustomerReferForm.this,"Please enter service provider name!!");
                }
                else{
                    Submit_customer();
                    Toast.makeText(CustomerReferForm.this, "Success", Toast.LENGTH_SHORT).show();
                }
            }
        });

    }

    private boolean isValidemail(String email){
        String regex = "^[A-Za-z0-9+_.-]+@(.+)$";
        return email.matches(regex);
    }

    private String SrvProvider(){
            if(provider.getSelectedItem().toString().equals("Other")){
                return OtherRows.getText().toString();
            }
            else{
                return provider.getSelectedItem().toString();
            }
    }


    private void Submit_customer(){
        String custName = name.getText().toString();
        String ContactPers = contact_per.getText().toString();
        String ContactNum = contact_no.getText().toString();
        String emailID = email.getText().toString();
        String MonthExpBuss = monthly_bus.getText().toString();
        String SrvProvider = SrvProvider();
//        Log.d("CRETED DEV PARA",SrvProvider);
        new SubmitCustomerReference(CustomerReferForm.this,custName,ContactPers,ContactNum,emailID,MonthExpBuss,SrvProvider).execute();
    }

}