package com.digital.library.service.impl;

import com.digital.library.dto.request.LoginRequestDto;
import com.digital.library.dto.request.RegisterRequestDto;
import com.digital.library.dto.response.AuthResponseDto;
import com.digital.library.entity.User;
import com.digital.library.enums.Role;
import com.digital.library.repository.UserRepository;
import com.digital.library.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;


@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;

    private final PasswordEncoder passwordEncoder;

    private final AuthenticationManager authenticationManager;

    private final CustomUserDetailsService customUserDetailsService;

    private final JwtService jwtService;

    @Value("${app.jwt.expiration-ms}")
    private long expirationMs;

    //User registration
    @Override
    public AuthResponseDto register(RegisterRequestDto request) {

        //Step 1: Normalize email
        String email= request.getEmail().trim().toLowerCase();

        //Step 2: Check duplicate email
        if(userRepository.existsByEmail(email)) {
            throw new IllegalArgumentException("Email is already registered");
        }

        //Step 3: Create User entity
        User user = new User();
        user.setEmail(email);

        //Step 4: Encrypt password using Bcrypt
        user.setPassword(
                passwordEncoder.encode(request.getPassword())
        );

        //Step 5: Assign default role
        user.setRole(Role.STUDENT);

        //Step 6: Enable User
        user.setEnabled(true);

        //Step 7: Save user in MYSQL
        User saveUser = userRepository.save(user);

        //Step 8: Load UserDetails
        UserDetails userDetails =
                customUserDetailsService.loadUserByUsername(
                        saveUser.getEmail()
                );

        //Step 9: Generate JWT token
        String token = jwtService.generateToken(userDetails);

        //Step 10: Return response
        return buildAuthResponse(saveUser, token);
    }


    //User Login
    @Override
    public AuthResponseDto login(LoginRequestDto request) {

        //Step 1: Normalize email
        String email = request.getEmail().trim().toLowerCase();

        //Step 2: Authenticate user credentials
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        email,
                        request.getPassword()
                )
        );

        //Step 3: Fetch user from databse
        User user= userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException(
                        "User not found"
        ));

        //Step 4: Load UserDetails
        UserDetails userDetails =
                customUserDetailsService.loadUserByUsername(email);

        //Step 5: Generate JWT Token
        String token = jwtService.generateToken(userDetails);

        return buildAuthResponse(user, token);
    }

    //Build Authentication response
    private AuthResponseDto buildAuthResponse(
            User user, String token) {
        AuthResponseDto response = new AuthResponseDto();

        response.setAccessToken(token);
        response.setTokenType("Bearer");
        response.setEmail(user.getEmail());
        response.setRole(user.getRole());
        response.setExpiresIn(expirationMs / 1000);
        return response;
    }
}
