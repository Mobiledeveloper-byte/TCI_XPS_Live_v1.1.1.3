package com.tciexp.ba.user.ba.retrofit;

import android.util.Log;

import org.simpleframework.xml.convert.AnnotationStrategy;
import org.simpleframework.xml.core.Persister;

import java.util.List;
import java.util.concurrent.TimeUnit;

import okhttp3.ConnectionSpec;
import okhttp3.OkHttpClient;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Retrofit;
import retrofit2.converter.simplexml.SimpleXmlConverterFactory;

public class RetrofitClient {
    private static final String TAG = "RetrofitClient";
    private static Retrofit retrofit;

    // TRIAL

    public static final String BASE_URL_TRIAL = "http://124.7.209.84/BA_WebService_Testing_Trial/";
//https://bamobileapi.tciexpress.in/
    //http://124.7.209.84/BA_WebService_Testing_Trial/
// change by dev  public static final String BASE_URL_TRIAL = "http://124.7.209.84/BA_WebService_Testing_Trial/";
    // LIVE
//    private static final String BASE_URL_LIVE = "https://empmobileapi.tciexpress.in/WEBAPI/api/";


    public static Retrofit getRetrofitInstance() {
        if (retrofit == null) {
            OkHttpClient client = new OkHttpClient();
            List<ConnectionSpec> spec = client.connectionSpecs();
            Log.d(TAG, "getRetrofitInstance: =============> " + spec.toString());

            retrofit = new Retrofit.Builder()
                    .client(new OkHttpClient.Builder()
                            .connectTimeout(1, TimeUnit.MINUTES)
                            .readTimeout(1, TimeUnit.MINUTES)
                            .writeTimeout(1, TimeUnit.MINUTES)
                            .addInterceptor(new HttpLoggingInterceptor()
                                    .setLevel(HttpLoggingInterceptor.Level.BODY))
                            .build())

                    .baseUrl(BASE_URL_TRIAL)
                    .addConverterFactory(
                            SimpleXmlConverterFactory.createNonStrict(
                                    new Persister(new AnnotationStrategy())))
                    .build();
        }
        return retrofit;
    }
}

// temp - OTP
//    private static final String BASE_SMS_URL = "http://smslogin.pcexpert.in/api/mt/";
