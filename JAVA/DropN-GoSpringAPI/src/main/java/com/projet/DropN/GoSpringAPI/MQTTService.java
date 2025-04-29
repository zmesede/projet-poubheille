package com.projet.DropN.GoSpringAPI;

import org.eclipse.paho.client.mqttv3.*;
import org.eclipse.paho.client.mqttv3.persist.MemoryPersistence;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;



@Service
public class MQTTService implements MqttCallback {

    private static final String BROKER_URL = "tcp://10.190.184.90:1883";
    private static final String CLIENT_ID = "SpringBootPublisher";
    private static final String TOPIC = "products/info";

    private MqttClient client;
    private String lastMessage = "Unknown";

    public String getLastMessage() {
        if ("Full".equalsIgnoreCase(lastMessage)) {
            return "La poubelle est pleine";
        } else {
            return "État de la poubelle inconnu";
        }
    }


    public MQTTService() {
        try {
            MqttClientPersistence persistence = new MemoryPersistence();
            client = new MqttClient(BROKER_URL, CLIENT_ID, persistence);

            MqttConnectOptions options = new MqttConnectOptions();
            options.setCleanSession(true);
            options.setAutomaticReconnect(true);

            client.setCallback(this);
            client.connect(options);

            // Subscribe au topic pour écouter les messages
            client.subscribe(TOPIC);
            System.out.println("✅ Connecté au broker MQTT et abonné au topic " + TOPIC);
        } catch (MqttException e) {
            System.err.println("❌ Erreur de connexion au broker MQTT: " + e.getMessage());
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
                System.out.println("📤 Publié sur MQTT : " + message);
            }
        } catch (MqttException e) {
            e.printStackTrace();
        }
    }

    // 🔁 Callback : à chaque message reçu
    @Override
    public void messageArrived(String topic, MqttMessage message) {
        String msg = new String(message.getPayload());
        System.out.println("📥 Message reçu sur le topic " + topic + ": " + msg);
        lastMessage = msg;
    }

    @Override
    public void connectionLost(Throwable cause) {
        System.err.println("🔌 Connexion au broker MQTT perdue.");
    }

    @Override
    public void deliveryComplete(IMqttDeliveryToken token) {
        // Tu peux log ici si besoin
    }


}
