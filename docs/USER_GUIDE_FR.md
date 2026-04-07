# Guide Utilisateur — ATEJO

## 1. Présentation
ATEJO est une plateforme web destinée à la gestion des populations ACVG du MINDEF (SED/CAVG) :
- Anciens combattants (AC)
- Victimes de guerre (VG)
- Morts en opérations (MO)
- Suivi des décès et statistiques

L’application propose une authentification centralisée (Keycloak), un tableau de bord et des modules métier pour la création, la consultation, la mise à jour, la suppression, l’import/export et la recherche des dossiers.

## 2. Public visé et rôles
- Administrateur (admin) : accès complet, paramètres, statistiques, gestion de tous les dossiers.
- Opérateur (operator) : création/édition/suppression et consultation des dossiers selon son périmètre.
- Consultant (consultant) : consultation et export uniquement.

Remarque : le rôle effectif est déterminé par votre profil Keycloak. Après connexion, ATEJO adapte automatiquement les menus et actions disponibles.

## 3. Accès et connexion
1) Ouvrez votre navigateur récent (Chrome, Edge, Firefox).
2) Accédez à l’URL fournie par votre service informatique (ex. https://atejo.mindef.local).
3) Cliquez sur « Se connecter » si affiché, sinon vous êtes redirigé vers l’écran de connexion Keycloak.
4) Saisissez vos identifiants puis validez.

En cas d’oubli de mot de passe, utilisez « Mot de passe oublié » (si autorisé) ou contactez l’assistance.

## 4. Navigation générale
Après connexion, vous accédez au tableau de bord.

Zones principales :
- Menu latéral gauche : Aide, Paramètres (admin), Statistiques (admin), Déconnexion.
- Grille de raccourcis : Dossiers « Décès », « Anciens CMB », « Victimes de guerre », « Morts en opérations ».

Chaque module offre :
- Liste paginée avec filtres (ex. type d’enregistrement, région).
- Actions : Ajouter, Consulter, Modifier, Supprimer (selon votre rôle).
- Export/Import (selon module et droits).

## 5. Module « Victimes de guerre »
Accès : Tableau de bord → « Victime de guerre ».

Fonctions clés :
- Créer un dossier : bouton « Ajouter », renseignez les informations (identité, matricule, diplômes, campagnes/opérations, état de santé, décès, etc.), puis « Enregistrer ».
- Consulter/Modifier : depuis la liste, cliquez sur l’action « Voir/Éditer », modifiez les champs puis « Enregistrer ».
- Supprimer : action « Supprimer », confirmez. L’opération est définitive.
- Recherche/Filtre : utilisez la barre de recherche et les filtres (type, région, etc.).
- Pagination : naviguez avec les contrôles en bas de la liste.

Contraintes de saisie :
- Le nom complet et le matricule doivent être uniques (un contrôle empêche les doublons).
- Les formats de date sont au format local (JJ/MM/AAAA) ou ISO selon votre configuration.

## 6. Module « Anciens CMB (AC) »
Accès : Tableau de bord → « Anciens CMB ».

Fonctions clés (généralement similaires à « Victimes de guerre ») :
- Créer/Modifier/Consulter/Supprimer un dossier AC.
- Renseigner : identité, matricule, grade, corps, régions, diplômes (civils/militaires), campagnes/opérations, occupation, état de santé.

## 7. Module « Morts en opérations (MO) »
Accès : Tableau de bord → « Morts en opérations ».

Fonctions clés :
- Consultation et, selon rôle, création/édition/suppression.
- Renseignements spécifiques : date de décès, circonstances, rattachement dossier AC/VG le cas échéant.

## 8. Module « Décès »
Accès : Tableau de bord → « Décès ».

Fonctions clés :
- Liste et recherche des décès enregistrés.
- Lien contextuel vers la fiche concernée (AC/VG/MO), selon intégration disponible.

## 9. Statistiques (admin)
Accès : Menu latéral → « Statistiques » (réservé admin).

Fonctions clés :
- Indicateurs globaux : volumes par catégorie (AC/VG/MO), évolution temporelle, répartition par région/sexe/grade.
- Exports des agrégats au format standard (CSV/XLSX), si activé.

## 10. Import/Export
Selon vos droits et le module :
- Import Excel/CSV : utilisez le composant d’import, téléversez le fichier modèle complété. Contrôlez le pré‑affichage avant validation définitive.
- Export : depuis la liste, exportez les données filtrées (CSV/XLSX) pour analyse externe.

