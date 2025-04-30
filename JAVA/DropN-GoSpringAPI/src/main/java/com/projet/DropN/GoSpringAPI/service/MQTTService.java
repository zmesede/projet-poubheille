package com.projet.DropN.GoSpringAPI.service;

import com.projet.DropN.GoSpringAPI.controller.ProductDTO;
import org.eclipse.paho.client.mqttv3.*;
import org.eclipse.paho.client.mqttv3.persist.MemoryPersistence;
import org.springframework.stereotype.Service;

import java.util.Timer;
import java.util.TimerTask;

@Service
public class MQTTService implements MqttCallback {

    private static final String BROKER_URL = "tcp://10.28.162.90:1883";
    private static final String CLIENT_ID = "SpringBootPublisher";
    private static final String TOPIC = "products/info";
    private static final long FULL_STATE_DURATION = 10000; // 10 secondes en millisecondes

    public MqttClient client;
    public String lastMessage = "Unknown";
    public Timer fullStateTimer;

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

            // Initialiser le timer
            fullStateTimer = new Timer();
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

        // Si le message est "Full", le sauvegarder mais programmer sa réinitialisation après 10 secondes
        if ("Full".equalsIgnoreCase(msg)) {
            lastMessage = msg;

            // Annuler tout timer existant
            if (fullStateTimer != null) {
                fullStateTimer.cancel();
                fullStateTimer = new Timer();
            }

            // Programmer la réinitialisation après 10 secondes
            fullStateTimer.schedule(new TimerTask() {
                @Override
                public void run() {
                    lastMessage = "Unknown";
                    System.out.println("⏱️ État 'Full' réinitialisé après 10 secondes");
                }
            }, FULL_STATE_DURATION);

            System.out.println("⏱️ L'état 'Full' sera maintenu pendant 10 secondes");
        } else {
            lastMessage = msg;
        }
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