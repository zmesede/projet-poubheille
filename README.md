# Drop N Go - Poubelle Connectée

## Description du Projet

Drop N Go est une solution innovante de poubelle connectée qui permet de suivre en temps réel le niveau de remplissage et l'état de votre poubelle. Le système utilise un Raspberry Pi équipé de capteurs pour collecter les données, un serveur Spring Boot pour le traitement et le stockage, et une application Android pour l'interface utilisateur.

## Architecture du Système

- **Capteurs (Raspberry Pi)**: Collectent les données relatives au niveau de remplissage et à l'état de la poubelle
- **Serveur Spring Boot**: Traite et stocke les données des capteurs, expose des API REST
- **Application Android**: Interface utilisateur permettant de visualiser l'état de la poubelle en temps réel
- **Ngrok**: Permet d'exposer le serveur local sur Internet pour la communication entre les composants

## Guide d'Installation

### Prérequis

- Raspberry Pi configuré avec les capteurs nécessaires
- Java 11+ pour le serveur Spring Boot
- Android Studio pour l'application mobile
- Ngrok installé sur la machine hébergeant le serveur Spring

### 1. Configuration du Serveur Spring Boot

1. Clonez le dépôt du projet sur votre machine
2. Naviguez vers le dossier du serveur
3. Compilez le projet avec Maven:
   ```
   mvn clean install
   ```
4. Démarrez le serveur:
   ```
   java -jar target/DropN-GoSpringApi.jar
   ```

### 2. Configuration de Ngrok

1. Ouvrez un terminal et exécutez la commande suivante pour exposer votre serveur local (port 8080):
   ```
   ngrok http 8080
   ```
2. Ngrok générera une URL publique (ex: `https://abc123.ngrok.io`). Notez cette URL, vous en aurez besoin pour l'étape suivante.

### 3. Configuration de l'Application Android

1. Ouvrez le projet dans Android Studio
2. Localisez les fichiers suivants:
   - `OpenWorldApiService.java`
   - `TrashStatusService.java`
3. Dans chaque fichier, remplacez l'URL du serveur par l'URL Ngrok générée précédemment:
   ```java
   // Exemple dans OpenWorldApiService.java
   private static final String BASE_URL = "https://abc123.ngrok.io";
   
   // Exemple dans TrashStatusService.java
    .baseUrl("https://abc123.ngrok.io")
   ```
4. Compilez et installez l'application sur votre appareil Android

### 4. Configuration du Raspberry Pi

Assurez-vous que votre Raspberry Pi est correctement configuré avec les capteurs nécessaires
Activez l'environnement virtuel Python sur le Raspberry Pi:
```
source venv/bin/activate
```
Installez les dépendances requises dans l'environnement virtuel:
```
pip install requests
```
Lancez les programmes Python pour la collecte des données:
```
python path/to/scripts/main.py
```

Note: Assurez-vous que tous les programmes nécessaires pour la communication avec les capteurs sont exécutés dans l'environnement virtuel activé

## Utilisation

1. Assurez-vous que tous les composants sont opérationnels:
   - Le serveur Spring Boot est en cours d'exécution
   - Ngrok est actif et a généré une URL valide
   - L'application Android est installée avec l'URL Ngrok mise à jour
   - Le Raspberry Pi est connecté et envoie des données

2. Ouvrez l'application Drop N Go sur votre appareil Android pour visualiser l'état de votre poubelle connectée en temps réel.

## Dépannage

- Si l'application ne reçoit pas de données, vérifiez que l'URL Ngrok est correctement configurée dans les services Android
- L'URL Ngrok change à chaque redémarrage du service - assurez-vous de mettre à jour les configurations à chaque session
- Vérifiez les logs du serveur Spring Boot pour détecter d'éventuelles erreurs de connexion

## Remarques Importantes

- Pour un déploiement en production, il est recommandé d'utiliser un service d'hébergement dédié plutôt que Ngrok
- L'URL Ngrok expire après quelques heures dans la version gratuite, pensez à mettre à jour régulièrement les configurations
