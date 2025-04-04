import time
import grovepi

# Définition du port où est branchée la LED
led_port = 3  # Port D3

# Configuration du port en sortie
grovepi.pinMode(led_port, "OUTPUT")

print("Démarrage du clignotement... (CTRL+C pour arrêter)")

try:
    while True:
        grovepi.digitalWrite(led_port, 1)  # Allumer la LED
        time.sleep(1)  # Attendre 1 seconde
        grovepi.digitalWrite(led_port, 0)  # Éteindre la LED
        time.sleep(1)  # Attendre 1 seconde

except KeyboardInterrupt:
    print("Arrêt du programme.")
    grovepi.digitalWrite(led_port, 0)  # Éteindre la LED avant de quitter

