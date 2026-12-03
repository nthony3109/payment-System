package com.payement.wallet.security;

import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.NonNull;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@RequiredArgsConstructor
@Configuration
public class JwtFilter extends OncePerRequestFilter {

    //this class contains the methods that
//    extract the token from the header,
//    validate the token, if it is tempered with,
//    checks the expiry datetime,
//    extract email or username from the payload
//    load user from db
//            set user in securityContext
//            then finally the request reaches the controller

    private final JwtService jwtService;
    private  final CustomerDetailsService customerDetailsService;
    @Override
    protected void doFilterInternal(@NonNull HttpServletRequest req, @NonNull HttpServletResponse res, @NonNull FilterChain filterChain) throws ServletException, IOException {
        String authHeader = req.getHeader("Bearer ");

        //this method allow unprotected endpoints to be accessible but filter chain will block any trying to access protected endpoint without token
        if(authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(req,res);
            return;
        }

        // extracting the actual token from the header
        String token = authHeader.substring(7);

        try {


        //to extract the username used for token generation
        String phoneNumber = jwtService.extractUsername(token);

        // to load the owner of the token/phoneNumber/request from the Db
        UserDetails userDetails = customerDetailsService.loadUserByUsername(phoneNumber);

        // to authenticate the user if the phoneNumber on the token matches phoneNumber of user loaded from Db
        if (jwtService.isTokenValid(token,userDetails)) {
            UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
                    userDetails, null, userDetails.getAuthorities()
            );

            //loading the authenticated user to context holder for request processing usage
            SecurityContextHolder.getContext().setAuthentication(authentication);
        } }
        catch (JwtException | IllegalArgumentException e) {
            SecurityContextHolder.clearContext();
            res.sendError(HttpServletResponse.SC_UNAUTHORIZED, "invalid or expired jwt");
            return;
        }
        catch (UsernameNotFoundException e) {
            SecurityContextHolder.clearContext();
            res.sendError(HttpServletResponse.SC_NOT_FOUND, "user not found");
            return;
        }
        filterChain.doFilter(req,res);
    }

}
