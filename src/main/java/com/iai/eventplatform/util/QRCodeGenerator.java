/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.iai.eventplatform.util;

import com.google.zxing.*;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel;
import java.io.ByteArrayOutputStream;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.util.Base64;
import java.util.EnumMap;
import java.util.Map;


/**
 *
 * @author michel
 */
public class QRCodeGenerator {
    
    private static final String SECRET_KEY = System.getenv("QR_HMAC_KEY");

    /**
     * Génère un QR Code sécurisé pour un billet.
     * Contenu = codeUnique + "|" + HMAC-SHA256(codeUnique)
     * @param codeUnique UUID du billet
     * @param largeur    largeur image en pixels
     * @return tableau d'octets PNG
     */
    public static byte[] generer(String codeUnique, int largeur) throws Exception {
        String signature = hmacSha256(codeUnique, SECRET_KEY);
        String contenu   = codeUnique + "|" + signature;

        Map<EncodeHintType, Object> hints = new EnumMap<>(EncodeHintType.class);
        hints.put(EncodeHintType.ERROR_CORRECTION, ErrorCorrectionLevel.H);
        hints.put(EncodeHintType.CHARACTER_SET, "UTF-8");

        BitMatrix matrix = new MultiFormatWriter()
            .encode(contenu, BarcodeFormat.QR_CODE, largeur, largeur, hints);

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        MatrixToImageWriter.writeToStream(matrix, "PNG", out);
        return out.toByteArray();   // Stocké dans Ticket.qrCodeData (BLOB)
    }

    /**
     * Valide un QR Code scanné : vérifie HMAC et recherche en base.
     */
    public static boolean valider(String contenuScan, String SECRET_KEY) {
        String[] parts = contenuScan.split("\\|");
        if (parts.length != 2) return false;
        String codeUnique = parts[0];
        String sigRecue   = parts[1];
        try {
            String sigAttendue = hmacSha256(codeUnique, SECRET_KEY);
            return sigAttendue.equals(sigRecue);  // Signature valide ?
        } catch (Exception e) { return false; }
    }

    private static String hmacSha256(String data, String key) throws Exception {
        Mac mac = Mac.getInstance("HmacSHA256");
        mac.init(new SecretKeySpec(key.getBytes("UTF-8"), "HmacSHA256"));
        return Base64.getEncoder().encodeToString(mac.doFinal(data.getBytes("UTF-8")));
    }

}
