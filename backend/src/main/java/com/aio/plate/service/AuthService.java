package com.aio.plate.service;

import com.aio.plate.model.User;
import com.aio.plate.pattern.AuditLogger;
import com.aio.plate.repository.UserRepository;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

/** Simple token sign-in. Tokens are kept in memory, so a restart signs everyone out. */
@Service
public class AuthService {

    private final UserRepository users;
    private final PasswordEncoder encoder;
    private final Map<String, Long> sessions = new ConcurrentHashMap<>();

    public AuthService(UserRepository users, PasswordEncoder encoder) {
        this.users = users;
        this.encoder = encoder;
    }

    public Login login(String cnic, String password) {
        User user =
                users.findByCnic(cnic)
                        .filter(found -> found.login(hash -> encoder.matches(password, hash)))
                        .orElse(null);
        if (user == null) {
            AuditLogger.getInstance().record(cnic, "login failed");
            throw ApiException.unauthorized("Wrong CNIC or password");
        }
        String token = UUID.randomUUID().toString();
        sessions.put(token, user.getId());
        AuditLogger.getInstance().record(cnic, "login succeeded");
        return new Login(token, user);
    }

    public User userFor(String token) {
        Long userId = token == null ? null : sessions.get(token);
        if (userId == null) {
            throw ApiException.unauthorized("Please log in");
        }
        return users.findById(userId).orElseThrow(() -> ApiException.unauthorized("Please log in"));
    }

    public record Login(String token, User user) {}
}
