# Déclarations Play Console et étapes de publication

Règles Google Play consultées le 27/12/2026. Les réponses décrivent l'édition `play` du code ; les relire si l'application change.

## Contenu de l'application

| Rubrique | Réponse |
| --- | --- |
| Règles de confidentialité | https://github.com/Alfly-Alyx/AA-ContactMerger/blob/main/PRIVACY.md |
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

Pour passer d'une édition à l'autre sans désinstaller, donc sans perdre les réglages, Google Play doit signer l'application avec la clé commune (`CN=Alfly-Alyx`), et non avec une clé créée par Google.

- Dans Play Console, page de signature d'application, choisir **Changer de clé** puis fournir une copie de sa propre clé. La console fournit l'outil d'export (PEPK) et les instructions.
- **Contrôle obligatoire** : l'empreinte SHA-256 du certificat de signature d'application affichée par Play Console doit être
  `F7:C8:DB:89:AC:B0:DA:CB:8C:74:17:CA:74:BA:75:64:FF:8B:F2:11:2B:20:F6:8D:A4:37:F6:25:84:69:D8:32`.
  Sinon, ne pas publier.
- Ce choix n'est possible qu'avant la première publication en test ouvert ou en production.
- Google inscrit par défaut les nouvelles applications à une signature hybride avec des clés qu'il crée. La documentation consultée ne dit pas si elle est compatible avec une clé fournie : le contrôle de l'empreinte tranche.
- Google conseille une clé d'importation différente de la clé de signature. Ici, c'est la même au départ ; elle peut être remplacée ensuite dans Play Console.
- Conserver une copie de la clé hors du PC : sa perte empêcherait toute mise à jour de l'édition GitHub.

## Étapes de publication

1. Créer un compte développeur Google Play et faire vérifier son identité.
2. Publier d'abord la version 1.2 (ou suivante) sur GitHub : elle fait passer les téléphones de la clé de la 1.1 à la clé commune.
3. Lancer **Actions > Google Play bundle** et télécharger le fichier `.aab`.
4. Créer l'application dans Play Console, fournir la clé commune (voir ci-dessus), puis remplir la fiche et les déclarations.
5. Importer le `.aab` en test interne et contrôler l'empreinte, puis passer en test fermé.
6. Compte personnel créé après le 13/11/2023 : le test fermé doit réunir au moins 12 testeurs inscrits pendant 14 jours consécutifs avant de demander l'accès à la production.
7. Demander l'accès à la production, puis publier.

L'identifiant `aa.contactmerger` devient définitif au premier import. Google exige aussi que les noms de paquets soient enregistrés, avec leurs clés, pour la vérification des développeurs Android. L'édition GitHub garde la clé de la 1.1 pour Android 6 à 8 : prévoir de l'enregistrer aussi.

## Sources

- [Niveau d'API cible](https://support.google.com/googleplay/android-developer/answer/11926878?hl=en) : API 36 depuis le 31/08/2026
- [Mise à jour par Google Play uniquement](https://support.google.com/googleplay/android-developer/answer/16559646?hl=en)
- [Accès aux contacts](https://support.google.com/googleplay/android-developer/answer/16935362?hl=en)
- [Services au premier plan](https://support.google.com/googleplay/android-developer/answer/13392821?hl=en)
- [Tests obligatoires des comptes personnels](https://support.google.com/googleplay/android-developer/answer/14151465?hl=en)
- [Signature d'application Google Play](https://support.google.com/googleplay/android-developer/answer/9842756?hl=en)
- [Vérification des développeurs](https://support.google.com/googleplay/android-developer/answer/16984799?hl=en)
- [Images de la fiche](https://support.google.com/googleplay/android-developer/answer/9866151?hl=en)
