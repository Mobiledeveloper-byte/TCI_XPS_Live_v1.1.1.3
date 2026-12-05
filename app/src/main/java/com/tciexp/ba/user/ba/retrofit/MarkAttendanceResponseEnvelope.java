package com.tciexp.ba.user.ba.retrofit;

import com.tciexp.ba.commons.MethodsConstants;

import org.simpleframework.xml.Element;
import org.simpleframework.xml.Root;

@Root(name = "soap12:Body", strict = false)
public class MarkAttendanceResponseEnvelope {

    @Element(name = MethodsConstants.METHOD_MARK_BA_ATTENDANCE, required = false)       // GetInfoByState
    private MarkAttendance markAttendance;

    public MarkAttendance getMarkAttendance() {
        return markAttendance;
    }

    public void setMarkAttendance(MarkAttendance markAttendance) {
        this.markAttendance = markAttendance;
    }
}
