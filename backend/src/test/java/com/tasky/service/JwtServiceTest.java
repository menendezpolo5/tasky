package com.tasky.service;

import com.tasky.entity.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.HashMap;
import java.util.Map;

import static com.tasky.TestDataFactory.createUser;
import static org.assertj.core.api.Assertions.*;

/**
 * Unit tests for JwtService
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("JwtService Tests")
class JwtServiceTest {
    
    @InjectMocks
    private JwtService jwtService;
    
    private User testUser;
    private final String testSecret = "testSecretKey123456789012345678901234567890";
    private final Long testExpiration = 3600000L; // 1 hour
    
    @BeforeEach
    void setUp() {
        testUser = createUser();
        ReflectionTestUtils.setField(jwtService, "secret", testSecret);
        ReflectionTestUtils.setField(jwtService, "expiration", testExpiration);
    }
    
    @Test
    @DisplayName("Should generate token successfully")
    void shouldGenerateTokenSuccessfully() {
        // When
        String token = jwtService.generateToken(testUser);
        
        // Then
        assertThat(token).isNotNull();
        assertThat(token).isNotEmpty();
        assertThat(token.split("\\.")).hasSize(3); // JWT has 3 parts
    }
    
    @Test
    @DisplayName("Should generate token with extra claims successfully")
    void shouldGenerateTokenWithExtraClaimsSuccessfully() {
        // Given
        Map<String, Object> extraClaims = new HashMap<>();
        extraClaims.put("role", "USER");
        extraClaims.put("department", "IT");
        
        // When
        String token = jwtService.generateToken(extraClaims, testUser);
        
        // Then
        assertThat(token).isNotNull();
        assertThat(token).isNotEmpty();
        assertThat(token.split("\\.")).hasSize(3);
    }
    
    @Test
    @DisplayName("Should extract username from token successfully")
    void shouldExtractUsernameFromTokenSuccessfully() {
        // Given
        String token = jwtService.generateToken(testUser);
        
        // When
        String username = jwtService.extractUsername(token);
        
        // Then
        assertThat(username).isEqualTo("testuser");
    }
    
    @Test
    @DisplayName("Should extract expiration from token successfully")
    void shouldExtractExpirationFromTokenSuccessfully() {
        // Given
        String token = jwtService.generateToken(testUser);
        
        // When
        var expiration = jwtService.extractExpiration(token);
        
        // Then
        assertThat(expiration).isNotNull();
        assertThat(expiration.getTime()).isGreaterThan(System.currentTimeMillis());
    }
    
    @Test
    @DisplayName("Should validate token successfully")
    void shouldValidateTokenSuccessfully() {
        // Given
        String token = jwtService.generateToken(testUser);
        
        // When
        boolean isValid = jwtService.validateToken(token, testUser);
        
        // Then
        assertThat(isValid).isTrue();
    }
    
    @Test
    @DisplayName("Should return false for invalid token")
    void shouldReturnFalseForInvalidToken() {
        // Given
        String invalidToken = "invalid.token.here";
        
        // When
        boolean isValid = jwtService.validateToken(invalidToken, testUser);
        
        // Then
        assertThat(isValid).isFalse();
    }
    
    @Test
    @DisplayName("Should return false for token with wrong username")
    void shouldReturnFalseForTokenWithWrongUsername() {
        // Given
        User otherUser = createUser(2L, "otheruser", "other@example.com");
        String token = jwtService.generateToken(testUser);
        
        // When
        boolean isValid = jwtService.validateToken(token, otherUser);
        
        // Then
        assertThat(isValid).isFalse();
    }
    
    @Test
    @DisplayName("Should return false for expired token")
    void shouldReturnFalseForExpiredToken() {
        // Given
        // Set a very short expiration time
        ReflectionTestUtils.setField(jwtService, "expiration", 1L);
        String token = jwtService.generateToken(testUser);
        
        // Wait for token to expire
        try {
            Thread.sleep(10);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        
        // When
        boolean isValid = jwtService.validateToken(token, testUser);
        
        // Then
        assertThat(isValid).isFalse();
    }
    
    @Test
    @DisplayName("Should check if token can be refreshed successfully")
    void shouldCheckIfTokenCanBeRefreshedSuccessfully() {
        // Given
        String token = jwtService.generateToken(testUser);
        
        // When
        boolean canBeRefreshed = jwtService.canTokenBeRefreshed(token);
        
        // Then
        assertThat(canBeRefreshed).isTrue();
    }
    
    @Test
    @DisplayName("Should return false for expired token refresh check")
    void shouldReturnFalseForExpiredTokenRefreshCheck() {
        // Given
        // Set a very short expiration time
        ReflectionTestUtils.setField(jwtService, "expiration", 1L);
        String token = jwtService.generateToken(testUser);
        
        // Wait for token to expire
        try {
            Thread.sleep(10);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        
        // When
        boolean canBeRefreshed = jwtService.canTokenBeRefreshed(token);
        
        // Then
        assertThat(canBeRefreshed).isFalse();
    }
    
    @Test
    @DisplayName("Should return false for invalid token refresh check")
    void shouldReturnFalseForInvalidTokenRefreshCheck() {
        // Given
        String invalidToken = "invalid.token.here";
        
        // When
        boolean canBeRefreshed = jwtService.canTokenBeRefreshed(invalidToken);
        
        // Then
        assertThat(canBeRefreshed).isFalse();
    }
    
    @Test
    @DisplayName("Should extract claim from token successfully")
    void shouldExtractClaimFromTokenSuccessfully() {
        // Given
        String token = jwtService.generateToken(testUser);
        
        // When
        String username = jwtService.extractClaim(token, claims -> claims.getSubject());
        
        // Then
        assertThat(username).isEqualTo("testuser");
    }
    
    @Test
    @DisplayName("Should handle null token gracefully")
    void shouldHandleNullTokenGracefully() {
        // When & Then
        assertThatThrownBy(() -> jwtService.extractUsername(null))
                .isInstanceOf(Exception.class);
    }
    
    @Test
    @DisplayName("Should handle empty token gracefully")
    void shouldHandleEmptyTokenGracefully() {
        // When & Then
        assertThatThrownBy(() -> jwtService.extractUsername(""))
                .isInstanceOf(Exception.class);
    }
}
