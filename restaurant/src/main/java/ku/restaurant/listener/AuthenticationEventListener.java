package ku.restaurant.listener;

import ku.restaurant.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.event.EventListener;
import org.springframework.security.authentication.event.AuthenticationFailureBadCredentialsEvent;
import org.springframework.security.authentication.event.AuthenticationSuccessEvent;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.stream.Collectors;

@Component
public class AuthenticationEventListener {

    Logger logger = LoggerFactory.getLogger(AuthenticationEventListener.class);

    private final UserService userService;

    @Autowired
    public AuthenticationEventListener(UserService userService) {
        this.userService = userService;
    }

    @EventListener
    public void onSuccess(AuthenticationSuccessEvent event) {
        User user = (User) event.getAuthentication().getPrincipal();
        String roles = user.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.joining(", "));
        // Lab 5 homework: log roles of the person signing in (authorization / access control)
        logger.info("{} has successfully logged in at {} with roles [{}]",
                user.getUsername(), Instant.now(), roles);
    }

    @EventListener
    public void onFailure(AuthenticationFailureBadCredentialsEvent event) {
        String username = (String) event.getAuthentication().getPrincipal();
        if (userService.userExists(username)) {
            logger.warn("Failed login attempt [incorrect PASSWORD] for user={}", username);
        } else {
            logger.warn("Failed login attempt [incorrect USERNAME]");
        }
    }
}
