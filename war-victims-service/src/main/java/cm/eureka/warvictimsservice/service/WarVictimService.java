package cm.eureka.warvictimsservice.service;

import cm.eureka.warvictimsservice.entities.WarVictim;
import cm.eureka.warvictimsservice.enums.RecordType;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public interface WarVictimService {
    WarVictim saveWarVictim(WarVictim warVictim);
    WarVictim getWarVictimById(Long id);
    void deleteWarVictim(Long id);
    List<WarVictim> getAllWarVictims();
    Page<WarVictim> getWarVictims(Pageable pageable);  // Ajout pour la pagination

    List<WarVictim> getLatestWarVictims();

    Optional<WarVictim> getWarVictimByFullname(String fullname);
    Optional<WarVictim> getWarVictimByFullnameAndRecordType(String fullname, RecordType recordType);
    Optional<WarVictim> getWarVictimByMatriculeAndRecordType(String matricule, RecordType recordType);
    Page<WarVictim> getDeceasedWarVictims(Pageable pageable);
    Optional<WarVictim> getWarVictimByMatricule(String matricule);

    Page<WarVictim> getWarVictimsByRecordType(RecordType record, Pageable pageable);
    Page<WarVictim> getWarVictimsByUsername(String username, Pageable pageable);
    Page<WarVictim> getWarVictimsByUserFullname(String userFullname, Pageable pageable);
    Page<WarVictim> getWarVictimsByResidenceRegion(String region, Pageable pageable);
    Page<WarVictim> getWarVictimsByRecordTypeAndRegion(RecordType recordType, String region, Pageable pageable);
    void importWarVictimsFromExcel(MultipartFile file, String recordType) throws IOException;

    ByteArrayResource exportWarVictimsToExcel(RecordType recordType) throws IOException;

    List<WarVictim> getLatestWarVictimsBySelectionStatusAndRecordTypeAndUsername(Boolean isSelected, RecordType recordType, String username);

    void saveSelectedProfile(Long profileId);

    Map<String, Object> getStatistics(LocalDate startDate, LocalDate endDate);

    Map<String, Object> getStatisticsUsername(LocalDate startDate, LocalDate endDate, String username);
}
