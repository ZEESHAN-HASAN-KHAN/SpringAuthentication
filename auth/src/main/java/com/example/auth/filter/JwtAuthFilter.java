package com.example.auth.filter;

import com.example.auth.utility.JwtUtils;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Collections;

@Component
public class JwtAuthFilter extends OncePerRequestFilter {
    @Autowired
    private JwtUtils jwtUtils;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        String authHeader = request.getHeader("Authorization");
        String token = null;

        if (authHeader != null && authHeader.startsWith("Bearer")) {
            token = authHeader.substring(7);
            if (jwtUtils.validate(token) && SecurityContextHolder.getContext().getAuthentication() == null) {

                // 4. Extract username/claims from token to build the context
                String username = jwtUtils.getUsernameFromToken(token);

                // 5. Create the Authenticated Token Object
                // Arguments: (Principal/Username, Credentials, Authorities/Roles)
                UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
                        username,
                        null,
                        Collections.emptyList() // Pass user roles/authorities here if you have them
                );

                // 6. Build and link browser/network request details to the authentication token
                authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

                // 7. CRITICAL: Store the authenticated token inside the SecurityContext
                SecurityContextHolder.getContext().setAuthentication(authToken);
            }

        }

        filterChain.doFilter(request, response);
    }
}
