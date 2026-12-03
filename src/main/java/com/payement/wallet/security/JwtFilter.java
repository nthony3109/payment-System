package com.payement.wallet.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.NonNull;
import org.springframework.context.annotation.Configuration;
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

    @Override
    protected void doFilterInternal(@NonNull HttpServletRequest req, @NonNull HttpServletResponse res, @NonNull FilterChain filterChain) throws ServletException, IOException {
        String authHeader = req.getHeader("Bearer ");

        //this method allow unprotected endpoints to be accessible but filter chain will block any trying to access protected endpoint without token
        if(authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(req,res);
            return;
        }


        filterChain.doFilter(req,res);
    }

}
