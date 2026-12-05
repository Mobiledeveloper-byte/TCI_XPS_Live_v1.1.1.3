package com.tciexp.ba.activity

import android.app.Activity
import android.app.ProgressDialog
import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.AsyncTask
import android.os.Bundle
import android.text.TextUtils
import android.util.Log
import android.view.MenuItem
import android.webkit.WebView
import android.widget.Toast
import androidx.databinding.DataBindingUtil
import com.tciexp.ba.R
import com.tciexp.ba.barcode.tci.xps_main_barcode.CaptureActivity
import com.tciexp.ba.commons.MethodsConstants
import com.tciexp.ba.databinding.ActivityStickerEnquiryBinding
import com.tciexp.ba.util.CRMSoapCall
import com.tciexp.ba.util.Util
import org.json.JSONObject
import java.lang.ref.WeakReference
import java.util.*

class StickerEnquiryActivity : Activity() {

    private lateinit var binding: ActivityStickerEnquiryBinding
    var branch : String = ""
    var baCode : String = ""


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        //setContentView(R.layout.activity_sticker_enquiry)
        binding = DataBindingUtil.setContentView(this, R.layout.activity_sticker_enquiry)

        val actionBar = actionBar
        actionBar?.setIcon(R.drawable.tci_express_logo_main)
        actionBar?.show()
        actionBar?.setDisplayShowTitleEnabled(false)
        actionBar?.setBackgroundDrawable(ColorDrawable(Color
                .parseColor("#FFFFFF")))
        getActionBar()?.setDisplayHomeAsUpEnabled(true)

        binding.btnStickerEnquiryBarcode.setOnClickListener {
            barcode()
        }

        val extra = intent
         branch = extra.getStringExtra("branch").toString()
         baCode = extra.getStringExtra("baCode").toString()



        binding.btnStickerEnquirySubmit.setOnClickListener {
            checkStickerAndSubmit()
        }




    }

    fun barcode() {
        val i = Intent(this, CaptureActivity::class.java)
        startActivityForResult(i, 1)
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if(requestCode == 1){
            val brcodedatavalue = data!!.getStringExtra("BarCodeValue")
            binding.etxtStickerNo.setText(brcodedatavalue)
        }
    }

    private fun checkStickerAndSubmit() {
        val sticker: String = binding.etxtStickerNo.getText().trim().toString()
        if (TextUtils.isEmpty(sticker) || sticker.length != 10 ) {
            Toast.makeText(this, "Please enter valid Sticker No.", Toast.LENGTH_SHORT).show()
            return
        }
        if (Util.isNetworkAvailable(this)) {

               getStickerEnquiryDetailFromAPI(this,baCode,sticker,binding.webviewStickerEnquiry).execute()

        } else {
            Util.showAlertNoInternetConnection(this)
        }
    }


    class getStickerEnquiryDetailFromAPI internal constructor(context: Activity, staffcode: String, stickerNo:String, webView: WebView) : AsyncTask<Void?, Void?, String?>() {
        private val TAG = "StickerEnquiryActivity"
        private var progressDialog: ProgressDialog? = null
        private val staffcode: String = staffcode
        private val stickerNo: String = stickerNo
        val ref: WeakReference<Activity> = WeakReference(context)
        var webView = webView

        override fun onPreExecute() {
            super.onPreExecute()
            progressDialog = ProgressDialog(ref.get())
            progressDialog!!.setCancelable(false)
            progressDialog!!.setMessage("Please wait..")
            progressDialog!!.show()
        }

        override fun doInBackground(vararg p0: Void?): String? {
            var response: String? = null
            try {
                val url = Util.stickerEnquiryUrl()
                val method: String = MethodsConstants.METHOD_STICKER_ENQUIRY_HTML
                val nameSpace = Util.NameSpace()
                val inputParams = HashMap<String, String>()
                inputParams["staff_code"] = staffcode
                inputParams["sticker_no"] = stickerNo
                //Log.d(TAG, "doInBackground: staffcode $staffcode\nstickerNo $stickerNo")
                val crmSoapCall = CRMSoapCall()
                response = crmSoapCall.SoapCallingSTR(url, method, nameSpace, inputParams)
            } catch (e: Exception) {
                e.printStackTrace()
            }
            return response
        }

        override fun onPostExecute(result: String?) {
            progressDialog!!.dismiss()
            if (result!=null){
                val resultObj = JSONObject(result)
                val msg: String = resultObj.getString("MESSAGE")
                if (msg.equals("OK")){
                    val html: String = resultObj.getString("HTML")
                    webView.loadDataWithBaseURL(null,html, "text/HTML", "UTF-8",null)

                    Log.d("circular_path==>",html)
                }else{
                    Toast.makeText(ref.get(),msg,Toast.LENGTH_LONG).show()
                }
            }else{
                Toast.makeText(ref.get(),"server not respond please try again!",Toast.LENGTH_LONG).show()
            }
        }

    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        when (item.itemId) {
            android.R.id.home -> {
                finish()
                return true
            }
        }
        return super.onOptionsItemSelected(item)
    }
}