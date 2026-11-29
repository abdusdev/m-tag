package com.aio.plate.service;

import static org.assertj.core.api.Assertions.assertThat;

import com.aio.plate.ApiTest;
import com.aio.plate.model.Owner;
import com.aio.plate.repository.UserRepository;
import com.aio.plate.repository.WalletRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

class DemoAccountSeederTest extends ApiTest {

    @Autowired private UserRepository users;
    @Autowired private WalletRepository wallets;

    @Test
    void everySeededOwnerAlreadyHasAWallet() {
        for (String cnic : new String[] {SELLER, BUYER, UNVERIFIED}) {
            Owner owner = (Owner) users.findByCnic(cnic).orElseThrow();

            assertThat(wallets.findByOwner(owner)).isPresent();
        }
    }
}
