package com.tciexp.ba.activity

import android.app.ProgressDialog
import android.content.Context
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.AsyncTask
import android.os.Bundle
import android.util.Log
import android.view.Menu
import android.view.MenuItem
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.Spinner
import androidx.appcompat.app.AppCompatActivity
import androidx.databinding.DataBindingUtil
import com.tciexp.ba.R
import com.tciexp.ba.commons.MethodsConstants
import com.tciexp.ba.databinding.ActivityFreightCalculatorBinding
import com.tciexp.ba.model.PickupDivisionCodesModel
import com.tciexp.ba.util.CRMSoapCall
import com.tciexp.ba.util.Util
import org.json.JSONArray
import org.json.JSONException
import java.util.*

class FreightCalculatorActivity : AppCompatActivity() {

    private val mBkgBrn: EditText? = null
    private  var mDlyBrn:EditText? = null
    private  var mPincode:EditText? = null
    private  var mCgdWeight:EditText? = null
    private val mBasis: Spinner? = null
    private var mBaName: String? = null
    private val spinner_division: Spinner? = null

    var divCodeName = ArrayList<String>()
    var divCodeValue = ArrayList<String>()
    lateinit var binding: ActivityFreightCalculatorBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        //setContentView(R.layout.activity_freight_calculator)
        binding = DataBindingUtil.setContentView(this, R.layout.activity_freight_calculator)

        setCustomActionBar()

        // Set Extras
        val extras = intent
        extras.getStringExtra("branch")
        extras.getStringExtra("baCode")
        mBaName = extras.getStringExtra("baName")
        binding.etxtMsrBkgBrn!!.setText(Util.getStringPreferences(this, Util.PREFS_SESSION_BRANCH_CODE_PICKUP, ""))

        GetEnquiryDivisions(this, binding.spinnerDivision).execute()

    }


    fun setCustomActionBar(){
        val actionBar = supportActionBar
        actionBar!!.setIcon(R.drawable.tci_express_logo_main_resize)
        actionBar!!.setDisplayShowHomeEnabled(true)
        actionBar.setBackgroundDrawable(ColorDrawable(Color.parseColor("#FFFFFF")))
        actionBar.show()
    }


    class GetEnquiryDivisions(val context: Context, spinnerDivision :Spinner) : AsyncTask<Void?, Void?, String?>() {
        private var pDialog: ProgressDialog? = null
        public var spinnerDivision =spinnerDivision
        override fun onPreExecute() {
            pDialog = ProgressDialog(context)
            pDialog!!.setMessage("Loading..Please wait!")
            pDialog!!.setCancelable(false)
            pDialog!!.show()
        }
        override fun doInBackground(vararg p0: Void?): String? {
            var response: String? = null
            try {
                val METHOD = MethodsConstants.METHOD_GET_ENQUIRY_DIVISION
                val soapCall = CRMSoapCall()
                response = soapCall.SoapCallingSTR(Util.TestURL(context), METHOD, Util.NameSpace(), null)
            } catch (e: Exception) {
                e.printStackTrace()
            }
            return response
        }

        override fun onPostExecute(response: String?) {
            pDialog!!.dismiss()
            val divCodeList = ArrayList<PickupDivisionCodesModel>()
            if (response != null) {
                FreightCalculatorActivity().parseJsonResponse(response,context ,spinnerDivision)
            } else {
                //UtilImage.showAlertMessage(DataSync.this, "Div code not found", "Division code not found..Retry", 0);
            }
        }

    }

    fun parseJsonResponse(response: String?,context: Context, spinnerDivision : Spinner) {
        try {
            val jArr = JSONArray(response)
            divCodeName.clear()
            divCodeValue.clear()
            divCodeName.add("Select Division")
            divCodeValue.add("0")
            for (i in 0 until jArr.length()) {
                val jObj = jArr.getJSONObject(i)
                divCodeName.add(jObj.getString("NAME"))
                divCodeValue.add(jObj.getString("CODE"))
            }
            Log.d("divCodeName=>",divCodeName.toString())
            val division_adapter = ArrayAdapter(context, android.R.layout.simple_spinner_item, divCodeName)
            division_adapter.setDropDownViewResource(R.layout.spinner_item)
            spinnerDivision!!.adapter = division_adapter
        } catch (e: JSONException) {
            Log.d("DATA", "parseJsonResponse: =========> " + e.message)
        }
    }



    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menu!!.add("" + mBaName).setShowAsAction(1)
        return super.onCreateOptionsMenu(menu)
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        when (item!!.itemId) {
            android.R.id.home -> finish()
        }
        return super.onOptionsItemSelected(item)
    }
}