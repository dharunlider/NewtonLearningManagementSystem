package org.kreyzon.stripe.security;

import java.security.SecureRandom;

public class SecretGenerator {

    private static final String CHARACTERS = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
    private static final int SECRET_LENGTH = 96;

    public static String generateSecret() {
        SecureRandom random = new SecureRandom();
        StringBuilder secret = new StringBuilder();

        for (int i = 0; i < SECRET_LENGTH; i++) {
            int index = random.nextInt(CHARACTERS.length());
            secret.append(CHARACTERS.charAt(index));
        }

        return secret.toString();
    }

    public static void main(String[] args) {
        String jwtSecret = generateSecret();
        System.out.println("Generated JWT Secret: " + jwtSecret);
    }
}