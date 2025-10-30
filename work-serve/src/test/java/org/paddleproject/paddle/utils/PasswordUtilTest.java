//package org.paddleproject.paddle.utils;
//
//import org.junit.jupiter.api.Test;
//import org.junit.jupiter.api.extension.ExtendWith;
//import org.mockito.junit.jupiter.MockitoExtension;
//
//import static org.junit.jupiter.api.Assertions.*;
//
//@ExtendWith(MockitoExtension.class)
//class PasswordUtilTest {
//
//    @Test
//    void testGenerateSalt_Success() {
//        // When
//        String salt1 = PasswordUtil.generateSalt();
//        String salt2 = PasswordUtil.generateSalt();
//
//        // Then
//        assertNotNull(salt1);
//        assertNotNull(salt2);
//        assertTrue(salt1.length() > 0);
//        assertTrue(salt2.length() > 0);
//        // Salts should be different
//        assertNotEquals(salt1, salt2);
//    }
//
//    @Test
//    void testEncryptPassword_Success() {
//        // Given
//        String password = "testPassword123";
//        String salt = PasswordUtil.generateSalt();
//
//        // When
//        String encryptedPassword = PasswordUtil.encryptPassword(password, salt);
//
//        // Then
//        assertNotNull(encryptedPassword);
//        assertTrue(encryptedPassword.length() > 0);
//        assertNotEquals(password, encryptedPassword);
//    }
//
//    @Test
//    void testEncryptPassword_SamePasswordSameSalt() {
//        // Given
//        String password = "testPassword123";
//        String salt = PasswordUtil.generateSalt();
//
//        // When
//        String encrypted1 = PasswordUtil.encryptPassword(password, salt);
//        String encrypted2 = PasswordUtil.encryptPassword(password, salt);
//
//        // Then
//        assertEquals(encrypted1, encrypted2);
//    }
//
//    @Test
//    void testEncryptPassword_SamePasswordDifferentSalt() {
//        // Given
//        String password = "testPassword123";
//        String salt1 = PasswordUtil.generateSalt();
//        String salt2 = PasswordUtil.generateSalt();
//
//        // When
//        String encrypted1 = PasswordUtil.encryptPassword(password, salt1);
//        String encrypted2 = PasswordUtil.encryptPassword(password, salt2);
//
//        // Then
//        assertNotEquals(encrypted1, encrypted2);
//    }
//
//    @Test
//    void testEncryptPassword_NullPassword() {
//        // Given
//        String password = null;
//        String salt = PasswordUtil.generateSalt();
//
//        // When & Then
//        assertThrows(NullPointerException.class, () -> {
//            PasswordUtil.encryptPassword(password, salt);
//        });
//    }
//
//    @Test
//    void testEncryptPassword_NullSalt() {
//        // Given
//        String password = "testPassword123";
//        String salt = null;
//
//        // When & Then
//        assertThrows(NullPointerException.class, () -> {
//            PasswordUtil.encryptPassword(password, salt);
//        });
//    }
//
//    @Test
//    void testEncryptPassword_SpecialCharacters() {
//        // Given
//        String password = "!@#$%^&*()_+-=[]{}|;:,.<>?";
//        String salt = PasswordUtil.generateSalt();
//
//        // When
//        String encryptedPassword = PasswordUtil.encryptPassword(password, salt);
//
//        // Then
//        assertNotNull(encryptedPassword);
//        assertFalse(encryptedPassword.isEmpty());
//        assertNotEquals(password, encryptedPassword);
//    }
//
//    @Test
//    void testEncryptPassword_ChineseCharacters() {
//        // Given
//        String password = "测试密码123";
//        String salt = PasswordUtil.generateSalt();
//
//        // When
//        String encryptedPassword = PasswordUtil.encryptPassword(password, salt);
//
//        // Then
//        assertNotNull(encryptedPassword);
//        assertFalse(encryptedPassword.isEmpty());
//        assertNotEquals(password, encryptedPassword);
//    }
//
//    @Test
//    void testEncryptPassword_VeryLongPassword() {
//        // Given
//        String password = "a".repeat(1000);
//        String salt = PasswordUtil.generateSalt();
//
//        // When
//        String encryptedPassword = PasswordUtil.encryptPassword(password, salt);
//
//        // Then
//        assertNotNull(encryptedPassword);
//        assertFalse(encryptedPassword.isEmpty());
//        assertNotEquals(password, encryptedPassword);
//    }
//
//    @Test
//    void testVerifyPassword_Success() {
//        // Given
//        String password = "testPassword123";
//        String salt = PasswordUtil.generateSalt();
//        String encryptedPassword = PasswordUtil.encryptPassword(password, salt);
//
//        // When
//        boolean result = PasswordUtil.verifyPassword(password, salt, encryptedPassword);
//
//        // Then
//        assertTrue(result);
//    }
//
//    @Test
//    void testVerifyPassword_WrongPassword() {
//        // Given
//        String correctPassword = "testPassword123";
//        String wrongPassword = "wrongPassword123";
//        String salt = PasswordUtil.generateSalt();
//        String encryptedPassword = PasswordUtil.encryptPassword(correctPassword, salt);
//
//        // When
//        boolean result = PasswordUtil.verifyPassword(wrongPassword, salt, encryptedPassword);
//
//        // Then
//        assertFalse(result);
//    }
//
//    @Test
//    void testVerifyPassword_WrongSalt() {
//        // Given
//        String password = "testPassword123";
//        String correctSalt = PasswordUtil.generateSalt();
//        String wrongSalt = PasswordUtil.generateSalt();
//        String encryptedPassword = PasswordUtil.encryptPassword(password, correctSalt);
//
//        // When
//        boolean result = PasswordUtil.verifyPassword(password, wrongSalt, encryptedPassword);
//
//        // Then
//        assertFalse(result);
//    }
//
//    @Test
//    void testVerifyPassword_NullPassword() {
//        // Given
//        String password = null;
//        String salt = PasswordUtil.generateSalt();
//        String encryptedPassword = PasswordUtil.encryptPassword("test", salt);
//
//        // When & Then
//        assertThrows(NullPointerException.class, () -> {
//            PasswordUtil.verifyPassword(password, salt, encryptedPassword);
//        });
//    }
//
//    @Test
//    void testVerifyPassword_NullSalt() {
//        // Given
//        String password = "testPassword123";
//        String salt = null;
//        String encryptedPassword = "someEncryptedPassword";
//
//        // When & Then
//        assertThrows(NullPointerException.class, () -> {
//            PasswordUtil.verifyPassword(password, salt, encryptedPassword);
//        });
//    }
//
//    @Test
//    void testVerifyPassword_NullEncryptedPassword() {
//        // Given
//        String password = "testPassword123";
//        String salt = PasswordUtil.generateSalt();
//        String encryptedPassword = null;
//
//        // When
//        boolean result = PasswordUtil.verifyPassword(password, salt, encryptedPassword);
//
//        // Then
//        assertFalse(result);
//    }
//
//    @Test
//    void testVerifyPassword_EmptyEncryptedPassword() {
//        // Given
//        String password = "testPassword123";
//        String salt = PasswordUtil.generateSalt();
//
//        // When
//        boolean result = PasswordUtil.verifyPassword(password, salt, "");
//
//        // Then
//        assertFalse(result);
//    }
//
//    @Test
//    void testVerifyPassword_InvalidEncryptedPassword() {
//        // Given
//        String password = "testPassword123";
//        String salt = PasswordUtil.generateSalt();
//        String invalidEncrypted = "invalidEncryptedPassword";
//
//        // When
//        boolean result = PasswordUtil.verifyPassword(password, salt, invalidEncrypted);
//
//        // Then
//        assertFalse(result);
//    }
//
//    @Test
//    void testVerifyPassword_SpecialCharacters() {
//        // Given
//        String originalPassword = "!@#$%^&*()_+-=[]{}|;:,.<>?";
//        String salt = PasswordUtil.generateSalt();
//        String encryptedPassword = PasswordUtil.encryptPassword(originalPassword, salt);
//
//        // When
//        boolean result = PasswordUtil.verifyPassword(originalPassword, salt, encryptedPassword);
//
//        // Then
//        assertTrue(result);
//    }
//
//    @Test
//    void testVerifyPassword_ChineseCharacters() {
//        // Given
//        String originalPassword = "测试密码123";
//        String salt = PasswordUtil.generateSalt();
//        String encryptedPassword = PasswordUtil.encryptPassword(originalPassword, salt);
//
//        // When
//        boolean result = PasswordUtil.verifyPassword(originalPassword, salt, encryptedPassword);
//
//        // Then
//        assertTrue(result);
//    }
//
//    @Test
//    void testGenerateRandomPassword_Success() {
//        // When
//        String password1 = PasswordUtil.generateRandomPassword();
//        String password2 = PasswordUtil.generateRandomPassword();
//
//        // Then
//        assertNotNull(password1);
//        assertNotNull(password2);
//        assertEquals(8, password1.length());
//        assertEquals(8, password2.length());
//        // Passwords should be different
//        assertNotEquals(password1, password2);
//    }
//
//    @Test
//    void testGenerateRandomPassword_ContainsValidCharacters() {
//        // Given
//        String validChars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
//
//        // When
//        String password = PasswordUtil.generateRandomPassword();
//
//        // Then
//        assertNotNull(password);
//        assertEquals(8, password.length());
//
//        // Check that all characters are valid
//        for (char c : password.toCharArray()) {
//            assertTrue(validChars.indexOf(c) >= 0, "Password contains invalid character: " + c);
//        }
//    }
//
//    @Test
//    void testGenerateRandomPassword_MultipleGenerations() {
//        // When
//        String[] passwords = new String[100];
//        for (int i = 0; i < 100; i++) {
//            passwords[i] = PasswordUtil.generateRandomPassword();
//        }
//
//        // Then
//        for (String password : passwords) {
//            assertNotNull(password);
//            assertEquals(8, password.length());
//        }
//
//        // Check that we have some variety (not all the same)
//        boolean hasVariety = false;
//        for (int i = 1; i < passwords.length; i++) {
//            if (!passwords[i].equals(passwords[0])) {
//                hasVariety = true;
//                break;
//            }
//        }
//        assertTrue(hasVariety, "All generated passwords are the same");
//    }
//}