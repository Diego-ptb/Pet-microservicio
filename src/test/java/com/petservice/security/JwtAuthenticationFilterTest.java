package com.petservice.security;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.util.ReflectionTestUtils;

import javax.crypto.SecretKey;
import java.io.IOException;
import java.util.Date;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class JwtAuthenticationFilterTest {

    @Mock
    private HttpServletRequest request;

    @Mock
    private HttpServletResponse response;

    @Mock
    private FilterChain filterChain;

    @InjectMocks
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    private static final String JWT_SECRET = "thisisamuchmorecomplexsecretkeyfor256bitencryptionrequirement";
    private static final String USER_ID = "550e8400-e29b-41d4-a716-446655440000";

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(jwtAuthenticationFilter, "jwtSecret", JWT_SECRET);
        SecurityContextHolder.clearContext();
    }

    // --- Valid Token Tests ---

    @Test
    void doFilterInternal_validToken_setsAuthenticationInContext() throws ServletException, IOException {
        String validToken = generateValidToken(USER_ID);
        String authHeader = "Bearer " + validToken;

        when(request.getHeader("Authorization")).thenReturn(authHeader);
        doNothing().when(filterChain).doFilter(request, response);

        jwtAuthenticationFilter.doFilterInternal(request, response, filterChain);

        assertThat(SecurityContextHolder.getContext().getAuthentication()).isNotNull();
        assertThat(SecurityContextHolder.getContext().getAuthentication().getPrincipal()).isEqualTo(USER_ID);
        verify(filterChain).doFilter(request, response);
    }

    @Test
    void doFilterInternal_validToken_withDetails_setsDetails() throws ServletException, IOException {
        String validToken = generateValidToken(USER_ID);
        String authHeader = "Bearer " + validToken;

        when(request.getHeader("Authorization")).thenReturn(authHeader);
        doNothing().when(filterChain).doFilter(request, response);

        jwtAuthenticationFilter.doFilterInternal(request, response, filterChain);

        assertThat(SecurityContextHolder.getContext().getAuthentication().getDetails()).isNotNull();
    }

    // --- Missing Authorization Header Tests ---

    @Test
    void doFilterInternal_noAuthorizationHeader_skipAuthentication() throws ServletException, IOException {
        when(request.getHeader("Authorization")).thenReturn(null);
        doNothing().when(filterChain).doFilter(request, response);

        jwtAuthenticationFilter.doFilterInternal(request, response, filterChain);

        assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();
        verify(filterChain).doFilter(request, response);
    }

    @Test
    void doFilterInternal_emptyAuthorizationHeader_skipAuthentication() throws ServletException, IOException {
        when(request.getHeader("Authorization")).thenReturn("");
        doNothing().when(filterChain).doFilter(request, response);

        jwtAuthenticationFilter.doFilterInternal(request, response, filterChain);

        assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();
        verify(filterChain).doFilter(request, response);
    }

    // --- Incorrect Bearer Format Tests ---

    @Test
    void doFilterInternal_bearerPrefixMissing_skipAuthentication() throws ServletException, IOException {
        String token = generateValidToken(USER_ID);
        when(request.getHeader("Authorization")).thenReturn("Token " + token);
        doNothing().when(filterChain).doFilter(request, response);

        jwtAuthenticationFilter.doFilterInternal(request, response, filterChain);

        assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();
        verify(filterChain).doFilter(request, response);
    }

    @Test
    void doFilterInternal_basicAuthFormat_skipAuthentication() throws ServletException, IOException {
        when(request.getHeader("Authorization")).thenReturn("Basic dXNlcjpwYXNz");
        doNothing().when(filterChain).doFilter(request, response);

        jwtAuthenticationFilter.doFilterInternal(request, response, filterChain);

        assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();
        verify(filterChain).doFilter(request, response);
    }

    // --- Expired Token Tests ---

    @Test
    void doFilterInternal_expiredToken_skipAuthentication() throws ServletException, IOException {
        String expiredToken = generateExpiredToken(USER_ID);
        String authHeader = "Bearer " + expiredToken;

        when(request.getHeader("Authorization")).thenReturn(authHeader);
        doNothing().when(filterChain).doFilter(request, response);

        jwtAuthenticationFilter.doFilterInternal(request, response, filterChain);

        assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();
        verify(filterChain).doFilter(request, response);
    }

    // --- Invalid Token Format Tests ---

    @Test
    void doFilterInternal_malformedToken_skipAuthentication() throws ServletException, IOException {
        when(request.getHeader("Authorization")).thenReturn("Bearer invalid.token.format");
        doNothing().when(filterChain).doFilter(request, response);

        jwtAuthenticationFilter.doFilterInternal(request, response, filterChain);

        assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();
        verify(filterChain).doFilter(request, response);
    }

    @Test
    void doFilterInternal_signedWithWrongKey_skipAuthentication() throws ServletException, IOException {
        String wrongKeyToken = generateTokenWithWrongKey(USER_ID);
        String authHeader = "Bearer " + wrongKeyToken;

        when(request.getHeader("Authorization")).thenReturn(authHeader);
        doNothing().when(filterChain).doFilter(request, response);

        jwtAuthenticationFilter.doFilterInternal(request, response, filterChain);

        assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();
        verify(filterChain).doFilter(request, response);
    }

    @Test
    void doFilterInternal_emptyToken_skipAuthentication() throws ServletException, IOException {
        when(request.getHeader("Authorization")).thenReturn("Bearer ");
        doNothing().when(filterChain).doFilter(request, response);

        jwtAuthenticationFilter.doFilterInternal(request, response, filterChain);

        assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();
        verify(filterChain).doFilter(request, response);
    }

    // --- Helper Methods ---

    private String generateValidToken(String userId) {
        SecretKey key = Keys.hmacShaKeyFor(JWT_SECRET.getBytes());
        return Jwts.builder()
                .setSubject(userId)
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + 3600000)) // 1 hour
                .signWith(key)
                .compact();
    }

    private String generateExpiredToken(String userId) {
        SecretKey key = Keys.hmacShaKeyFor(JWT_SECRET.getBytes());
        return Jwts.builder()
                .setSubject(userId)
                .setIssuedAt(new Date(System.currentTimeMillis() - 7200000)) // 2 hours ago
                .setExpiration(new Date(System.currentTimeMillis() - 3600000)) // 1 hour ago
                .signWith(key)
                .compact();
    }

    private String generateTokenWithWrongKey(String userId) {
        String wrongKey = "differentkeyfortestingwrongsignatureverificationpurpose";
        SecretKey key = Keys.hmacShaKeyFor(wrongKey.getBytes());
        return Jwts.builder()
                .setSubject(userId)
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + 3600000))
                .signWith(key)
                .compact();
    }
}
