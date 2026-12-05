package com.tciexp.ba.activity

import android.app.Activity
import android.app.ProgressDialog
import android.graphics.Bitmap
import android.os.AsyncTask
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.view.View
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.ProgressBar
import android.widget.Toast
import androidx.annotation.RequiresApi
import androidx.appcompat.app.AppCompatActivity
import com.tciexp.ba.R
import com.tciexp.ba.commons.MethodsConstants
import com.tciexp.ba.util.CRMSoapCall
import com.tciexp.ba.util.Util
import org.json.JSONObject
import java.lang.ref.WeakReference
import java.util.*


class CircularActivity : AppCompatActivity() {
    var url  : String ="https://chromex1.tciexpress.in/BA_CIRCULAR/FEB-2021.pdf"
    //var pDialog : ProgressBar?=null

    // change by dev String ="http://210.210.3.162/XCRP/BA_CIRCULAR/FEB-2021.pdf"
//    "http://210.210.3.162/XCRP/BA_CIRCULAR/FEB-2021.pdf"
//    https://chromex1.tciexpress.in/BA_CIRCULAR/FEB-2021.pdf

    @RequiresApi(Build.VERSION_CODES.O)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_circular)
        //setSupportActionBar(toolbar)
        supportActionBar?.apply {
            title = "Circular"
            setDisplayHomeAsUpEnabled(true)
            setDisplayShowHomeEnabled(true)
        }
        val  webView:WebView =findViewById(R.id.webView)
        val  pDialog =  findViewById<ProgressBar>(R.id.progressBar)

       /* pDialog =  findViewById<ProgressBar>(R.id.progressBar)
        val doc2 = """<div style="width: 100%; height: 100%; position: relative;">
      <iframe src="http://docs.google.com/viewer?url=$url&embedded=true"   width="100%" height="100%" frameborder="0" scrolling="no" seamless=""></iframe>
      <div style="width: 140px; height: 140px; position: absolute; opacity: 0; right: 10px; top: 10px;">&nbsp;</div>
       </div>"""
        webView =findViewById(R.id.webView)

        webView!!.getSettings().setJavaScriptEnabled(true)
        webView!!.getSettings().setPluginState(WebSettings.PluginState.ON)
        webView!!.getSettings().setAllowFileAccess(true)
        //webView.setWebViewClient(new MyBrowser());
        webView!!.getSettings().setAllowFileAccess(true)
        webView!!.getSettings().setAllowContentAccess(true)
        webView!!.getSettings().setAllowFileAccessFromFileURLs(true)
        webView!!.getSettings().setJavaScriptCanOpenWindowsAutomatically(true)

        webView!!.getSettings().setDomStorageEnabled(true)
        //webView!!.getSettings().setUseWideViewPort(true)
        //webView!!.getSettings().setLoadWithOverviewMode(true)
        //webView!!.getSettings().setDefaultFontSize(200)
        webView!!.getSettings().setBuiltInZoomControls(true);
        //webView.getSettings().setSupportZoom(true);
        webView!!.loadData(doc2, "text/html", "UTF-8")


        webView!!.webViewClient = object : WebViewClient() {
            override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                super.onPageStarted(view, url, favicon)
                pDialog!!.visibility = View.VISIBLE
            }
            override fun onPageFinished(view: WebView, url: String) {
                super.onPageFinished(view, url)
                pDialog!!.visibility = View.GONE
            }

        }*/

        val imei_no = Util.getStringPreferences(this, Util.PREFS_IMEI, "")
        val sim_no = Util.getStringPreferences(this, Util.PREFS_SIMID, "")
        val user_type = Util.getStringPreferences(this, Util.PREFS_SESSION_USER_TYPE, "")

        getPDFurlFromAPI(this,imei_no,sim_no,user_type,webView, pDialog).execute()

    }
    companion object {
        class getPDFurlFromAPI internal constructor(context: Activity,imei_no: String,sim_no:String,user_type:String,webView:WebView,pDialog:ProgressBar) : AsyncTask<Void?, Void?, String?>() {
            val ref: WeakReference<Activity> = WeakReference(context)
            var progressDialog : ProgressDialog?=null
            var imei_no:String =imei_no
            var sim_no: String = sim_no
            var user_type: String = user_type
            val METHOD = MethodsConstants.METHOD_Circular_Path
            var response: String? = null
            var webView: WebView = webView
           var  pDialog:ProgressBar =pDialog

            override fun onPreExecute() {
                super.onPreExecute()
                progressDialog = ProgressDialog(ref.get())
                progressDialog!!.setCancelable(false)
                progressDialog!!.setMessage("Please wait...")
                progressDialog!!.show()

            }
            override fun doInBackground(vararg p0: Void?): String? {
                try {
                    val url = Util.TestURL(ref.get())
                    val nameSpace = Util.NameSpace()
                    val inputParams = HashMap<String, String>()
                    inputParams["imei_no"] = imei_no
                    inputParams["sim_no"] = sim_no
                    inputParams["user_type"] = user_type
                    val crmSoapCall = CRMSoapCall()
                    response = crmSoapCall.SoapCallingSTR(url, METHOD, nameSpace, inputParams)
                } catch (e : Exception ) {
                    e.printStackTrace()
                }
                return response
            }

            override fun onPostExecute(result: String?) {
                super.onPostExecute(result)
                progressDialog!!.dismiss()
                if (result!=null){
                    val resultObj = JSONObject(response)
                    val msg: String = resultObj.getString("MESSAGE")
                    if (msg.equals("OK")){
                        val PATH: String = resultObj.getString("PATH")
                        Log.d("circular_path==>",PATH)
                        CircularActivity().setPdfUrlForView(pDialog,webView,PATH)
                    }
                }else{
                    Toast.makeText(ref.get(),"server not respond please try again!",Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    fun setPdfUrlForView(pDialog:ProgressBar,webView :WebView,urlPath: String){
        val doc2 = """<div style="width: 100%; height: 100%; position: relative;"> 
        <iframe src="http://docs.google.com/viewer?url=$urlPath&embedded=true"   width="100%" height="100%" frameborder="0" scrolling="no" seamless=""></iframe>
        <div style="width: 140px; height: 140px; position: absolute; opacity: 0; right: 10px; top: 10px;">&nbsp;</div>
        </div>"""

        webView.loadDataWithBaseURL(null, doc2, "text/html", "UTF-8",null)
        //change by dev setJavaScriptEnabled = true
        webView.getSettings().setJavaScriptEnabled(false)
        webView.getSettings().setPluginState(WebSettings.PluginState.ON)
        webView.getSettings().setAllowFileAccess(true)
        webView.getSettings().setDomStorageEnabled(true)
        webView.getSettings().setAllowContentAccess(true)
        //change by dev setAllowFileAccessFromFileURLs = true
        webView.getSettings().setAllowFileAccessFromFileURLs(false)
        webView.getSettings().setJavaScriptCanOpenWindowsAutomatically(true)
        webView.getSettings().setDomStorageEnabled(true)
        webView.getSettings().setBuiltInZoomControls(true)

        webView.webViewClient = object : WebViewClient() {
            override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                super.onPageStarted(view, url, favicon)
                pDialog.visibility = View.VISIBLE
            }
            override fun onPageFinished(view: WebView, url: String) {
                super.onPageFinished(view, url)
                pDialog.visibility = View.GONE
            }
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressed()
        return true
    }


}






