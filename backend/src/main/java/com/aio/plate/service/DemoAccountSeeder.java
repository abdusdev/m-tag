package com.aio.plate.service;

import com.aio.plate.model.Owner;
import com.aio.plate.model.Role;
import com.aio.plate.model.User;
import com.aio.plate.pattern.UserFactory;
import com.aio.plate.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/** Creates the demo accounts once. There is no sign-up screen, and no vehicles are preloaded. */
@Component
public class DemoAccountSeeder implements ApplicationRunner {

    private final UserRepository users;
    private final PasswordEncoder encoder;
    private final String demoPassword;
    private final WalletService wallets;

    public DemoAccountSeeder(
            UserRepository users,
            WalletService wallets,
            PasswordEncoder encoder,
            @Value("${app.demo.password}") String demoPassword) {
        this.users = users;
        this.wallets = wallets;
        this.encoder = encoder;
        this.demoPassword = demoPassword;
    }

    @Override
    public void run(ApplicationArguments args) {
        seed(Role.OWNER, "Demo Seller", "11111-1111111-1");
        seed(Role.OWNER, "Demo Buyer", "22222-2222222-2");
        seed(Role.OWNER, "Demo Unverified", "44444-4444444-4");
        seed(Role.OFFICER, "Demo Officer", "33333-3333333-3");
    }

    private void seed(Role role, String name, String cnic) {
        User user =
                users.findByCnic(cnic)
                        .orElseGet(() ->
                                users.save(
                                        UserFactory.create(
                                                role, name, cnic, encoder.encode(demoPassword))));
        // Created now, so two first requests can never race to create the same wallet
        if (user instanceof Owner owner) {
            wallets.walletOf(owner);
        }
    }
}
