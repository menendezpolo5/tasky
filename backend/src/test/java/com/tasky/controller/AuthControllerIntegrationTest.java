package com.tasky.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.tasky.dto.UserLoginDto;
import com.tasky.dto.UserRegistrationDto;
import com.tasky.entity.User;
import com.tasky.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureWebMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import static com.tasky.TestDataFactory.*;
import static org.assertj.core.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Integration tests for AuthController with real database
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureWebMvc
@ActiveProfiles("test")
@Transactional
@DisplayName("AuthController Integration Tests")
class AuthControllerIntegrationTest {
    
    @Autowired
    private MockMvc mockMvc;
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    @Autowired
    private ObjectMapper objectMapper;
    
    private User testUser;
    private UserRegistrationDto testRegistrationDto;
    private UserLoginDto testLoginDto;
    
    @BeforeEach
    void setUp() {
        // Clear database before each test
        userRepository.deleteAll();
        
        testUser = createUser();
        testUser.setPassword(passwordEncoder.encode("password123"));
        testUser = userRepository.save(testUser);
        
        testRegistrationDto = createUserRegistrationDto();
        testLoginDto = createUserLoginDto();
    }
    
    @Test
    @DisplayName("Should register new user successfully")
    void shouldRegisterNewUserSuccessfully() throws Exception {
        // Given
        UserRegistrationDto newUserDto = createUserRegistrationDto("newuser", "newuser@example.com", "password123");
        
        // When & Then
        mockMvc.perform(post("/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(newUserDto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.message").value("User registered successfully"))
                .andExpect(jsonPath("$.username").value("newuser"))
                .andExpect(jsonPath("$.email").value("newuser@example.com"));
        
        // Verify user was saved to database
        assertThat(userRepository.findByUsername("newuser")).isPresent();
        assertThat(userRepository.findByEmail("newuser@example.com")).isPresent();
    }
    
    @Test
    @DisplayName("Should return bad request when registering duplicate username")
    void shouldReturnBadRequestWhenRegisteringDuplicateUsername() throws Exception {
        // Given
        UserRegistrationDto duplicateDto = createUserRegistrationDto("testuser", "different@example.com", "password123");
        
        // When & Then
        mockMvc.perform(post("/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(duplicateDto)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Username is already taken!"));
        
        // Verify no new user was created
        assertThat(userRepository.findAll()).hasSize(1);
    }
    
    @Test
    @DisplayName("Should return bad request when registering duplicate email")
    void shouldReturnBadRequestWhenRegisteringDuplicateEmail() throws Exception {
        // Given
        UserRegistrationDto duplicateDto = createUserRegistrationDto("differentuser", "test@example.com", "password123");
        
        // When & Then
        mockMvc.perform(post("/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(duplicateDto)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Email is already in use!"));
        
        // Verify no new user was created
        assertThat(userRepository.findAll()).hasSize(1);
    }
    
    @Test
    @DisplayName("Should login user successfully with username")
    void shouldLoginUserSuccessfullyWithUsername() throws Exception {
        // When & Then
        mockMvc.perform(post("/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(testLoginDto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").exists())
                .andExpect(jsonPath("$.type").value("Bearer"))
                .andExpect(jsonPath("$.id").value(testUser.getId()))
                .andExpect(jsonPath("$.username").value("testuser"))
                .andExpect(jsonPath("$.email").value("test@example.com"));
    }
    
    @Test
    @DisplayName("Should login user successfully with email")
    void shouldLoginUserSuccessfullyWithEmail() throws Exception {
        // Given
        UserLoginDto emailLoginDto = createUserLoginDto("test@example.com", "password123");
        
        // When & Then
        mockMvc.perform(post("/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(emailLoginDto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").exists())
                .andExpect(jsonPath("$.type").value("Bearer"))
                .andExpect(jsonPath("$.id").value(testUser.getId()))
                .andExpect(jsonPath("$.username").value("testuser"))
                .andExpect(jsonPath("$.email").value("test@example.com"));
    }
    
