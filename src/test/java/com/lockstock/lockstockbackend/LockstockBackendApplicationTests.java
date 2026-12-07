package com.lockstock.lockstockbackend;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

// scheduler spento: a mercato aperto cambierebbe i prezzi nel DB vero durante il test
@SpringBootTest(properties = "lockstock.scheduler.attivo=false")
class LockstockBackendApplicationTests {

    @Test
    void contextLoads() {
    }

}
