package com.crm.gym.service.impl;

import com.crm.gym.dto.Credentials;
import com.crm.gym.exception.AuthenticationException;
import com.crm.gym.exception.UserBlockedException;
import com.crm.gym.metrics.GymMetrics;
import com.crm.gym.model.UserRole;
import com.crm.gym.security.JwtTokenService;
import com.crm.gym.security.LoginAttemptService;
import com.crm.gym.security.RoleAuthorities;
import com.crm.gym.service.AuthenticationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

import static com.crm.gym.service.impl.Preconditions.requirePresent;

@Service
public class AuthenticationServiceImpl implements AuthenticationService {

    private static final Logger log = LoggerFactory.getLogger(AuthenticationServiceImpl.class);

    private AuthenticationManager authenticationManager;
    private LoginAttemptService loginAttemptService;
    private JwtTokenService jwtTokenService;
    private GymMetrics gymMetrics;

    @Autowired
    public void setAuthenticationManager(AuthenticationManager authenticationManager) {
        this.authenticationManager = authenticationManager;
    }

    @Autowired
    public void setLoginAttemptService(LoginAttemptService loginAttemptService) {
        this.loginAttemptService = loginAttemptService;
    }

    @Autowired
    public void setJwtTokenService(JwtTokenService jwtTokenService) {
        this.jwtTokenService = jwtTokenService;
    }

    @Autowired
    public void setGymMetrics(GymMetrics gymMetrics) {
        this.gymMetrics = gymMetrics;
    }

    @Override
    public String login(Credentials credentials) {
        requirePresent(credentials, "credentials");
        String username = credentials.username();
        if (loginAttemptService.isBlocked(username)) {
            gymMetrics.authenticationFailed();
            log.warn("Login rejected, user is blocked: username={}", username);
            throw new UserBlockedException();
        }
        UserRole role = RoleAuthorities.roleOf(authenticate(credentials));
        loginAttemptService.loginSucceeded(username);
        gymMetrics.authenticationSucceeded();
        log.info("User logged in: username={}, role={}", username, role);
        return jwtTokenService.issue(username, role);
    }

    private Authentication authenticate(Credentials credentials) {
        try {
            return authenticationManager.authenticate(
                    UsernamePasswordAuthenticationToken.unauthenticated(credentials.username(), credentials.password()));
        } catch (org.springframework.security.core.AuthenticationException e) {
            loginAttemptService.loginFailed(credentials.username());
            gymMetrics.authenticationFailed();
            log.warn("Login failed: username={}, reason={}", credentials.username(), e.getClass().getSimpleName());
            throw new AuthenticationException();
        }
    }
}
