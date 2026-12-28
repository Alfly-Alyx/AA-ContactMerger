# Déclarations Play Console et étapes de publication

Règles Google Play consultées le 27/12/2026. Les relire si l'application change.

## Contenu de l'application

| Rubrique | Réponse |
| --- | --- |
| Règles de confidentialité | https://github.com/Alfly-Alyx/ContactMerger/blob/main/PRIVACY.md |
| Annonces | Non |
| Accès aux applications | Toutes les fonctionnalités sont accessibles sans identifiants |
| Sécurité des données | Aucune donnée collectée, aucune donnée partagée : les contacts sont traités uniquement sur l'appareil et l'application n'a pas l'autorisation `INTERNET` |
| Identifiant publicitaire | Non |
| Application d'actualités, de santé, financière, gouvernementale | Non |
| Classification du contenu | Questionnaire à remplir : utilitaire, aucun contenu sensible, aucune interaction entre utilisateurs |
| Public cible | À choisir par le développeur. 18 ans et plus évite les exigences propres aux enfants |

## Service au premier plan (`dataSync`)

Une déclaration est demandée pour les applications ciblant Android 14 et plus.

- **Cas d'utilisation** : traitement local, autre (*Local processing: other*).
- **Description** : « L'utilisateur touche "Analyser maintenant". L'application compare alors tous ses contacts sur l'appareil pour trouver les doublons, ce qui peut prendre plusieurs minutes. Une notification affiche la progression, et l'analyse peut être arrêtée depuis l'application. »
- **Conséquence d'une interruption** : « L'analyse est abandonnée, aucun doublon n'est proposé et l'utilisateur doit la relancer. Un report ferait attendre l'utilisateur devant un résultat qu'il vient de demander. »
- **Vidéo** : obligatoire (lien). Montrer l'ouverture de l'application, l'appui sur le bouton d'analyse, la notification de progression, puis le résultat. Utiliser des contacts fictifs.

## Accès aux contacts

`READ_CONTACTS` et `WRITE_CONTACTS` relèvent de la fonction principale de l'application.

- **À partir du 27/01/2027**, les applications ciblant Android 17 (API 37) ne peuvent demander `READ_CONTACTS` que si le sélecteur de contacts d'Android ne suffit pas, et doivent le déclarer. L'application cible l'API 36, mais Play Console peut présenter la déclaration.
- **Cas d'utilisation** : gestion des contacts.
- **Justification** : « ContactMerger recherche les doublons en comparant tous les contacts entre eux. Le sélecteur de contacts ne donne accès qu'aux contacts choisis un par un par l'utilisateur : il ne permet pas de trouver des doublons que l'utilisateur ne connaît pas. »
- **Plus tard**, pour les applications ciblant l'API 38, la modification des contacts passera par l'autorisation `MANAGE_CONTACTS`, elle aussi soumise à déclaration.

## Clé de signature : à régler avant la première publication

Pour passer d'un magasin à l'autre sans désinstaller, donc sans perdre les réglages, Google Play doit signer l'application avec la clé de ContactMerger (`CN=Alfly-Alyx`, la même dans tous les magasins et propre à cette application), et non avec une clé créée par Google.

- Dans Play Console, page de signature d'application, choisir **Changer de clé** puis fournir une copie de sa propre clé. La console fournit l'outil d'export (PEPK) et les instructions.
- **Contrôle obligatoire** : l'empreinte SHA-256 du certificat de signature d'application affichée par Play Console doit être
  `BB:00:A7:D0:8E:C2:E9:7F:A2:E0:2B:F0:4A:44:C6:7A:C7:5F:58:E3:D5:8D:F6:46:1A:55:82:FC:88:A1:F3:74`.
  Sinon, ne pas publier.
- Ce choix n'est possible qu'avant la première publication en test ouvert ou en production.
- Google inscrit par défaut les nouvelles applications à une signature hybride avec des clés qu'il crée. La documentation consultée ne dit pas si elle est compatible avec une clé fournie : le contrôle de l'empreinte tranche.
- Google conseille une clé d'importation différente de la clé de signature. Ici, c'est la même au départ ; elle peut être remplacée ensuite dans Play Console.
- Conserver une copie de la clé hors du PC : sa perte empêcherait toute mise à jour hors de Google Play et le passage d'un magasin à l'autre.

## Étapes de publication

1. Créer un compte développeur Google Play et faire vérifier son identité.
2. Utiliser la version 1.3 ou une suivante : c'est la première qui porte l'identifiant définitif. Les versions 1.0 à 1.2 sont des applications distinctes pour Android, à désinstaller.
3. Publier la version avec **Actions > Release**, puis télécharger le fichier `.aab` (artefact `google-play-bundle`) depuis la page de l'exécution.
4. Créer l'application dans Play Console, fournir la clé de ContactMerger (voir ci-dessus), puis remplir la fiche et les déclarations.
5. Importer le `.aab` en test interne et contrôler l'empreinte, puis passer en test fermé.
6. Compte personnel créé après le 13/11/2023 : le test fermé doit réunir au moins 12 testeurs inscrits pendant 14 jours consécutifs avant de demander l'accès à la production.
7. Demander l'accès à la production, puis publier.

L'identifiant `io.github.alfly_alyx.contactmerger` devient définitif au premier import. Google exige aussi que les noms de paquets soient enregistrés pour la vérification des développeurs Android.

## Sources

- [Niveau d'API cible](https://support.google.com/googleplay/android-developer/answer/11926878?hl=en) : API 36 depuis le 31/08/2026
- [Mise à jour par Google Play uniquement](https://support.google.com/googleplay/android-developer/answer/16559646?hl=en)
- [Accès aux contacts](https://support.google.com/googleplay/android-developer/answer/16935362?hl=en)
- [Services au premier plan](https://support.google.com/googleplay/android-developer/answer/13392821?hl=en)
- [Tests obligatoires des comptes personnels](https://support.google.com/googleplay/android-developer/answer/14151465?hl=en)
- [Signature d'application Google Play](https://support.google.com/googleplay/android-developer/answer/9842756?hl=en)
- [Vérification des développeurs](https://support.google.com/googleplay/android-developer/answer/16984799?hl=en)
- [Images de la fiche](https://support.google.com/googleplay/android-developer/answer/9866151?hl=en)
