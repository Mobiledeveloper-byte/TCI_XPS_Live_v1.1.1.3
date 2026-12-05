package com.tciexp.ba.user.ba.retrofit;

import com.tciexp.ba.commons.MethodsConstants;

import org.simpleframework.xml.Element;
import org.simpleframework.xml.Namespace;
import org.simpleframework.xml.Root;

/**
 *   Followed - https://stackoverflow.com/questions/37825990/post-soap-xml-request-with-retrofit
 */

@Root(name = MethodsConstants.METHOD_MARK_BA_ATTENDANCE, strict = false)           // GetInfoByState
@Namespace(reference = RetrofitClient.BASE_URL_TRIAL)                              // http://www.webserviceX.NET
public class MarkAttendance {

    @Element(name = "imei_no", required = true)                            // USCity
    private String imei_no;

    @Element(name = "sim_no", required = true)
    private String sim_no;

    @Element(name = "branch_code", required = true)
    private String branch_code;

    @Element(name = "ba_code", required = true)
    private String ba_code;

    @Element(name = "mobile_no", required = true)
    private String mobile_no;

    @Element(name = "in_out", required = true)
    private String in_out;

    public String getImei_no() {
        return imei_no;
    }

    public void setImei_no(String imei_no) {
        this.imei_no = imei_no;
    }

    public String getSim_no() {
        return sim_no;
    }

    public void setSim_no(String sim_no) {
        this.sim_no = sim_no;
    }

    public String getBranch_code() {
        return branch_code;
    }

    public void setBranch_code(String branch_code) {
        this.branch_code = branch_code;
    }

    public String getBa_code() {
        return ba_code;
    }

    public void setBa_code(String ba_code) {
        this.ba_code = ba_code;
    }

    public String getMobile_no() {
        return mobile_no;
    }

    public void setMobile_no(String mobile_no) {
        this.mobile_no = mobile_no;
    }

    public String getIn_out() {
        return in_out;
    }

    public void setIn_out(String in_out) {
        this.in_out = in_out;
    }
}