Bonnes pratiques :
- Utiliser le modèle de fichier fourni pour garantir l’ordre des colonnes et les formats.
- Vérifier les alertes d’incohérences (doublons de matricule, champs obligatoires manquants).

## 11. Recherche, filtres et pagination
- Recherche texte : par nom, matricule, etc.
- Filtres : type d’enregistrement, région de résidence/origine, statut (sélectionné, décès…).
- Pagination : sélectionnez la taille de page et naviguez entre pages.

Astuce : combinez filtres + recherche pour obtenir des listes ciblées, puis exportez le sous-ensemble.

## 12. Paramètres (admin)
- Gestion de certains paramètres d’affichage et de sécurité (selon configuration déployée).
- Accès restreint aux profils administrateurs.

## 13. Sécurité et sessions
- Authentification via Keycloak (SSO), sessions sécurisées.
- Les droits dépendent de votre rôle (« admin », « operator », « consultant »).
- En cas d’inactivité prolongée, vous pouvez être déconnecté automatiquement.

## 14. Déconnexion
Menu latéral → « Déconnexion ». Votre session est fermée et vous êtes redirigé vers l’écran de connexion.

## 15. Messages fréquents et résolution
- « Conflit / doublon matricule ou nom complet » : un dossier existe déjà avec ces informations. Corrigez puis réessayez.
- « Accès refusé » : votre rôle ne permet pas l’action. Contactez un administrateur si nécessaire.
- « Erreur réseau / indisponible » : réessayez plus tard. Si le problème persiste, prévenez l’assistance.

## 16. Bonnes pratiques
- Saisir des informations complètes et exactes (dates, régions, matricules).
- Mettre à jour les dossiers dès qu’un événement survient (ex. décès, changement d’affectation).
- Utiliser l’import pour les lots importants et contrôler les journaux d’erreurs.

## 17. Aide et support
- Page « Aide » dans le menu latéral.
- Support SED/CAVG : via le canal interne communiqué (e‑mail/ticket/numéro de service).

---
Version : 1.0 — Document destiné aux utilisateurs finaux d’ATEJO.

## 18. Prise en main rapide (scénario)
Objectif : créer un dossier « Victime de guerre », le modifier puis le rechercher.

Étapes :
1) Connexion : ouvrez l’URL ATEJO, connectez‑vous via Keycloak.
2) Accès module : Tableau de bord → « Victime de guerre ».
3) Création :
   - Cliquez sur « Ajouter ».
   - Renseignez au minimum : Nom complet, Matricule, Sexe, Date/Lieu de naissance, Région de résidence/origine, Grade, Type, État de santé.
   - Ajoutez les informations complémentaires si disponibles : Téléphone, Diplômes (civils/militaires), Campagne/opération, Occupation, Message et Date de décès (si applicable), Photo.
   - Enregistrez. Vous devez voir un message de succès. En cas de doublon (nom complet ou matricule), corrigez puis réessayez.
4) Édition :
   - Dans la liste, cliquez sur « Éditer », modifiez les champs, puis « Enregistrer ».
5) Suppression (optionnelle) :
   - Dans la liste, cliquez sur « Supprimer » puis confirmez.
6) Recherche & filtres :
   - Utilisez la recherche texte par nom/matricule et affinez avec les filtres (type, région, statut). Paginez si nécessaire.
7) Export (si disponible) :
   - Exportez les résultats filtrés vers CSV/XLSX pour exploitation externe.

Conseils :
- Saisir des informations cohérentes et complètes augmente la qualité des statistiques.
- Évitez les doublons de matricule et vérifiez l’orthographe des noms.

## 19. Captures d’écran
Les captures ci‑dessous illustrent les écrans clés. Remplacez les fichiers par vos propres captures dans `docs/images/`.

- Connexion Keycloak : ![Connexion](images/01_login.png)
- Tableau de bord : ![Tableau de bord](images/02_dashboard.png)
- Liste « Victimes de guerre » : ![Liste VG](images/03_vg_list.png)
- Formulaire « Ajouter » VG : ![Formulaire ajout VG](images/04_vg_form_add.png)
- Formulaire « Éditer » VG : ![Formulaire édition VG](images/05_vg_form_edit.png)
- Notification de succès : ![Succès](images/06_vg_toast_success.png)
- Filtres & pagination : ![Filtres](images/07_filters.png)
- Statistiques (admin) : ![Statistiques](images/08_stats.png)

Ajouter vos captures :
- Prenez des captures PNG (floutez les données sensibles si nécessaire).
- Nommez‑les selon la liste ci‑dessus et placez‑les dans `docs/images/`.
- Commitez les fichiers pour qu’ils s’affichent dans ce guide.
