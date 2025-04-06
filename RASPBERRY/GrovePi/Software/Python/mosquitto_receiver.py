import paho.mqtt.client as mqtt
import json
import time
from datetime import datetime

MOSQUITTO_BROKER = "test.mosquitto.org"
MOSQUITTO_PORT = 1883
MQTT_TOPIC = "products/info"
CLIENT_ID = "RaspberryPiSubscriber"

def on_connect(client, userdata, flags, rc):
    connection_responses = {
        0: "Connexion réussie",
        1: "Connexion refusée - version de protocole incorrecte",
        2: "Connexion refusée - identifiant client rejeté",
        3: "Connexion refusée - serveur indisponible",
        4: "Connexion refusée - nom d'utilisateur ou mot de passe incorrect",
        5: "Connexion refusée - non autorisé"
    }
    
    if rc == 0:
        print(f"Connecté au broker Mosquitto public avec succès ({MOSQUITTO_BROKER}:{MOSQUITTO_PORT})")
        client.subscribe(MQTT_TOPIC)
        print(f"Abonné au topic: {MQTT_TOPIC}")
    else:
        print(f"Échec de connexion: {connection_responses.get(rc, f'Code inconnu: {rc}')}")

def on_disconnect(client, userdata, rc):
    if rc != 0:
        print(f"Déconnexion inattendue. Tentative de reconnexion...")
        try:
            client.reconnect()
        except:
            print("Échec de la reconnexion. Nouvelle tentative dans 10 secondes...")
            time.sleep(10)

def on_message(client, userdata, msg):
    try:
        timestamp = datetime.now().strftime("%Y-%m-%d %H:%M:%S")
        payload = msg.payload.decode("utf-8")
        
        print(f"[{timestamp}] Message reçu sur {msg.topic}:")
        
        try:
            data = json.loads(payload)
            print(f"Données JSON reçues: {json.dumps(data, indent=2)}")
            process_json_data(data)
            
        except json.JSONDecodeError:
            print(f"Données brutes reçues: {payload}")
            process_text_data(payload)
        
        save_to_log(msg.topic, payload)
        
    except Exception as e:
        print(f"Erreur lors du traitement du message: {e}")

def process_json_data(data):
    print("Traitement des données JSON...")
    
    try:
        if isinstance(data, dict):
            fields = list(data.keys())
            print(f"Champs trouvés: {', '.join(fields)}")
    except Exception as e:
        print(f"Erreur lors du traitement JSON: {e}")

def process_text_data(text):
    print("Traitement des données texte...")

def save_to_log(topic, payload):
    try:
        with open("mqtt_products_info.log", "a") as f:
            timestamp = datetime.now().strftime("%Y-%m-%d %H:%M:%S")
            f.write(f"[{timestamp}] {topic}: {payload}\n")
    except Exception as e:
        print(f"Erreur lors de l'enregistrement des données: {e}")

def start_mosquitto_client():
    try:
        print("Vérification de la version de paho-mqtt installée...")
        import paho.mqtt
        print(f"Version de paho-mqtt: {paho.mqtt.__version__}")
        
        # Utilisation de MQTTv31 explicitement pour éviter les problèmes de compatibilité
        client = mqtt.Client(client_id=CLIENT_ID, protocol=mqtt.MQTTv31)
        
        client.on_connect = on_connect
        client.on_message = on_message
        client.on_disconnect = on_disconnect
        
        print(f"Tentative de connexion au broker public Mosquitto ({MOSQUITTO_BROKER}:{MOSQUITTO_PORT})...")
        client.connect(MOSQUITTO_BROKER, MOSQUITTO_PORT, 60)
        
        print(f"Démarrage de l'écoute sur le topic '{MQTT_TOPIC}'... Appuyez sur Ctrl+C pour arrêter.")
        client.loop_forever()
        
    except KeyboardInterrupt:
        print("\nInterruption clavier. Arrêt du client.")
        client.disconnect()
        print("Client déconnecté.")
        
    except Exception as e:
        print(f"Erreur: {e}")
        print("Tentative de reconnexion dans 10 secondes...")
        time.sleep(10)
        start_mosquitto_client()

if __name__ == "__main__":
    start_mosquitto_client()
