package cm.eureka.manageservice.entities;

import cm.eureka.manageservice.enums.CategoryOrigin;
import cm.eureka.manageservice.enums.Sexe;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.util.List;

@Entity
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
@Table(name = "acvg")
public class Acvg {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;  // Identifiant (PK)

    @Column(name = "firstname", nullable = false)
    private String firstname;  // Nom

    @Column(name = "lastname", nullable = false)
    private String lastname;  // Prénom

    @Column(name = "date_birth", nullable = false)
    private LocalDate dateBirth;  // Date de naissance

    @Column(name = "place_birth", nullable = false)
    private String placeBirth;  // Lieu de naissance

    @Enumerated(EnumType.STRING)
    @Column(name = "sexe", nullable = false)
    private Sexe sexe;  // Sexe (MASCULIN ou FEMININ)

    @Column(name = "corps", nullable = false)
    private String corps;  // Corps (ex: Armée de terre, Armée de l'air, etc.)

    @Column(name = "grade", nullable = false)
    private String grade;  // Grade militaire

    @Column(name = "numero_matricule", nullable = false, unique = true)
    private String numeroMatricule;  // Numéro matricule

    @Column(name = "region_origine", nullable = false)
    private String regionOrigine;  // Région d'origine

    @Column(name = "region_residence", nullable = false)
    private String regionResidence;  // Région de résidence

    @Column(name = "departement_residence", nullable = false)
    private String departementResidence;  // Département de résidence

    @ElementCollection
    @CollectionTable(name = "diplomes_civils", joinColumns = @JoinColumn(name = "acvg_id"))
    @Column(name = "diplome")
    private List<String> diplomesCivils;  // Diplômes civils

    @ElementCollection
    @CollectionTable(name = "diplomes_militaires", joinColumns = @JoinColumn(name = "acvg_id"))
    @Column(name = "diplome")
    private List<String> diplomesMilitaires;  // Diplômes militaires

    @ElementCollection
    @CollectionTable(name = "campagnes_operations", joinColumns = @JoinColumn(name = "acvg_id"))
    @Column(name = "campagne")
    private List<String> campagnesOperations;  // Campagnes ou opérations militaires

    @Column(name = "numero_acte_retraite")
    private String numeroActeRetraite;  // Numéro de l'acte de mise à la retraite

    @Column(name = "occupation")
    private String occupation;  // Occupation ou activité de reconversion/réinsertion

    @Column(name = "etat_sante")
    private String etatSante;  // État de santé

    @Enumerated(EnumType.STRING)
    @Column(name = "category_acvg", nullable = false)
    private CategoryOrigin categoryAcvg;  // Catégorie (ANCIEN_COMBATTANT, VICTIME_DE_GUERRE, MORT_EN_OPERATIONS)

    @Column(name = "date_death")
    private LocalDate dateDeath;  // Date de décès (si applicable)
}
