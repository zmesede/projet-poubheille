package com.projet.DropN.GoSpringAPI;

import com.projet.DropN.GoSpringAPI.controller.ProductDTO;
import com.projet.DropN.GoSpringAPI.service.MQTTService;
import org.eclipse.paho.client.mqttv3.MqttClient;
import org.eclipse.paho.client.mqttv3.MqttException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.eclipse.paho.client.mqttv3.MqttMessage;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Timer;
import java.util.TimerTask;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MQTTServiceTest {

    @Mock
    private MqttClient mockClient;

    @Mock
    private Timer mockTimer;

    private MQTTService service;

    @BeforeEach
    void setUp() {
        service = new MQTTService();
    }

    @Test
    void testGetLastMessageUnknown() {
        // Par défaut, lastMessage devrait être "Unknown"
        assertEquals("État de la poubelle inconnu", service.getLastMessage());
    }

    @Test
    void testMessageArrivedWithFull() throws Exception {
        // Simuler la réception d'un message "Full"
        MqttMessage message = new MqttMessage("Full".getBytes());
        service.messageArrived("products/info", message);

        // Vérifier que le message est traité correctement
        assertEquals("La poubelle est pleine", service.getLastMessage());
    }

    @Test
    void testMessageArrivedWithOtherMessage() throws Exception {
        // Simuler la réception d'un autre message
        MqttMessage message = new MqttMessage("NotFull".getBytes());
        service.messageArrived("products/info", message);

        // Le message devrait être "État de la poubelle inconnu" car ce n'est pas "Full"
        assertEquals("État de la poubelle inconnu", service.getLastMessage());
    }

    // Test pour vérifier la réinitialisation du message après le délai du timer
    @Test
    void testFullMessageTimerReset() throws Exception {
        // Création d'une classe de test qui étend MQTTService pour pouvoir accéder à ses champs privés
        class TestMQTTService extends MQTTService {
            public Timer getTimer() {
                return fullStateTimer;
            }

            public void setLastMessage(String message) {
                lastMessage = message;
            }

            public String getLastMessageDirectly() {
                return lastMessage;
            }

            // Méthode pour remplacer le timer par un mock
            public void setTimer(Timer timer) {
                fullStateTimer = timer;
            }
        }

        // Création d'une instance de notre classe de test
        TestMQTTService testService = new TestMQTTService();

        // Remplacer le timer réel par notre mock
        testService.setTimer(mockTimer);

        // Simuler réception d'un message "Full"
        MqttMessage message = new MqttMessage("Full".getBytes());
        testService.messageArrived("products/info", message);

        // Vérifier que le lastMessage est "Full"
        assertEquals("Full", testService.getLastMessageDirectly());

        // Capturer la TimerTask programmée
        ArgumentCaptor<TimerTask> taskCaptor = ArgumentCaptor.forClass(TimerTask.class);
        ArgumentCaptor<Long> delayCaptor = ArgumentCaptor.forClass(Long.class);

        verify(mockTimer).schedule(taskCaptor.capture(), delayCaptor.capture());

        // Vérifier que le délai est de 10000ms
        assertEquals(10000L, delayCaptor.getValue());

        // Exécuter manuellement la tâche du timer
        taskCaptor.getValue().run();

        // Vérifier que lastMessage est réinitialisé à "Unknown"
        assertEquals("Unknown", testService.getLastMessageDirectly());
    }

    @Test
    void testPublishMethod() throws Exception {
        // Créer un MQTTService avec un client MQTT mocké
        class TestMQTTService extends MQTTService {
            public void setMqttClient(MqttClient client) {
                this.client = client;
            }
        }

        TestMQTTService testService = new TestMQTTService();
        testService.setMqttClient(mockClient);

        // Mock isConnected pour retourner true
        when(mockClient.isConnected()).thenReturn(true);

        // Créer un produit à publier
        ProductDTO productDTO = new ProductDTO("Test Product", "http://test.com/image.jpg",
                "Test ingredients", "Test packaging");
        String barcode = "1234567890";

        // Capturer les arguments passés à la méthode publish du client MQTT
        ArgumentCaptor<String> topicCaptor = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<MqttMessage> messageCaptor = ArgumentCaptor.forClass(MqttMessage.class);

        // Exécuter la méthode à tester
        testService.publish(barcode, productDTO);

        // Vérifier que la méthode publish du client a été appelée
        verify(mockClient).publish(topicCaptor.capture(), messageCaptor.capture());

        // Vérifier que le topic est correct
        assertEquals("products/info", topicCaptor.getValue());

        // Vérifier que le message contient les informations attendues
        String capturedMessage = new String(messageCaptor.getValue().getPayload());
        assertTrue(capturedMessage.contains("\"barcode\": \"1234567890\""));
        assertTrue(capturedMessage.contains("\"name\": \"Test Product\""));
        assertTrue(capturedMessage.contains("\"imageUrl\": \"http://test.com/image.jpg\""));
        assertTrue(capturedMessage.contains("\"ingredients\": \"Test ingredients\""));
        assertTrue(capturedMessage.contains("\"packaging\": \"Test packaging\""));

        // Vérifier que le QoS est à 1
        assertEquals(1, messageCaptor.getValue().getQos());
    }

    @Test
    void testPublishWhenClientNotConnected() throws Exception {
        // Créer un MQTTService avec un client MQTT mocké
        class TestMQTTService extends MQTTService {
            public void setMqttClient(MqttClient client) {
                this.client = client;
            }
        }

        TestMQTTService testService = new TestMQTTService();
        testService.setMqttClient(mockClient);

        // Mock isConnected pour retourner false
        when(mockClient.isConnected()).thenReturn(false);

        // Créer un produit à publier
        ProductDTO productDTO = new ProductDTO("Test Product", "http://test.com/image.jpg",
                "Test ingredients", "Test packaging");
        String barcode = "1234567890";

        // Exécuter la méthode à tester
        testService.publish(barcode, productDTO);

        // Vérifier que publish n'a pas été appelé
        verify(mockClient, never()).publish(anyString(), any(MqttMessage.class));
    }

    @Test
    void testPublishHandlesException() throws Exception {
        // Créer un MQTTService avec un client MQTT mocké
        class TestMQTTService extends MQTTService {
            public void setMqttClient(MqttClient client) {
                this.client = client;
            }
        }

        TestMQTTService testService = new TestMQTTService();
        testService.setMqttClient(mockClient);

        // Mock isConnected pour retourner true
        when(mockClient.isConnected()).thenReturn(true);

        // Configurer le mock pour lancer une exception lors de l'appel à publish
        doThrow(new MqttException(MqttException.REASON_CODE_CLIENT_EXCEPTION)).when(mockClient)
                .publish(anyString(), any(MqttMessage.class));

        // Créer un produit à publier
        ProductDTO productDTO = new ProductDTO("Test Product", "http://test.com/image.jpg",
                "Test ingredients", "Test packaging");
        String barcode = "1234567890";

        // Exécuter la méthode et vérifier qu'elle ne lance pas d'exception
        assertDoesNotThrow(() -> testService.publish(barcode, productDTO));
    }

}