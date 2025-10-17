package com.example.bankcards.util;

import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.util.Base64;

public class CryptoUtil {

	private static final String ALGO = "AES";
	private static final String CIPHER = "AES/GCM/NoPadding";
	private static final int GCM_TAG_LENGTH = 128; // bits
	private static final int IV_LENGTH = 12; // bytes

	public static String encryptAesGcm(String plaintext, byte[] key) {
		try {
			byte[] iv = new byte[IV_LENGTH];
			new SecureRandom().nextBytes(iv);
			Cipher cipher = Cipher.getInstance(CIPHER);
			cipher.init(Cipher.ENCRYPT_MODE, new SecretKeySpec(key, ALGO), new GCMParameterSpec(GCM_TAG_LENGTH, iv));
			byte[] ciphertext = cipher.doFinal(plaintext.getBytes(StandardCharsets.UTF_8));
			ByteBuffer bb = ByteBuffer.allocate(iv.length + ciphertext.length);
			bb.put(iv);
			bb.put(ciphertext);
			return Base64.getEncoder().encodeToString(bb.array());
		} catch (Exception e) {
			throw new IllegalStateException("Encryption failed", e);
		}
	}

	public static String decryptAesGcm(String base64Ciphertext, byte[] key) {
		try {
			byte[] input = Base64.getDecoder().decode(base64Ciphertext);
			ByteBuffer bb = ByteBuffer.wrap(input);
			byte[] iv = new byte[IV_LENGTH];
			bb.get(iv);
			byte[] ciphertext = new byte[bb.remaining()];
			bb.get(ciphertext);
			Cipher cipher = Cipher.getInstance(CIPHER);
			cipher.init(Cipher.DECRYPT_MODE, new SecretKeySpec(key, ALGO), new GCMParameterSpec(GCM_TAG_LENGTH, iv));
			byte[] plain = cipher.doFinal(ciphertext);
			return new String(plain, StandardCharsets.UTF_8);
		} catch (Exception e) {
			throw new IllegalStateException("Decryption failed", e);
		}
	}

	public static String maskCardNumber(String plainCardNumber) {
		if (plainCardNumber == null || plainCardNumber.length() < 4) return "****";
		
		// Remove any non-digit characters
		String cleanNumber = plainCardNumber.replaceAll("[^0-9]", "");
		
		if (cleanNumber.length() < 4) return "****";
		
		String last4 = cleanNumber.substring(cleanNumber.length() - 4);
		return "**** **** **** " + last4;
	}
}


