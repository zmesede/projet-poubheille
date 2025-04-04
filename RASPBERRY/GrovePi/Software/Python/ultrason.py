#!/usr/bin/env python3

import time
import grovepi

# Connectez le capteur ultrasonique au port digital D4
ultrasonic_ranger = 4

def main():
    print("Programme de détection de distance avec capteur ultrasonique Grove v2.0")
    print("Appuyez sur Ctrl+C pour quitter")
    
    try:
        while True:
            try:
                # Utilisez la méthode d'écriture/lecture directe pour le capteur ultrasonique
                write_i2c_block = grovepi.write_i2c_block
                read_i2c_byte = grovepi.read_i2c_byte
                read_i2c_block = grovepi.read_i2c_block
                
                # Commandes GrovePi pour le capteur ultrasonique
                cmd = [7, ultrasonic_ranger, 0, 0]
                
                # Envoi de la commande au GrovePi
                write_i2c_block(0x04, cmd)
                
                # Attendre que la mesure soit effectuée
                time.sleep(0.2)
                
                # Lire la réponse
                read_i2c_byte(0x04)
                number = read_i2c_block(0x04, 3)
                
                if number and len(number) >= 3:
                    distance = (number[1] * 256 + number[2])
                    if distance > 0:
                        print(f"Distance: {distance} cm")
                    else:
                        print("Mesure hors limites ou erreur")
                else:
                    print("Données insuffisantes reçues du capteur")
                
                time.sleep(0.5)
                
            except Exception as e:
                print(f"Erreur: {e}")
                print("Vérifiez les connexions et réessayez")
                time.sleep(1)
                
    except KeyboardInterrupt:
        print("\nProgramme arrêté par l'utilisateur")

if __name__ == '__main__':
    main()
