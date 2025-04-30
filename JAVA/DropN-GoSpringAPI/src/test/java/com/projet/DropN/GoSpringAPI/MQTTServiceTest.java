package com.projet.DropN.GoSpringAPI;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class MQTTServiceTest {

    @Test
    void testInitDoesNotThrow() {
        MQTTService service = new MQTTService();
        assertDoesNotThrow(service::init);
    }
}