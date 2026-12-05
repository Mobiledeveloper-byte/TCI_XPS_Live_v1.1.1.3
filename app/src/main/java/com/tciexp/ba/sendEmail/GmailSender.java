package com.tciexp.ba.sendEmail;

import android.se.omapi.Session;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.PrintWriter;
import java.net.Authenticator;
import java.net.PasswordAuthentication;
import java.security.Security;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.SQLFeatureNotSupportedException;
import java.util.Properties;
import java.util.logging.Logger;
import javax.sql.DataSource;

import retrofit2.http.Multipart;

public class GmailSender extends Authenticator
{
    private String mailhost = "smtp.gmail.com";
    private String user;
    private String password;
    private Session session;
    private Multipart _multipart;

    static
    {
        Security.addProvider(new JSSEProvider());
    }

    public GmailSender(String user, String password)
    {
        this.user = user;
        this.password = password;

        Properties props = new Properties();
        props.setProperty("mail.transport.protocol", "smtp");
        props.setProperty("mail.host", mailhost);
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.port", "465");
        props.put("mail.smtp.socketFactory.port", "465");
        props.put("mail.smtp.socketFactory.class","javax.net.ssl.SSLSocketFactory");
        props.put("mail.smtp.socketFactory.fallback", "false");
        props.setProperty("mail.smtp.quitwait", "false");

        //session = Session.getDefaultInstance(props, this);
        //_multipart = new MimeMultipart();
    }

    protected PasswordAuthentication getPasswordAuthentication()
    {
        return null;
                //new PasswordAuthentication(user, "password");
    }

    public synchronized void sendMail(String subject, String body, String sender, String recipients) throws Exception
    {
        //MimeMessage message = new MimeMessage(session);
        //DataHandler handler = new DataHandler(new ByteArrayDataSource(body.getBytes(), "text/plain"));
        //message.setSender(new InternetAddress(sender));
        //message.setSubject(subject);

        //message.setText(body);
        //message.setDataHandler(handler);
        //if(_multipart.getCount() > 0)
          //  message.setContent(_multipart);
        //if (recipients.indexOf(',') > 0)
            //message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(recipients));
        //else
          //  message.setRecipient(Message.RecipientType.TO, new InternetAddress(recipients));
        //Transport.send(message);

    }

    public void addAttachment(String filename) throws Exception
    {
        //BodyPart messageBodyPart = new MimeBodyPart();
        //DataSource source = new FileDataSource(filename);
        //messageBodyPart.setDataHandler(new DataHandler(source));
        //messageBodyPart.setFileName(filename);

        //_multipart.addBodyPart(messageBodyPart);
    }

    public class ByteArrayDataSource implements DataSource
    {
        private byte[] data;
        private String type;

        public ByteArrayDataSource(byte[] data, String type)
        {
            super();
            this.data = data;
            this.type = type;
        }

        public ByteArrayDataSource(byte[] data)
        {
            super();
            this.data = data;
        }

        public void setType(String type)
        {
            this.type = type;
        }

        public String getContentType()
        {
            if (type == null)
                return "application/octet-stream";
            else
                return type;
        }

        public InputStream getInputStream() throws IOException
        {
            return new ByteArrayInputStream(data);
        }

        public String getName()
        {
            return "ByteArrayDataSource";
        }

        public OutputStream getOutputStream() throws IOException
        {
            throw new IOException("Not Supported");
        }

        @Override
        public Connection getConnection() throws SQLException {
            return null;
        }

        @Override
        public Connection getConnection(String s, String s1) throws SQLException {
            return null;
        }

        @Override
        public <T> T unwrap(Class<T> aClass) throws SQLException {
            return null;
        }

        @Override
        public boolean isWrapperFor(Class<?> aClass) throws SQLException {
            return false;
        }

        @Override
        public PrintWriter getLogWriter() throws SQLException {
            return null;
        }

        @Override
        public void setLogWriter(PrintWriter printWriter) throws SQLException {

        }

        @Override
        public void setLoginTimeout(int i) throws SQLException {

        }

        @Override
        public int getLoginTimeout() throws SQLException {
            return 0;
        }

        @Override
        public Logger getParentLogger() throws SQLFeatureNotSupportedException {
            return null;
        }
    }
}