    @Test
    @DisplayName("Should return unauthorized for invalid username")
    void shouldReturnUnauthorizedForInvalidUsername() throws Exception {
        // Given
        UserLoginDto invalidLoginDto = createUserLoginDto("nonexistent", "password123");
        
        // When & Then
        mockMvc.perform(post("/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(invalidLoginDto)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error").value("Invalid username/email or password"));
    }
    
    @Test
    @DisplayName("Should return unauthorized for invalid password")
    void shouldReturnUnauthorizedForInvalidPassword() throws Exception {
        // Given
        UserLoginDto invalidLoginDto = createUserLoginDto("testuser", "wrongpassword");
        
        // When & Then
        mockMvc.perform(post("/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(invalidLoginDto)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error").value("Invalid username/email or password"));
    }
    
    @Test
    @DisplayName("Should validate token successfully")
    void shouldValidateTokenSuccessfully() throws Exception {
        // Given
        MvcResult loginResult = mockMvc.perform(post("/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(testLoginDto)))
                .andExpect(status().isOk())
                .andReturn();
        
        String response = loginResult.getResponse().getContentAsString();
        String token = objectMapper.readTree(response).get("token").asText();
        
        // When & Then
        mockMvc.perform(post("/auth/validate")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"token\":\"" + token + "\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.valid").value(true))
                .andExpect(jsonPath("$.username").value("testuser"))
                .andExpect(jsonPath("$.email").value("test@example.com"))
                .andExpect(jsonPath("$.userId").value(testUser.getId()));
    }
    
    @Test
    @DisplayName("Should return invalid for invalid token")
    void shouldReturnInvalidForInvalidToken() throws Exception {
        // When & Then
        mockMvc.perform(post("/auth/validate")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"token\":\"invalid-token\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.valid").value(false))
                .andExpect(jsonPath("$.error").value("Invalid token"));
    }
    
    @Test
    @DisplayName("Should return bad request when token is missing")
    void shouldReturnBadRequestWhenTokenIsMissing() throws Exception {
        // When & Then
        mockMvc.perform(post("/auth/validate")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"token\":\"\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Token is required"));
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
        
        // Verify no user was created
        assertThat(userRepository.findAll()).hasSize(1);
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
    }
    
    @Test
    @DisplayName("Should handle concurrent user registration")
    void shouldHandleConcurrentUserRegistration() throws Exception {
        // Given
        UserRegistrationDto user1Dto = createUserRegistrationDto("user1", "user1@example.com", "password123");
        UserRegistrationDto user2Dto = createUserRegistrationDto("user2", "user2@example.com", "password123");
        
        // When & Then - Both should succeed
        mockMvc.perform(post("/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(user1Dto)))
                .andExpect(status().isCreated());
        
        mockMvc.perform(post("/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(user2Dto)))
                .andExpect(status().isCreated());
        
        // Verify both users were created
        assertThat(userRepository.findAll()).hasSize(3); // 1 existing + 2 new
        assertThat(userRepository.findByUsername("user1")).isPresent();
        assertThat(userRepository.findByUsername("user2")).isPresent();
    }
    
    @Test
    @DisplayName("Should handle password encoding correctly")
    void shouldHandlePasswordEncodingCorrectly() throws Exception {
        // Given
        UserRegistrationDto newUserDto = createUserRegistrationDto("encodeduser", "encoded@example.com", "password123");
        
        // When
        mockMvc.perform(post("/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(newUserDto)))
                .andExpect(status().isCreated());
        
        // Then
        User savedUser = userRepository.findByUsername("encodeduser").orElseThrow();
        assertThat(savedUser.getPassword()).isNotEqualTo("password123");
        assertThat(passwordEncoder.matches("password123", savedUser.getPassword())).isTrue();
    }
}
