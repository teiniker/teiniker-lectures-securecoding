package org.se.lab;

import java.io.IOException;
import java.io.InputStream;
import java.security.*;
import java.security.cert.CertificateException;
import org.apache.commons.codec.binary.Hex;
import org.junit.Test;

public class KeyStoreTest
{
    private PrivateKey privateKey;
    private PublicKey publicKey;

    @Test
    public void testReadKeysFromKeyStore()
            throws IOException, KeyStoreException, CertificateException,
            NoSuchAlgorithmException, UnrecoverableEntryException
    {
        InputStream ins = KeyStoreTest.class.getResourceAsStream("/keystore.pfx");

        KeyStore keyStore = KeyStore.getInstance("PKCS12");
        keyStore.load(ins, "student".toCharArray());   //Keystore password
        KeyStore.PasswordProtection keyPassword =      //Key password
                new KeyStore.PasswordProtection("student".toCharArray());

        KeyStore.PrivateKeyEntry privateKeyEntry =
                (KeyStore.PrivateKeyEntry) keyStore.getEntry("testkey", keyPassword);

        java.security.cert.Certificate cert = keyStore.getCertificate("testkey");
        PublicKey publicKey = cert.getPublicKey();
        PrivateKey privateKey = privateKeyEntry.getPrivateKey();

        System.out.println("private key: " + Hex.encodeHexString(privateKey.getEncoded()));
        System.out.println("public key : " + Hex.encodeHexString(publicKey.getEncoded()));
    }
}
