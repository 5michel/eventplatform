/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.iai.eventplatform.util;

import jakarta.activation.DataHandler;
import javax.annotation.Resource;
import javax.ejb.Stateless;
import javax.jms.Session;
import javax.mail.Message;
import javax.mail.MessagingException;
import javax.mail.Transport;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeBodyPart;
import javax.mail.internet.MimeMessage;
import javax.mail.internet.MimeMultipart;
import javax.mail.util.ByteArrayDataSource;

/**
 *
 * @author michel
 */
@Stateless
public class EmailService {

    @Resource(lookup = "mail/eventplatformMail")  // Ressource JNDI GlassFish
    private Session mailSession;

    public void envoyerBillet(String destinataire, String nomEvenement,
                              byte[] qrCodePng) throws MessagingException {

        MimeMessage msg = new MimeMessage(mailSession);
        msg.setFrom(new InternetAddress("noreply@eventplatform.com"));
        msg.setRecipient(Message.RecipientType.TO, new InternetAddress(destinataire));
        msg.setSubject("Votre billet : " + nomEvenement);

        MimeMultipart multipart = new MimeMultipart();

        // Corps HTML
        MimeBodyPart corps = new MimeBodyPart();
        corps.setContent("<h2>Votre billet pour " + nomEvenement + "</h2>"
                       + "<img src='cid:qrcode' />", "text/html; charset=UTF-8");

        // QR Code en pièce jointe inline
        MimeBodyPart qrPart = new MimeBodyPart();
        qrPart.setDataHandler(new DataHandler(new ByteArrayDataSource(qrCodePng,"image/png")));
        qrPart.setContentID("<qrcode>");
        qrPart.setDisposition(MimeBodyPart.INLINE);

        multipart.addBodyPart(corps);
        multipart.addBodyPart(qrPart);
        msg.setContent(multipart);
        Transport.send(msg);
    }
}

