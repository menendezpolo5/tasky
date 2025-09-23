package com.tasky.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.tasky.dto.JwtResponseDto;
import com.tasky.dto.UserLoginDto;
import com.tasky.dto.UserRegistrationDto;
import com.tasky.entity.User;
import com.tasky.service.JwtService;
import com.tasky.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.web.servlet.MockMvc;

import java.util.HashMap;
import java.util.Map;

import static com.tasky.TestDataFactory.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Unit tests for AuthController
 */
@WebMvcTest(AuthController.class)
@DisplayName("AuthController Tests")
class AuthControllerTest {
    
    @Autowired
    private MockMvc mockMvc;
    
    @MockBean
    private AuthenticationManager authenticationManager;
    
    @MockBean
    private UserService userService;
    
    @MockBean
    private JwtService jwtService;
    
    @Autowired
    private ObjectMapper objectMapper;
    
    private User testUser;
    private UserRegistrationDto testRegistrationDto;
    private UserLoginDto testLoginDto;
    
    @BeforeEach
    void setUp() {
        testUser = createUser();
        testRegistrationDto = createUserRegistrationDto();
        testLoginDto = createUserLoginDto();
    }
    
    @Test
    @DisplayName("Should register user successfully")
    void shouldRegisterUserSuccessfully() throws Exception {
        // Given
        when(userService.registerUser(any(UserRegistrationDto.class))).thenReturn(testUser);
        
        // When & Then
        mockMvc.perform(post("/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(testRegistrationDto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.message").value("User registered successfully"))
                .andExpect(jsonPath("$.userId").value(1))
                .andExpect(jsonPath("$.username").value("testuser"))
                .andExpect(jsonPath("$.email").value("test@example.com"));
        
        verify(userService).registerUser(any(UserRegistrationDto.class));
    }
    
    @Test
    @DisplayName("Should return bad request when username already exists")
    void shouldReturnBadRequestWhenUsernameAlreadyExists() throws Exception {
        // Given
        when(userService.registerUser(any(UserRegistrationDto.class)))
                .thenThrow(new IllegalArgumentException("Username is already taken!"));
        
        // When & Then
        mockMvc.perform(post("/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(testRegistrationDto)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Username is already taken!"));
        
        verify(userService).registerUser(any(UserRegistrationDto.class));
    }
    
    @Test
    @DisplayName("Should return bad request when email already exists")
    void shouldReturnBadRequestWhenEmailAlreadyExists() throws Exception {
        // Given
        when(userService.registerUser(any(UserRegistrationDto.class)))
                .thenThrow(new IllegalArgumentException("Email is already in use!"));
        
        // When & Then
        mockMvc.perform(post("/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(testRegistrationDto)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Email is already in use!"));
        
        verify(userService).registerUser(any(UserRegistrationDto.class));
    }
    
    @Test
    @DisplayName("Should return internal server error for unexpected exception")
    void shouldReturnInternalServerErrorForUnexpectedException() throws Exception {
        // Given
        when(userService.registerUser(any(UserRegistrationDto.class)))
                .thenThrow(new RuntimeException("Database connection failed"));
        
        // When & Then
        mockMvc.perform(post("/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(testRegistrationDto)))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.error").value("An unexpected error occurred during registration"));
        
        verify(userService).registerUser(any(UserRegistrationDto.class));
    }
    
    @Test
    @DisplayName("Should login user successfully")
    void shouldLoginUserSuccessfully() throws Exception {
        // Given
        Authentication authentication = mock(Authentication.class);
        when(authentication.getPrincipal()).thenReturn(testUser);
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenReturn(authentication);
        when(jwtService.generateToken(any(User.class))).thenReturn("test-jwt-token");
        
        // When & Then
        mockMvc.perform(post("/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(testLoginDto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").value("test-jwt-token"))
                .andExpect(jsonPath("$.type").value("Bearer"))
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.username").value("testuser"))
                .andExpect(jsonPath("$.email").value("test@example.com"));
        
        verify(authenticationManager).authenticate(any(UsernamePasswordAuthenticationToken.class));
        verify(jwtService).generateToken(any(User.class));
    }
    
    @Test
    @DisplayName("Should return unauthorized for invalid credentials")
    void shouldReturnUnauthorizedForInvalidCredentials() throws Exception {
        // Given
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenThrow(new RuntimeException("Bad credentials"));
        
        // When & Then
        mockMvc.perform(post("/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(testLoginDto)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error").value("Invalid username/email or password"));
        
        verify(authenticationManager).authenticate(any(UsernamePasswordAuthenticationToken.class));
        verify(jwtService, never()).generateToken(any(User.class));
    }
    
