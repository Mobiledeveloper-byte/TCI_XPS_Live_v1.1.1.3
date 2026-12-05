package com.tciexp.ba.user.ba.retrofit;

import com.tciexp.ba.util.Util;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.Headers;
import retrofit2.http.POST;

public interface MarkAttendanceApi {

    @Headers({"Content-Type: text/xml",
            "Accept-Charset: utf-8"})
    @POST(Util.RETROFIT_WEBSERVICE_CLASS)               // eg:: /uszip.asmx
    Call<MarkAttendanceResponseEnvelope> reqAttendanceInfo(@Body MarkAttendanceReqBody body);
}
