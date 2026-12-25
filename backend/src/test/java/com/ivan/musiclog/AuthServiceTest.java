package com.ivan.musiclog;

import com.ivan.musiclog.dto.AuthResponse;
import com.ivan.musiclog.dto.ChangePasswordRequest;
import com.ivan.musiclog.dto.LoginRequest;
import com.ivan.musiclog.dto.RegisterRequest;
import com.ivan.musiclog.entity.User;
import com.ivan.musiclog.repository.AlbumListenRepository;
import com.ivan.musiclog.repository.AlbumReviewRepository;
import com.ivan.musiclog.repository.UserRepository;
import com.ivan.musiclog.service.AuthService;
import com.ivan.musiclog.service.JwtService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private JwtService jwtService;

    @Mock
    private AlbumReviewRepository albumReviewRepository;

    @Mock
    private AlbumListenRepository albumListenRepository;

    @InjectMocks
    private AuthService authService;

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    private UserDetails userDetails(String username) {
        return org.springframework.security.core.userdetails.User
                .withUsername(username)
                .password("encodedPassword123")
                .authorities("USER")
                .build();
    }

    @Test
    void registerShouldCreateUserAndReturnTokenWhenDataIsValid() {

        RegisterRequest request = new RegisterRequest("ivan", "ivan123@gmail.com", "admin123");

        when(userRepository.findByUsername(request.getUsername())).thenReturn(Optional.empty());
        when(userRepository.findByEmail(request.getEmail())).thenReturn(Optional.empty());
        when(passwordEncoder.encode(request.getPassword())).thenReturn("encodedPassword123");

        User savedUserMock = new User();
        savedUserMock.setId(1L);
        savedUserMock.setUsername("ivan");
        savedUserMock.setEmail("ivan123@gmail.com");
        savedUserMock.setPassword("encodedPassword123");

        when(userRepository.save(any(User.class))).thenReturn(savedUserMock);
        when(jwtService.generateToken(any(UserDetails.class))).thenReturn("jwt-token");

        AuthResponse response = authService.register(request);

        assertNotNull(response);
        assertEquals("jwt-token", response.getToken());
        assertNotNull(response.getUser());
        assertEquals(1L, response.getUser().getId());
        assertEquals("ivan", response.getUser().getUsername());
        assertEquals("ivan123@gmail.com", response.getUser().getEmail());

        ArgumentCaptor<User> userArgumentCaptor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(userArgumentCaptor.capture());

        User savedUser = userArgumentCaptor.getValue();
        assertEquals("ivan", savedUser.getUsername());
        assertEquals("ivan123@gmail.com", savedUser.getEmail());
        assertEquals("encodedPassword123", savedUser.getPassword());
        assertNotEquals("admin123", savedUser.getPassword());

        verify(passwordEncoder).encode("admin123");
        verify(jwtService).generateToken(any(UserDetails.class));
    }

    @Test
    void registerShouldThrowExceptionWhenUsernameAlreadyExists() {

        RegisterRequest request = new RegisterRequest("ivan", "ivan123@gmail.com", "admin123");

        when(userRepository.findByUsername("ivan")).thenReturn(Optional.of(new User()));

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> authService.register(request)
        );

        assertEquals("Username already exists", exception.getMessage());

        verify(userRepository, never()).findByEmail(any());
        verify(userRepository, never()).save(any(User.class));
        verifyNoInteractions(passwordEncoder);
    }

    @Test
    void registerShouldThrowExceptionWhenEmailAlreadyExists() {

        RegisterRequest request = new RegisterRequest("ivan", "ivan123@gmail.com", "admin123");

        when(userRepository.findByUsername("ivan")).thenReturn(Optional.empty());
        when(userRepository.findByEmail("ivan123@gmail.com")).thenReturn(Optional.of(new User()));

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> authService.register(request)
        );

        assertEquals("Email already exists", exception.getMessage());

        verify(userRepository, never()).save(any(User.class));
        verifyNoInteractions(passwordEncoder);
    }

    @Test
    void loginShouldReturnTokenAndUserWhenAuthenticationSucceeds() {

        UserDetails userDetails = userDetails("ivan");
        Authentication authentication =
                new UsernamePasswordAuthenticationToken(
                        userDetails, null, userDetails.getAuthorities()
                );

        User user = new User();
        user.setId(1L);
        user.setUsername("ivan");
        user.setEmail("ivan123@gmail.com");

        when(authenticationManager.authenticate(any(Authentication.class)))
                .thenReturn(authentication);
        when(jwtService.generateToken(userDetails)).thenReturn("jwt-token");
        when(userRepository.findByUsername("ivan")).thenReturn(Optional.of(user));

        AuthResponse response = authService.login(new LoginRequest("ivan", "admin123"));

        assertNotNull(response);
        assertEquals("jwt-token", response.getToken());
        assertNotNull(response.getUser());
        assertEquals(1L, response.getUser().getId());
        assertEquals("ivan", response.getUser().getUsername());
        assertEquals("ivan123@gmail.com", response.getUser().getEmail());

        ArgumentCaptor<Authentication> authenticationCaptor =
                ArgumentCaptor.forClass(Authentication.class);
        verify(authenticationManager).authenticate(authenticationCaptor.capture());

        assertEquals("ivan", authenticationCaptor.getValue().getPrincipal());
        assertEquals("admin123", authenticationCaptor.getValue().getCredentials());

        verify(jwtService).generateToken(userDetails);
    }

    @Test
    void loginShouldPropagateExceptionWhenBadCredentials() {

        when(authenticationManager.authenticate(any(Authentication.class)))
                .thenThrow(new BadCredentialsException("Bad credentials"));

        BadCredentialsException exception = assertThrows(
                BadCredentialsException.class,
                () -> authService.login(new LoginRequest("ivan", "wrong-password"))
        );

        assertEquals("Bad credentials", exception.getMessage());

        verifyNoInteractions(jwtService);
    }

    @Test
    void deleteCurrentUserDeletesReviewsListensAndUser() {
        User user = new User();
        user.setId(1L);
        user.setUsername("ivan");
        user.setEmail("ivan@example.com");

        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken("ivan", null)
        );

        when(userRepository.findByUsername("ivan"))
                .thenReturn(Optional.of(user));

        authService.deleteCurrentUser();

        verify(albumReviewRepository).deleteByUserId(1L);
        verify(albumListenRepository).deleteByUserId(1L);
        verify(userRepository).delete(user);
    }

    @Test
    void deleteCurrentUserFailsWhenUserDoesNotExist() {
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken("fantasma", null)
        );

        when(userRepository.findByUsername("fantasma")).thenReturn(Optional.empty());

        assertThrows(UsernameNotFoundException.class, () -> authService.deleteCurrentUser());

        verifyNoInteractions(albumReviewRepository, albumListenRepository);
        verify(userRepository, never()).delete(any());
    }

    @Test
    void changePasswordEncodesAndSavesNewPassword() {
        User user = new User();
        user.setId(1L);
        user.setUsername("ivan");
        user.setPassword("oldHash");

        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken("ivan", null)
        );

        ChangePasswordRequest request = new ChangePasswordRequest("oldPass", "newPassword123");

        when(userRepository.findByUsername("ivan")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("oldPass", "oldHash")).thenReturn(true);
        when(passwordEncoder.encode("newPassword123")).thenReturn("newHash");

        authService.changeCurrentPassword(request);

        assertEquals("newHash", user.getPassword());
        verify(userRepository).save(user);
    }

    @Test
    void changePasswordRejectsWrongCurrentPassword() {
        User user = new User();
        user.setId(1L);
        user.setUsername("ivan");
        user.setPassword("oldHash");

        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken("ivan", null)
        );

        ChangePasswordRequest request = new ChangePasswordRequest("wrongPass", "newPassword123");

        when(userRepository.findByUsername("ivan")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("wrongPass", "oldHash")).thenReturn(false);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> authService.changeCurrentPassword(request)
        );

        assertEquals(400, exception.getStatusCode().value());
        assertEquals("oldHash", user.getPassword());
        verify(passwordEncoder, never()).encode(any());
        verify(userRepository, never()).save(any());
    }

    @Test
    void changePasswordFailsWhenUserDoesNotExist() {
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken("fantasma", null)
        );

        when(userRepository.findByUsername("fantasma")).thenReturn(Optional.empty());

        ChangePasswordRequest request = new ChangePasswordRequest("oldPass", "newPassword123");

        assertThrows(
                UsernameNotFoundException.class,
                () -> authService.changeCurrentPassword(request)
        );

        verifyNoInteractions(passwordEncoder);
        verify(userRepository, never()).save(any());
    }
}
