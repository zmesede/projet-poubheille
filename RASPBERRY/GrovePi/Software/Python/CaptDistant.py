import time
import grovepi
import paho.mqtt.client as mqtt

# Paramètres du broker MQTT
BROKER = "localhost"
PORT = 1883
TOPIC = "products/info"

# Connecte le capteur ultrasonique au port D7 de GrovePi
ultrasonic_sensor = 7  # D7

# Fonction pour initialiser la connexion MQTT
def on_connect(client, userdata, flags, rc):
    print(f"Connecté au broker MQTT avec le code de retour {rc}")

# Fonction pour envoyer la distance via MQTT
def send_mqtt_message(distance):
    client = mqtt.Client()  # Crée un client MQTT
    client.on_connect = on_connect  # Attache le callback de connexion
    client.connect(BROKER, PORT, 60)  # Connecte au broker MQTT
    client.loop_start()  # Démarre la boucle du client MQTT

    # Publie la distance sur le topic spécifié
    client.publish(TOPIC, str(distance))
    print(f"Message envoyé : {distance} cm")

    client.loop_stop()  # Arrête la boucle MQTT après l'envoi du message
    client.disconnect()  # Déconnecte du broker

# Fonction pour obtenir la distance depuis le capteur ultrasonique
def get_distance():
    try:
        # Mesure la distance en utilisant le capteur ultrasonique
        distance = grovepi.ultrasonicRead(ultrasonic_sensor)
        
        # Vérifie que la distance est valide (pas de valeurs erronées comme 65535)
        if distance == 65535:
            print("Erreur de lecture de la distance (valeur trop élevée ou échec de lecture).")
            return None
        return distance
    except Exception as e:
        print(f"Erreur lors de la lecture du capteur ultrasonique: {e}")
        return None

if __name__ == '__main__':
    consecutive_count = 0  # Compteur des mesures inférieures à 20 cm

    while True:
        distance = get_distance()
        if distance is not None:
            print(f"Distance mesurée : {distance} cm")

            # Si la distance est inférieure à 20 cm, incrémente le compteur
            if distance < 20:
                consecutive_count += 1
                print(f"Compteur consécutif : {consecutive_count}/10")
            else:
                consecutive_count = 0  # Réinitialiser le compteur si la distance est >= 20 cm

            # Si le compteur atteint 10, envoie le message MQTT
            if consecutive_count >= 10:
                send_mqtt_message("Full")
                consecutive_count = 0  # Réinitialise le compteur après envoi du message

        else:
            print("Impossible de lire la distance.")
        
        time.sleep(1)  # Attendre 1 seconde avant la prochaine mesure

