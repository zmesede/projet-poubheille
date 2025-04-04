package com.projet.DropN.GoSpringAPI;

import org.eclipse.paho.client.mqttv3.*;
import org.eclipse.paho.client.mqttv3.persist.MemoryPersistence;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class MQTTService {

    private static final String BROKER_URL = "tcp://localhost:1883";
    private static final String CLIENT_ID = "SpringBootPublisher";
    private static final String TOPIC = "products/info";

    private MqttClient client;

    public MQTTService() {
        try {
            // Utiliser la persistance en mémoire au lieu de celle par défaut (fichiers)
            MqttClientPersistence persistence = new MemoryPersistence();
            client = new MqttClient(BROKER_URL, CLIENT_ID, persistence);

            MqttConnectOptions options = new MqttConnectOptions();
            options.setCleanSession(true);

            client.connect(options);
            System.out.println("Connecté au broker MQTT: " + BROKER_URL);
        } catch (MqttException e) {
            System.err.println("Erreur de connexion au broker MQTT: " + e.getMessage());
            e.printStackTrace();
        }
    }
    public void connect() {
        try {
            client = new MqttClient(BROKER_URL, CLIENT_ID);
            MqttConnectOptions options = new MqttConnectOptions();
            options.setCleanSession(true);
            options.setAutomaticReconnect(true);
            client.connect(options);
            System.out.println("Connecté au broker MQTT: " + BROKER_URL);
        } catch (MqttException e) {
            System.err.println("Erreur de connexion au broker MQTT: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public void publish(String barcode, ProductDTO product) {
        try {
            if (client.isConnected()) {
                String message = String.format(
                        "{\"barcode\": \"%s\", \"name\": \"%s\", \"imageUrl\": \"%s\", \"ingredients\": \"%s\", \"packaging\": \"%s\"}",
                        barcode, product.getName(), product.getImageUrl(), product.getIngredients(), product.getPackaging()
                );

                MqttMessage mqttMessage = new MqttMessage(message.getBytes());
                mqttMessage.setQos(1);
                client.publish(TOPIC, mqttMessage);
                System.out.println("Publié sur MQTT : " + message);
            }
        } catch (MqttException e) {
            e.printStackTrace();
        }
    }
    public void init() {
        connect();
    }
}
