package com.aio.plate.service;

import com.aio.plate.model.TollPlaza;
import com.aio.plate.repository.TollPlazaRepository;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

/** Creates the toll plazas once. There is no screen for managing them. */
@Component
public class TollPlazaSeeder implements ApplicationRunner {

    private final TollPlazaRepository plazas;

    public TollPlazaSeeder(TollPlazaRepository plazas) {
        this.plazas = plazas;
    }

    @Override
    public void run(ApplicationArguments args) {
        seed("Ravi Toll Plaza", "Lahore");
        seed("Islamabad Toll Plaza", "Islamabad");
        seed("Karachi Toll Plaza", "Karachi");
    }

    private void seed(String name, String location) {
        if (plazas.findByName(name).isEmpty()) {
            plazas.save(new TollPlaza(name, location));
        }
    }
}
