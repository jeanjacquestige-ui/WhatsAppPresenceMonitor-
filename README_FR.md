# WhatsApp Presence Monitor — projet Android

## Fonctions
- Saisie manuelle : En ligne, Hors ligne ou Non visible.
- Validation d’un numéro camerounais : +237 suivi de 9 chiffres commençant par 6.
- Historique local, notification de confirmation, export CSV.
- Aucune connexion à WhatsApp et aucun mot de passe demandé.

**Limite :** l’application ne détecte pas et ne surveille pas automatiquement la présence WhatsApp d’un tiers. Elle enregistre uniquement les observations saisies manuellement.

## Générer l’APK avec Android Studio
1. Installer Android Studio sur un ordinateur et décompresser ce dossier.
2. Dans Android Studio, choisir **Open** puis sélectionner le dossier du projet.
3. Laisser la synchronisation installer les composants SDK 35 si demandé.
4. Choisir **Build > Build Bundle(s) / APK(s) > Build APK(s)**.
5. L’APK se trouve dans `app/build/outputs/apk/debug/app-debug.apk`.
6. Copier l’APK sur le téléphone et l’ouvrir. Autoriser l’installation depuis cette source si Android le demande.

## Générer l’APK avec GitHub Actions
1. Créer un dépôt GitHub et y téléverser le contenu du projet.
2. Ouvrir **Actions**, choisir **Build Android APK**, puis **Run workflow**.
3. À la fin, télécharger l’artefact `WhatsAppPresenceMonitor-debug` et le décompresser : il contient `app-debug.apk`.

L’APK debug n’est pas une version Play Store signée pour publication. Une clé privée et une configuration de signature sont nécessaires pour une release distribuable.

## Compatibilité
Android 6.0 ou ultérieur ; cible API 35 ; Java 17 ; Android Gradle Plugin 8.7.3 ; Gradle 8.9.
