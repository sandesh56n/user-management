package com.example.JwtTokenGentration.config;

import com.example.JwtTokenGentration.security.CustomUserDetailsService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;


@Component
public class JwtAuthFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;
    private final CustomUserDetailsService userDetailsService;

    public JwtAuthFilter(JwtUtil jwtUtil, CustomUserDetailsService userDetailsService) {
        this.jwtUtil = jwtUtil;
        this.userDetailsService = userDetailsService;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        String authHeader = request.getHeader("Authorization");
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        String token = authHeader.substring(7); // remove "Bearer "
        String username = jwtUtil.extractUsername(token);

        if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {
            UserDetails userDetails = userDetailsService.loadUserByUsername(username);

            if (jwtUtil.isTokenValid(token, userDetails)) {
                UsernamePasswordAuthenticationToken authToken =
                        new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());

                authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                SecurityContextHolder.getContext().setAuthentication(authToken);
            }
        }

        filterChain.doFilter(request, response);
    }

}



//
//// Simplified internal logic of OncePerRequestFilter's doFilter method
//public abstract class OncePerRequestFilter implements Filter {
//
//    // ... (other methods) ...
//
//    @Override
//    public final void doFilter(ServletRequest request, ServletResponse response, FilterChain filterChain)
//            throws ServletException, IOException {
//
//        // Check if this filter has already processed this request (using a request attribute)
//        if (request.getAttribute(this.getAlreadyFilteredAttributeName()) != null) {
//            // If already processed, just pass to the next filter in the chain.
//            filterChain.doFilter(request, response);
//            return;
//        }
//
//        // Mark that this filter is now processing this request.
//        request.setAttribute(this.getAlreadyFilteredAttributeName(), Boolean.TRUE);
//
//        try {
//            // Call the actual logic that YOU implement in your custom filter.
//            doFilterInternal((HttpServletRequest) request, (HttpServletResponse) response, filterChain);
//        } finally {
//            // Ensure the attribute is cleaned up after processing.
//            request.removeAttribute(this.getAlreadyFilteredAttributeName());
//        }
//    }
//
//    // This is the method YOU override in your custom filter.
//    protected abstract void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
//                                             FilterChain filterChain) throws ServletException, IOException;
//}