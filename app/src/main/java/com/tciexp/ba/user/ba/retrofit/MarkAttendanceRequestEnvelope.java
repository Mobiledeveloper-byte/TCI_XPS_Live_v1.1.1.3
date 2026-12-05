package com.tciexp.ba.user.ba.retrofit;

import org.simpleframework.xml.Element;
import org.simpleframework.xml.Namespace;
import org.simpleframework.xml.NamespaceList;
import org.simpleframework.xml.Root;

@Root(name = "soap12:Envelope")
@NamespaceList({
        @Namespace( prefix = "xsi", reference = "http://www.w3.org/2001/XMLSchema-instance"),
        @Namespace( prefix = "xsd", reference = "http://www.w3.org/2001/XMLSchema"),
        @Namespace( prefix = "soap12", reference = "http://www.w3.org/2003/05/soap-envelope")
})
public class MarkAttendanceRequestEnvelope {

    @Element(name = "soap12:Body", required = true)
    private MarkAttendanceReqBody body;

    public MarkAttendanceReqBody getBody() {
        return body;
    }

    public void setBody(MarkAttendanceReqBody body) {
        this.body = body;
    }
}
