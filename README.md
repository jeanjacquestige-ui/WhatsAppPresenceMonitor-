# WhatsApp Presence Monitor — Android (édition locale)

## Fonctions
- Ajouter un numéro camerounais au format +237 (9 chiffres après l'indicatif).
- Sélectionner un numéro directement depuis les contacts Android via le sélecteur système.
- Associer une étiquette d'opérateur Orange, MTN ou inconnu (choix manuel, non vérifié par l'application).
- Enregistrer manuellement une observation : En ligne, Hors ligne, Dernière présence visible ou Statut masqué/inconnu.
- Enregistrer date et heure localement et afficher la dernière observation.
- Recevoir une notification Android lorsqu'une observation est enregistrée.
- Partager/exporter l'historique au format texte CSV.

## Limite importante
Cette application ne détecte pas automatiquement la présence WhatsApp d'un contact. WhatsApp ne fournit pas d'API officielle permettant à une application tierce de lire le statut « en ligne » d'un contact ordinaire. L'utilisateur consulte lui-même WhatsApp et saisit ensuite son observation. Une notification signifie que l'observation a été enregistrée, pas que WhatsApp a été détecté automatiquement.

## Données et confidentialité
Les contacts saisis et les observations sont conservés localement dans les préférences privées de l'application. Le sélecteur de contacts Android est utilisé pour choisir un numéro sans demander un accès général au carnet d'adresses. Aucun serveur ni service distant n'est utilisé.

## Compilation
1. Ouvrir le dossier `WhatsAppPresenceMonitor` dans Android Studio.
2. Laisser Gradle effectuer la synchronisation.
3. Connecter un appareil Android ou démarrer un émulateur.
4. Cliquer sur Run.

Configuration : Android Gradle Plugin 8.6.1, compileSdk 35, minSdk 23, Java.
