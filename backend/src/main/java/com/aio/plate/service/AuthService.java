package com.aio.plate.service;

import com.aio.plate.model.Owner;
import com.aio.plate.model.Role;
import com.aio.plate.model.User;
import com.aio.plate.pattern.AuditLogger;
import com.aio.plate.pattern.UserFactory;
import com.aio.plate.repository.UserRepository;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Sign-up and token sign-in. Tokens are kept in memory, so a restart signs everyone out. */
@Service
public class AuthService {

    /** The password encoder ignores anything longer, so longer input is refused. */
    private static final int MAX_PASSWORD_BYTES = 72;

    private final UserRepository users;
    private final PasswordEncoder encoder;
    private final WalletService wallets;
    private final Map<String, Long> sessions = new ConcurrentHashMap<>();

    public AuthService(UserRepository users, PasswordEncoder encoder, WalletService wallets) {
        this.users = users;
        this.encoder = encoder;
        this.wallets = wallets;
    }

    /** Creates an owner with a wallet and signs them in. Officers cannot be created this way. */
    @Transactional
    public Login signUp(NewAccount account) {
        if (account.password().getBytes(StandardCharsets.UTF_8).length > MAX_PASSWORD_BYTES) {
            throw ApiException.badRequest("Password is too long");
        }
        if (users.findByCnic(account.cnic()).isPresent()) {
            throw ApiException.conflict("An account with this CNIC already exists");
        }
        User user =
                users.save(
                        UserFactory.create(
                                Role.OWNER,
                                account.name().trim(),
                                account.cnic(),
                                encoder.encode(account.password())));
        wallets.walletOf((Owner) user);
        AuditLogger.getInstance().record(user.getCnic(), "signed up");
        return startSession(user);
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
        AuditLogger.getInstance().record(cnic, "login succeeded");
        return startSession(user);
    }

    /** Ends the session. An unknown token is ignored. */
    public void logout(String token) {
        if (token != null) {
            sessions.remove(token);
        }
    }

    public User userFor(String token) {
        Long userId = token == null ? null : sessions.get(token);
        if (userId == null) {
            throw ApiException.unauthorized("Please log in");
        }
        return users.findById(userId).orElseThrow(() -> ApiException.unauthorized("Please log in"));
    }

    private Login startSession(User user) {
        String token = UUID.randomUUID().toString();
        sessions.put(token, user.getId());
        return new Login(token, user);
    }

    public record Login(String token, User user) {}
}