    @Test
    @DisplayName("Should validate token successfully")
    void shouldValidateTokenSuccessfully() throws Exception {
        // Given
        Map<String, String> tokenRequest = new HashMap<>();
        tokenRequest.put("token", "valid-jwt-token");
        
        when(jwtService.extractUsername("valid-jwt-token")).thenReturn("testuser");
        when(userService.loadUserByUsername("testuser")).thenReturn(testUser);
        when(jwtService.validateToken("valid-jwt-token", testUser)).thenReturn(true);
        
        // When & Then
        mockMvc.perform(post("/auth/validate")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(tokenRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.valid").value(true))
                .andExpect(jsonPath("$.username").value("testuser"))
                .andExpect(jsonPath("$.email").value("test@example.com"))
                .andExpect(jsonPath("$.userId").value(1));
        
        verify(jwtService).extractUsername("valid-jwt-token");
        verify(userService).loadUserByUsername("testuser");
        verify(jwtService).validateToken("valid-jwt-token", testUser);
    }
    
    @Test
    @DisplayName("Should return invalid for invalid token")
    void shouldReturnInvalidForInvalidToken() throws Exception {
        // Given
        Map<String, String> tokenRequest = new HashMap<>();
        tokenRequest.put("token", "invalid-jwt-token");
        
        when(jwtService.extractUsername("invalid-jwt-token")).thenReturn("testuser");
        when(userService.loadUserByUsername("testuser")).thenReturn(testUser);
        when(jwtService.validateToken("invalid-jwt-token", testUser)).thenReturn(false);
        
        // When & Then
        mockMvc.perform(post("/auth/validate")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(tokenRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.valid").value(false));
        
        verify(jwtService).extractUsername("invalid-jwt-token");
        verify(userService).loadUserByUsername("testuser");
        verify(jwtService).validateToken("invalid-jwt-token", testUser);
    }
    
    @Test
    @DisplayName("Should return bad request when token is missing")
    void shouldReturnBadRequestWhenTokenIsMissing() throws Exception {
        // Given
        Map<String, String> tokenRequest = new HashMap<>();
        tokenRequest.put("token", "");
        
        // When & Then
        mockMvc.perform(post("/auth/validate")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(tokenRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Token is required"));
        
        verify(jwtService, never()).extractUsername(anyString());
    }
    
    @Test
    @DisplayName("Should return invalid for exception during token validation")
    void shouldReturnInvalidForExceptionDuringTokenValidation() throws Exception {
        // Given
        Map<String, String> tokenRequest = new HashMap<>();
        tokenRequest.put("token", "invalid-jwt-token");
        
        when(jwtService.extractUsername("invalid-jwt-token"))
                .thenThrow(new RuntimeException("Invalid token format"));
        
        // When & Then
        mockMvc.perform(post("/auth/validate")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(tokenRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.valid").value(false))
                .andExpect(jsonPath("$.error").value("Invalid token"));
        
        verify(jwtService).extractUsername("invalid-jwt-token");
        verify(userService, never()).loadUserByUsername(anyString());
    }
    
    @Test
    @DisplayName("Should return bad request for invalid registration data")
    void shouldReturnBadRequestForInvalidRegistrationData() throws Exception {
        // Given
        UserRegistrationDto invalidDto = new UserRegistrationDto();
        invalidDto.setUsername(""); // Invalid: empty username
        invalidDto.setEmail("invalid-email"); // Invalid: malformed email
        invalidDto.setPassword("123"); // Invalid: too short password
        
        // When & Then
        mockMvc.perform(post("/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(invalidDto)))
                .andExpect(status().isBadRequest());
        
        verify(userService, never()).registerUser(any(UserRegistrationDto.class));
    }
    
    @Test
    @DisplayName("Should return bad request for invalid login data")
    void shouldReturnBadRequestForInvalidLoginData() throws Exception {
        // Given
        UserLoginDto invalidDto = new UserLoginDto();
        invalidDto.setUsernameOrEmail(""); // Invalid: empty username/email
        invalidDto.setPassword(""); // Invalid: empty password
        
        // When & Then
        mockMvc.perform(post("/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(invalidDto)))
                .andExpect(status().isBadRequest());
        
        verify(authenticationManager, never()).authenticate(any(UsernamePasswordAuthenticationToken.class));
    }
}
