package com.example.vros.security.internal;

import com.example.vros.delivery.DeliveryApi;
import com.example.vros.fleet.DriverApi;
import com.example.vros.security.internal.AuthDto.LoginResponse;
import com.example.vros.security.internal.AuthDto.RegisterRequest;
import com.example.vros.security.internal.AuthDto.RegisterResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final DeliveryApi deliveryApi;
    private final DriverApi driverApi;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final RefreshTokenRepository refreshTokenRepository;
    private final UserDetailsService userDetailsService;
    private final long refreshExpirationMs;

    public AuthService(UserRepository userRepository, DeliveryApi deliveryApi,
                       DriverApi driverApi, PasswordEncoder passwordEncoder,
                       JwtService jwtService, RefreshTokenRepository refreshTokenRepository,
                       UserDetailsService userDetailsService,
                       @Value("${jwt.refresh-expiration-ms}") long refreshExpirationMs) {
        this.userRepository = userRepository;
        this.deliveryApi = deliveryApi;
        this.driverApi = driverApi;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.refreshTokenRepository = refreshTokenRepository;
        this.userDetailsService = userDetailsService;
        this.refreshExpirationMs = refreshExpirationMs;
    }

    @Transactional
    public LoginResponse createTokens(UserDetails userDetails) {
        String accessToken = jwtService.generateToken(userDetails);

        AppUser user = userRepository.findByUsername(userDetails.getUsername())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Utilizator inexistent"));
        LocalDateTime expiresAt = LocalDateTime.now().plus(refreshExpirationMs, ChronoUnit.MILLIS);
        RefreshToken refreshToken = new RefreshToken(UUID.randomUUID().toString(), user, expiresAt);
        refreshTokenRepository.save(refreshToken);

        String role = userDetails.getAuthorities().iterator().next().getAuthority();
        return new LoginResponse(accessToken, refreshToken.getToken(), userDetails.getUsername(), role);
    }

    @Transactional
    public LoginResponse refresh(String token) {
        RefreshToken refreshToken = refreshTokenRepository.findByToken(token)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Refresh token invalid"));

        if (refreshToken.getExpiresAt().isBefore(LocalDateTime.now())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Refresh token expirat");
        }

        refreshTokenRepository.delete(refreshToken);

        UserDetails userDetails = userDetailsService.loadUserByUsername(refreshToken.getUser().getUsername());
        return createTokens(userDetails);
    }

    @Transactional
    public void logout(String token) {
        refreshTokenRepository.findByToken(token).ifPresent(refreshTokenRepository::delete);
    }

    @Transactional
    public RegisterResponse register(RegisterRequest request) {
        if (request.role() == Role.ADMIN) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Nu se pot inregistra conturi de ADMIN");
        }
        if (userRepository.existsByUsername(request.username())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Username-ul " + request.username() + " este deja folosit");
        }
        if (request.role() == Role.CUSTOMER && (request.latitude() == null || request.longitude() == null)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Un client trebuie sa aiba latitude si longitude");
        }

        AppUser user = new AppUser(request.username(), passwordEncoder.encode(request.password()), request.role());
        user = userRepository.save(user);

        Long profileId;
        if (request.role() == Role.CUSTOMER) {
            profileId = deliveryApi.createCustomer(request.name(), request.email(), request.phone(),
                    request.address(), request.latitude(), request.longitude(), user.getId());
        } else {
            profileId = driverApi.createDriver(request.name(), request.email(), request.phone(), user.getId());
        }

        return new RegisterResponse(user.getId(), user.getUsername(), user.getRole().name(), profileId);
    }
}