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

## Étapes de publication

1. Créer un compte développeur Google Play et faire vérifier son identité.
2. Créer la clé d'importation et les quatre secrets `PLAY_UPLOAD_*` (voir le README). Ne pas réutiliser la clé de l'édition GitHub : son certificat est « Android Debug ».
3. Lancer **Actions > Google Play bundle** et télécharger le fichier `.aab`.
4. Créer l'application dans Play Console, garder la signature d'application Google Play, puis remplir la fiche et les déclarations ci-dessus.
5. Importer le `.aab` en test interne, puis en test fermé.
6. Compte personnel créé après le 13/11/2023 : le test fermé doit réunir au moins 12 testeurs inscrits pendant 14 jours consécutifs avant de demander l'accès à la production.
7. Demander l'accès à la production, puis publier.

L'identifiant `aa.contactmerger` devient définitif au premier import. Google exige aussi que les noms de paquets soient enregistrés pour la vérification des développeurs Android. L'édition GitHub utilise le même identifiant avec une autre clé : prévoir l'enregistrement de cette seconde clé.

## Sources

- [Niveau d'API cible](https://support.google.com/googleplay/android-developer/answer/11926878?hl=en) : API 36 depuis le 31/08/2026
- [Mise à jour par Google Play uniquement](https://support.google.com/googleplay/android-developer/answer/16559646?hl=en)
- [Accès aux contacts](https://support.google.com/googleplay/android-developer/answer/16935362?hl=en)
- [Services au premier plan](https://support.google.com/googleplay/android-developer/answer/13392821?hl=en)
- [Tests obligatoires des comptes personnels](https://support.google.com/googleplay/android-developer/answer/14151465?hl=en)
- [Signature d'application Google Play](https://support.google.com/googleplay/android-developer/answer/9842756?hl=en)
- [Vérification des développeurs](https://support.google.com/googleplay/android-developer/answer/16984799?hl=en)
- [Images de la fiche](https://support.google.com/googleplay/android-developer/answer/9866151?hl=en)
