package com.digital.library.filter;

import com.digital.library.service.impl.CustomUserDetailsService;
import com.digital.library.service.impl.JwtService;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private  final JwtService jwtService;

    private final CustomUserDetailsService userDetailsService;


    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {

        //Step 1: Read Authorization header
        String authorizationHeader = request.getHeader("Authorization");

        //Step 2: Check Bearer token
        if(authorizationHeader == null
        || !authorizationHeader.startsWith("Bearer")){

            filterChain.doFilter(request, response);
            return;
        }

        //Step 3: Extract token
        String token = authorizationHeader.substring(7);

        try {

            //Step 4: Extract email from token
            String email = jwtService.extractUsername(token);

            //Step 5: Check authentication is not already set
            if(email != null
            && SecurityContextHolder.getContext()
                    .getAuthentication() == null) {

                //Step 6: Load user from database
                UserDetails userDetails =
                        userDetailsService.loadUserByUsername(email);

                //Step 7: Validate JWT token
                if(jwtService.isTokenValid(token, userDetails)) {

                    //Step 8: Create authentication object
                    UsernamePasswordAuthenticationToken authentication =
                            new UsernamePasswordAuthenticationToken(
                                    userDetails,
                                    null,
                                    userDetails.getAuthorities()
                            );

                    //Step : 9 Add request details
                    authentication.setDetails(
                            new WebAuthenticationDetailsSource()
                                    .buildDetails(request)
                    );

                    //Step 10: Set authentication user in SecurityContext
                    SecurityContextHolder.getContext()
                            .setAuthentication(authentication);
                }

            }
        } catch (JwtException | IllegalArgumentException
        | UsernameNotFoundException exception) {
            //Invalid token user not found
            //Request continues without authentication
        }

        //Step 11 : Continue the filter chain
        filterChain.doFilter(request, response);

    }
}
