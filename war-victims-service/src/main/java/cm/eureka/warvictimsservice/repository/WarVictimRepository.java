package cm.eureka.warvictimsservice.repository;

import cm.eureka.warvictimsservice.entities.WarVictim;
import cm.eureka.warvictimsservice.enums.RecordType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface WarVictimRepository extends JpaRepository<WarVictim, Long> {
    // Recherche d'une victime par nom complet
    Optional<WarVictim> findByFullname(String fullname);

    // Recherche d'une victime par matricule
    Optional<WarVictim> findByMatricule(String matricule);

    // Vérification doublon dans une catégorie donnée
    Optional<WarVictim> findByFullnameAndRecordType(String fullname, RecordType recordType);
    Optional<WarVictim> findByMatriculeAndRecordType(String matricule, RecordType recordType);

    // Recherche de toutes les victimes décédées avec pagination
    Page<WarVictim> findByIsDeathTrueAndIsSelectedTrue(Pageable pageable);

    boolean existsByFullnameAndMatricule(String fullname, String matricule);

    // Nouvelle méthode pour récupérer tous les WarVictims d'un type donné sans pagination
    List<WarVictim> findByRecordType(RecordType recordType);

    // Méthode existante avec pagination si besoin
    Page<WarVictim> findByRecordTypeAndIsSelectedTrue(RecordType recordType, Pageable pageable);

    // Recherche avec pagination par username
    Page<WarVictim> findByUsername(String username, Pageable pageable);

    List<WarVictim> findByUsername(String username);

    // Recherche avec pagination par fullname
    Page<WarVictim> findByUserFullname(String userFullname, Pageable pageable);

    List<WarVictim> findByIsSelectedAndRecordTypeAndUsername(Boolean isSelected, RecordType recordType, String username);

    List<WarVictim> findByDateOfRecordBetween(LocalDate startDate, LocalDate endDate);

    List<WarVictim> findByDateOfRecordBefore(LocalDate endDate);

    List<WarVictim> findByDateOfRecordAfter(LocalDate startDate);

    List<WarVictim> findByUsernameAndDateOfRecordBefore(String username, LocalDate endDate);

    List<WarVictim> findByUsernameAndDateOfRecordAfter(String username, LocalDate startDate);

    List<WarVictim> findByUsernameAndDateOfRecordBetween(String username, LocalDate startDate, LocalDate endDate);

    // Recherche paginée par région de résidence (contient, insensible à la casse)
    Page<WarVictim> findByResidenceRegionContainingIgnoreCase(String region, Pageable pageable);

    // Recherche paginée par type d'enregistrement et région de résidence, uniquement les profils sélectionnés
    Page<WarVictim> findByRecordTypeAndResidenceRegionContainingIgnoreCaseAndIsSelectedTrue(RecordType recordType, String region, Pageable pageable);
}
