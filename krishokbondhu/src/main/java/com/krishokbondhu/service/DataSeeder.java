package com.krishokbondhu.service;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

/** App চালু হলে একবার চলে এবং database খালি থাকলে ডেমো data বসায়। */
@Component
public class DataSeeder implements ApplicationRunner {
    private final FarmService service;

    public DataSeeder(FarmService service) {
        this.service = service;
    }

    @Override
    public void run(ApplicationArguments args) {
        service.seedIfEmpty();
    }
}
