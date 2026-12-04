package org.telegram.signing;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.Key;
import java.security.KeyStore;
import java.security.MessageDigest;
import java.security.PrivateKey;
import java.security.Signature;
import java.security.cert.X509Certificate;
import java.security.interfaces.RSAPublicKey;
import java.util.Arrays;
import java.util.HexFormat;

public final class StandaloneSigning {
    public static final String STORE_TYPE = "PKCS12";
    public static final String KEY_ALIAS = "telegramforkids";

    private StandaloneSigning() {}

    // Source-file mode lets CI run this check with Java 17 before starting Gradle.
    public static void main(String[] args) {
        try {
            System.out.println(certificateSha256(System.getenv("ANDROID_KEYSTORE_PATH"),
                    System.getenv("ANDROID_KEYSTORE_PASSWORD")));
        } catch (IllegalArgumentException e) {
            System.err.println(e.getMessage());
            System.exit(1);
        }
    }

    public static String certificateSha256(String path, String password) {
        if (path == null || path.isBlank() || password == null || password.isEmpty()) {
            throw new IllegalArgumentException("Set ANDROID_KEYSTORE_PATH and ANDROID_KEYSTORE_PASSWORD for standalone signing.");
        }
        File file = new File(path);
        if (!file.isAbsolute() || !file.isFile() || !file.canRead()) {
            throw new IllegalArgumentException("ANDROID_KEYSTORE_PATH must be an absolute path to a readable file.");
        }

        char[] secret = password.toCharArray();
        try {
            // Probe the file so Java's JKS/PKCS12 compatibility mode cannot accept a JKS here.
            KeyStore store = KeyStore.getInstance(file, secret);
            if (!STORE_TYPE.equalsIgnoreCase(store.getType())) {
                throw new IllegalArgumentException("The standalone signing keystore must be PKCS12.");
            }
            Key key = store.getKey(KEY_ALIAS, secret);
            if (!(key instanceof PrivateKey privateKey)
                    || !(store.getCertificate(KEY_ALIAS) instanceof X509Certificate certificate)) {
                throw new IllegalArgumentException("The keystore must contain a private key and X.509 certificate under alias telegramforkids.");
            }
            if (!(certificate.getPublicKey() instanceof RSAPublicKey publicKey)
                    || publicKey.getModulus().bitLength() != 4096) {
                throw new IllegalArgumentException("The standalone signing certificate must use a 4096-bit RSA key.");
            }
            certificate.checkValidity();

            byte[] challenge = "telegramforkids signing preflight".getBytes(StandardCharsets.UTF_8);
            Signature signature = Signature.getInstance("SHA256withRSA");
            signature.initSign(privateKey);
            signature.update(challenge);
            byte[] signed = signature.sign();
            signature.initVerify(publicKey);
            signature.update(challenge);
            if (!signature.verify(signed)) {
                throw new IllegalArgumentException("The signing certificate does not match the private key.");
            }

            byte[] digest = MessageDigest.getInstance("SHA-256").digest(certificate.getEncoded());
            return HexFormat.of().formatHex(digest);
        } catch (GeneralSecurityException | IOException e) {
            throw new IllegalArgumentException("Java could not open the signing keystore, unlock its private key, or validate its certificate. Check the PKCS12 file, shared password and certificate validity.");
        } finally {
            Arrays.fill(secret, '\0');
        }
    }
}
