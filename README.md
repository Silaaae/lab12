# Lab 12 — Localisation en temps réel via GPS et Google Maps

Ce projet Android affiche la position GPS du smartphone en temps réel et place les coordonnées enregistrées sous forme de marqueurs sur une carte Google Maps interactive.

---

## Présentation

L'application est composée de deux écrans principaux. Le premier récupère et affiche les coordonnées GPS (latitude, longitude, altitude, précision) dès qu'un changement de position est détecté. Le second ouvre une carte Google Maps et y affiche toutes les positions stockées côté serveur sous forme de marqueurs cliquables.

---

## Architecture

### Partie Mobile (Android — Java)

- **`MainActivity`** : gère les permissions GPS, écoute les mises à jour de position via `LocationManager`, envoie chaque nouvelle position au serveur via une requête POST (Volley), et affiche les données en direct.
- **`MapsActivity`** : récupère la liste des positions depuis le serveur (requête POST JSON), puis les affiche comme marqueurs sur une `GoogleMap`. La caméra se centre automatiquement sur l'ensemble des points.

### Partie Serveur (PHP — XAMPP)

Le serveur expose deux endpoints :
- `savePosition.php` — reçoit et insère une position en base
- `getPositions.php` — retourne toutes les positions en JSON

---

## Technologies utilisées

- Java (Android SDK), Volley, Google Maps SDK
- PHP 8, PDO, MySQL
- Android Studio, XAMPP / phpMyAdmin

---

## Configuration

**Base de données :**

```sql
CREATE DATABASE localisation;

USE localisation;

CREATE TABLE position (
    id INT AUTO_INCREMENT PRIMARY KEY,
    latitude VARCHAR(20),
    longitude VARCHAR(20),
    date_position DATETIME,
    imei VARCHAR(50)
);
```

**Serveur :**
- Démarrer Apache et MySQL via XAMPP
- Copier les fichiers PHP dans `htdocs/localisation/`

**Application mobile :**
- Ouvrir le projet dans Android Studio
- Remplacer `YOUR_API_KEY` dans `AndroidManifest.xml` par votre clé Google Maps
- Mettre à jour `URL_SERVEUR` dans `MainActivity.java` avec l'adresse IP de votre machine
- Faire de même dans `MapsActivity.java` pour `URL_POSITIONS`
- Accorder la permission de localisation au premier lancement

---

## Aperçu

> Les captures d'écran ci-dessous montrent l'affichage GPS en temps réel et les marqueurs sur la carte.
>
> <img width="307" height="602" alt="image" src="https://github.com/user-attachments/assets/f1dfff67-2c9f-492e-83ce-637d283b1c57" />
<img width="298" height="605" alt="image" src="https://github.com/user-attachments/assets/0b9d4590-0ad3-4bf6-a457-f940c63637ee" />

