import paho.mqtt.client as mqtt
import json
from grovepi import pinMode, digitalWrite

# Configuration du broker
BROKER = "localhost"
PORT = 1883
TOPIC = "products/info"

# Définir les ports des LED (par exemple D4 pour plastique et D3 pour carton)
LED_PLASTIC_PORT = 4  # LED pour plastique
LED_CARTON_PORT = 3   # LED pour carton
pinMode(LED_PLASTIC_PORT, "OUTPUT")
pinMode(LED_CARTON_PORT, "OUTPUT")

# Callback quand on se connecte au broker
def on_connect(client, userdata, flags, rc):
    print(f"Connecté au broker avec le code {rc}")
    client.subscribe(TOPIC)

# Callback quand un message est reçu
def on_message(client, userdata, msg):
    print(f"Message reçu sur le topic {msg.topic}: {msg.payload.decode()}")
    try:
        data = json.loads(msg.payload.decode())
        packaging = data.get("packaging", "").lower()

        # Gestion de la LED pour plastique
        if "plastique" in packaging or "plastic" in packaging:
            print("Emballage en plastique détecté : LED plastique ON")
            digitalWrite(LED_PLASTIC_PORT, 1)  # Allumer la LED plastique
        else:
            print("Pas de plastique : LED plastique OFF")
            digitalWrite(LED_PLASTIC_PORT, 0)  # Éteindre la LED plastique

        # Gestion de la LED pour carton (même si c'est combiné avec d'autres matériaux)
        if "carton" in packaging:
            print("Emballage en carton détecté : LED carton ON")
            digitalWrite(LED_CARTON_PORT, 1)  # Allumer la LED carton
        else:
            print("Pas de carton : LED carton OFF")
            digitalWrite(LED_CARTON_PORT, 0)  # Éteindre la LED carton

    except json.JSONDecodeError:
        print("Erreur de décodage JSON")

# Création du client MQTT
client = mqtt.Client()
client.on_connect = on_connect
client.on_message = on_message

# Connexion au broker
client.connect(BROKER, PORT, 60)

# Boucle infinie pour écouter les messages
client.loop_forever()

