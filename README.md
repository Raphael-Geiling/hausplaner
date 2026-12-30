# Hausstudio 3D

Desktop-Programm, mit dem Privatleute ohne Vorkenntnisse Häuser und Räume in 2D zeichnen und in 3D ansehen.
Das Ergebnis ist ein Entwurf für das Gespräch mit dem Architekten.

> Diese README ist vorläufig. Zur Veröffentlichung wird sie vollständig neu geschrieben, mit Bildern und Video.

**Stand:** Konzept und Bedienung sind ausgearbeitet, das Grundgerüst des Programms steht. Die Funktionen folgen schrittweise.

## Nutzen

Hausstudio 3D läuft unter Windows, ohne Internet und ohne Anmeldung.
Eine Installationsdatei gibt es mit der ersten Version. Bis dahin lässt sich das Programm nur aus dem Quellcode starten, siehe [Entwickeln](#entwickeln).

## Dokumente

- [Konzeptpapier](docs/Konzeptpapier.pdf): Ziele, Funktionen, Architektur
- [Bedien- und Designkonzept](docs/Bedien-_und_Designkonzept.pdf): Abläufe, Bildschirme, Gestaltung

## Entwickeln

Benötigt werden [Git](https://git-scm.com/) und [JDK 25](https://adoptium.net/) (Eclipse Temurin). Gradle und alle Bibliotheken werden beim ersten Start automatisch geladen.

```
git clone https://github.com/Raffi1999/hausplaner.git
cd hausplaner
.\gradlew run
```

`.\gradlew test` führt die Tests aus.

Empfohlen: [VS Code](https://code.visualstudio.com/) mit „Extension Pack for Java“, dazu der [Scene Builder](https://gluonhq.com/products/scene-builder/) zum Gestalten der Programmfenster.

| Modul | Inhalt |
|---|---|
| `core` | Hausmodell, Geometrie und Bauteile, ohne Abhängigkeit zur Oberfläche |
| `desktop` | Oberfläche für Windows mit JavaFX |
