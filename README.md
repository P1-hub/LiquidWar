# CHAN-FONG-projet-cpoo5-25-26

Ce projet est basé sur le jeu 'LiquidWar', il a été réalisé pour le cours 'Compléments de Programmation Orientée Objet' en L3 pour l'année 2025-2026.
# Auteurs

---

- CHAN Parfait
- FONG Tommy

# Préréquis

---

- Java **21** (ou autre version supérieure)
- Gradle **8.5** (ou autre version supérieure)

# Dépendances

---

- JUnit 5
- JavaFX 21.0.2

# Fonctionnalités

---

- Calcul de gradiant, via des coordonnés de départ, ou un curseur
- Action de particules selon un gradient donné.
- Déplacements via la souris en mode solo/contre l'IA (voir [Contrôles](#contrôles))
- Multijoueur local à 2 joueurs
- Déplacements via les touches du clavier en mode 2 joueurs (voir [Contrôles](#contrôles))
- Mise à jour des objets en 60fps via plusieurs threads

# Compilation & Utilisation

---
Pour compiler le projet, faire les commandes suivantes (après être placé dans la racine du projet)

```
./gradlew build
```


Pour lancer le projet, faire les commandes suivantes (après être placé dans la racine du projet)

```
./gradlew run
```

## Contrôles

---

- En mode solo ou contre l'IA:
  - Il suffit de cliquer sur le curseur, puis de le déplacer
- En mode multijoueur local:
  - Le joueur 1 (bleu) se déplace avec **zqsd**
  - Le joueur 2 (rouge) se déplace avec **les flèches du clavier**

# Tests

---

Différents tests sont fourni avec le projet, ils sont disponibles [ici](src/test), pour les exécuter, faire
```
./gradlew check
```

Ces tests couvrent:
- La grille de jeu
- Les actions des particules
- Le gradient

# Diagramme des classes

---
Le diagramme des classes est disponible [ici](diagramme%20des%20classes.png)