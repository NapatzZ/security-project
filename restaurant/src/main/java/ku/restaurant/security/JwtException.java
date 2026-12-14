package ku.restaurant.security;

/**
 * Wrapper so JWT failures from JwtUtil / filters can be handled
 * by GlobalExceptionHandler (Assignment 2 requirement).
 */
public class JwtException extends RuntimeException {
    public JwtException(String message) {
        super(message);
    }

    public JwtException(String message, Throwable cause) {
        super(message, cause);
    }
}
