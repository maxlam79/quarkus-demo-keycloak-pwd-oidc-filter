package org.acme.auth.util;

import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.util.Base64;

public class CryptoUtil {

    private static final String ALGORITHM = "AES/GCM/NoPadding";
    private static final int GCM_IV_LENGTH = 12;      // 96-bit IV (recommended)
    private static final int GCM_TAG_LENGTH = 128;    // 128-bit authentication tag

    private final SecretKey secretKey;
    private final SecureRandom secureRandom = new SecureRandom( );

    private String base64EncryptionKey;

    public CryptoUtil( String base64EncryptionKey ) {
        this.base64EncryptionKey = base64EncryptionKey;

        if ( base64EncryptionKey == null || base64EncryptionKey.isBlank( ) ) {
            throw new IllegalStateException( "AES key is not configured! Set 'myapp.cookie.encryption.aes-gcm.key' in application.properties" );
        }

        byte[] keyBytes = Base64.getDecoder( ).decode( base64EncryptionKey );

        if ( keyBytes.length != 32 ) {
            throw new IllegalArgumentException( "AES-256 key must be 32 bytes (256 bits). Provided key is " + keyBytes.length + " bytes." );
        }

        this.secretKey = new SecretKeySpec( keyBytes, "AES" );
    }

    /**
     * Encrypts a plaintext string and returns Base64-encoded "IV:ciphertext:tag"
     */
    public String encrypt( String plaintext ) {
        if ( plaintext == null ) return null;

        try {
            byte[] iv = new byte[ GCM_IV_LENGTH ];
            secureRandom.nextBytes( iv );

            Cipher cipher = Cipher.getInstance( ALGORITHM );
            GCMParameterSpec spec = new GCMParameterSpec( GCM_TAG_LENGTH, iv );
            cipher.init( Cipher.ENCRYPT_MODE, secretKey, spec );

            byte[] ciphertext = cipher.doFinal( plaintext.getBytes( StandardCharsets.UTF_8 ) );

            // Prepend IV to ciphertext (IV is not secret)
            byte[] encrypted = new byte[ iv.length + ciphertext.length ];
            System.arraycopy( iv, 0, encrypted, 0, iv.length );
            System.arraycopy( ciphertext, 0, encrypted, iv.length, ciphertext.length );

            return Base64.getEncoder( ).encodeToString( encrypted );

        } catch ( Exception e ) {
            throw new RuntimeException( "Encryption failed", e );
        }
    }

    /**
     * Decrypts a Base64 string previously created by encrypt()
     */
    public String decrypt( String encryptedBase64 ) {
        if ( encryptedBase64 == null ) return null;

        try {
            byte[] encrypted = Base64.getDecoder( ).decode( encryptedBase64 );

            if ( encrypted.length < GCM_IV_LENGTH ) {
                throw new IllegalArgumentException( "Invalid encrypted data: too short" );
            }

            byte[] iv = new byte[ GCM_IV_LENGTH ];
            System.arraycopy( encrypted, 0, iv, 0, iv.length );

            byte[] ciphertext = new byte[ encrypted.length - GCM_IV_LENGTH ];
            System.arraycopy( encrypted, GCM_IV_LENGTH, ciphertext, 0, ciphertext.length );

            Cipher cipher = Cipher.getInstance( ALGORITHM );
            GCMParameterSpec spec = new GCMParameterSpec( GCM_TAG_LENGTH, iv );
            cipher.init( Cipher.DECRYPT_MODE, secretKey, spec );

            byte[] plaintext = cipher.doFinal( ciphertext );

            return new String( plaintext, StandardCharsets.UTF_8 );

        } catch ( Exception e ) {
            throw new RuntimeException( "Decryption failed - possibly wrong key or corrupted data", e );
        }
    }

}
