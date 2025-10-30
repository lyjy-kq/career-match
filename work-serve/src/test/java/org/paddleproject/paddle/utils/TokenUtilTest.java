//package org.paddleproject.paddle.utils;
//
//import org.junit.jupiter.api.Test;
//import org.paddleproject.paddle.entity.Admin;
//import org.paddleproject.paddle.entity.User;
//
//import java.util.HashMap;
//import java.util.Map;
//
//import static org.junit.jupiter.api.Assertions.*;
//
//class TokenUtilTest {
//
//    @Test
//    void testGenAccessToken_Success() {
//        // Given
//        Map<String, Object> claims = new HashMap<>();
//        claims.put("userId", 1);
//        claims.put("username", "testuser");
//
//        // When
//        String token = TokenUtil.genAccessToken(claims);
//
//        // Then
//        assertNotNull(token);
//        assertTrue(token.length() > 0);
//        assertTrue(token.contains("."));
//    }
//
//    @Test
//    void testGenAccessToken_EmptyClaims() {
//        // Given
//        Map<String, Object> claims = new HashMap<>();
//
//        // When
//        String token = TokenUtil.genAccessToken(claims);
//
//        // Then
//        assertNotNull(token);
//        assertTrue(token.length() > 0);
//    }
//
//    @Test
//    void testParsePayloadWithUser_Success() {
//        // Given
//        User user = new User();
//        user.setUserId(1);
//        user.setUsername("testuser");
//        user.setAccountName("Test User");
//        String token = TokenUtil.createToken(user);
//
//        // When
//        User parsedUser = TokenUtil.parsePayloadWithUser(token);
//
//        // Then
//        assertNotNull(parsedUser);
//        assertEquals(user.getUserId(), parsedUser.getUserId());
//        assertEquals(user.getUsername(), parsedUser.getUsername());
//        assertEquals(user.getAccountName(), parsedUser.getAccountName());
//    }
//
//    @Test
//    void testParsePayloadWithUser_InvalidToken() {
//        // Given
//        String invalidToken = "invalid.token.here";
//
//        // When
//        User parsedUser = TokenUtil.parsePayloadWithUser(invalidToken);
//
//        // Then
//        assertNull(parsedUser);
//    }
//
//    @Test
//    void testParsePayloadWithUser_NullToken() {
//        // Given
//        String token = null;
//
//        // When
//        User parsedUser = TokenUtil.parsePayloadWithUser(token);
//
//        // Then
//        assertNull(parsedUser);
//    }
//
//    @Test
//    void testParsePayloadWithAdmin_Success() {
//        // Given
//        Admin admin = new Admin();
//        admin.setAdminId(1);
//        admin.setUsername("admin");
//        admin.setRealName("系统管理员");
//        String token = TokenUtil.generateToken(admin);
//
//        // When
//        Admin parsedAdmin = TokenUtil.parsePayloadWithAdmin(token);
//
//        // Then
//        assertNotNull(parsedAdmin);
//        assertEquals(admin.getAdminId(), parsedAdmin.getAdminId());
//        assertEquals(admin.getUsername(), parsedAdmin.getUsername());
//        assertEquals(admin.getRealName(), parsedAdmin.getRealName());
//    }
//
//    @Test
//    void testParsePayloadWithAdmin_InvalidToken() {
//        // Given
//        String invalidToken = "invalid.token.here";
//
//        // When
//        Admin parsedAdmin = TokenUtil.parsePayloadWithAdmin(invalidToken);
//
//        // Then
//        assertNull(parsedAdmin);
//    }
//
//    @Test
//    void testParsePayloadWithAdmin_NullToken() {
//        // Given
//        String token = null;
//
//        // When
//        Admin parsedAdmin = TokenUtil.parsePayloadWithAdmin(token);
//
//        // Then
//        assertNull(parsedAdmin);
//    }
//
//    @Test
//    void testCreateToken_Success() {
//        // Given
//        User user = new User();
//        user.setUserId(1);
//        user.setUsername("testuser");
//        user.setAccountName("Test User");
//
//        // When
//        String token = TokenUtil.createToken(user);
//
//        // Then
//        assertNotNull(token);
//        assertTrue(token.length() > 0);
//    }
//
//    @Test
//    void testCreateToken_NullUser() {
//        // Given
//        User user = null;
//
//        // When & Then
//        assertThrows(NullPointerException.class, () -> {
//            TokenUtil.createToken(user);
//        });
//    }
//
//    @Test
//    void testGenerateToken_Success() {
//        // Given
//        Admin admin = new Admin();
//        admin.setAdminId(1);
//        admin.setUsername("admin");
//        admin.setRealName("系统管理员");
//
//        // When
//        String token = TokenUtil.generateToken(admin);
//
//        // Then
//        assertNotNull(token);
//        assertTrue(token.length() > 0);
//    }
//
//    @Test
//    void testGenerateToken_NullAdmin() {
//        // Given
//        Admin admin = null;
//
//        // When
//        String token = TokenUtil.generateToken(admin);
//
//        // Then
//        assertNull(token);
//    }
//
//    @Test
//    void testGenerateToken_AdminWithNullFields() {
//        // Given
//        Admin admin = new Admin();
//        // All fields are null
//
//        // When
//        String token = TokenUtil.generateToken(admin);
//
//        // Then
//        assertNotNull(token);
//        assertTrue(token.length() > 0);
//    }
//
//    @Test
//    void testParseClaim_Success() {
//        // Given
//        Map<String, Object> claims = new HashMap<>();
//        claims.put("test", "value");
//        String token = TokenUtil.genAccessToken(claims);
//
//        // When
//        var result = TokenUtil.parseClaim(token);
//
//        // Then
//        assertNotNull(result);
//        assertNotNull(result.getPayload());
//        assertEquals("value", result.getPayload().get("test"));
//    }
//
//    @Test
//    void testParseHeader_Success() {
//        // Given
//        Map<String, Object> claims = new HashMap<>();
//        claims.put("test", "value");
//        String token = TokenUtil.genAccessToken(claims);
//
//        // When
//        var header = TokenUtil.parseHeader(token);
//
//        // Then
//        assertNotNull(header);
//        assertEquals("JWT", header.get("typ"));
//        assertEquals("HS256", header.get("alg"));
//    }
//}