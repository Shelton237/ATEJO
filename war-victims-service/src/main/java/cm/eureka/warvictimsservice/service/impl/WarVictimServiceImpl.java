package cm.eureka.warvictimsservice.service.impl;

import cm.eureka.warvictimsservice.entities.WarVictim;
import cm.eureka.warvictimsservice.enums.RecordType;
import cm.eureka.warvictimsservice.repository.WarVictimRepository;
import cm.eureka.warvictimsservice.service.WarVictimService;
import lombok.RequiredArgsConstructor;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class WarVictimServiceImpl implements WarVictimService {

    private final WarVictimRepository warVictimRepository;

    @Override
    public WarVictim saveWarVictim(WarVictim warVictim) {
        return warVictimRepository.save(warVictim);
    }

    @Override
    @Transactional(readOnly = true)
    public WarVictim getWarVictimById(Long id) {
        return warVictimRepository.findById(id)
                .map(victim -> {
                    if (victim.getDocuments() != null) {
                        victim.getDocuments().size();
                    }
                    return victim;
                })
                .orElse(null);
    }

    @Override
    public void deleteWarVictim(Long id) {
        warVictimRepository.deleteById(id);
    }

    @Override
    public List<WarVictim> getAllWarVictims() {
        return warVictimRepository.findAll();
    }

    @Override
    public Page<WarVictim> getWarVictims(Pageable pageable) {
        return warVictimRepository.findAll(pageable);
    }

    @Override
    public List<WarVictim> getLatestWarVictims() {
        Pageable pageable = PageRequest.of(0, 10, Sort.by(Sort.Direction.DESC, "dateOfRecord"));
        return warVictimRepository.findAll(pageable).getContent();
    }

    @Override
    public Optional<WarVictim> getWarVictimByFullname(String fullname) {
        return warVictimRepository.findByFullname(fullname);
    }

    @Override
    public Optional<WarVictim> getWarVictimByFullnameAndRecordType(String fullname, RecordType recordType) {
        return warVictimRepository.findByFullnameAndRecordType(fullname, recordType);
    }

    @Override
    public Optional<WarVictim> getWarVictimByMatriculeAndRecordType(String matricule, RecordType recordType) {
        return warVictimRepository.findByMatriculeAndRecordType(matricule, recordType);
    }

    @Override
    public Optional<WarVictim> getWarVictimByMatricule(String matricule) {
        return warVictimRepository.findByMatricule(matricule);
    }

    @Override
    public Page<WarVictim> getWarVictimsByRecordType(RecordType recordType, Pageable pageable) {
        return warVictimRepository.findByRecordTypeAndIsSelectedTrue(recordType, pageable);
    }

    @Override
    public Page<WarVictim> getDeceasedWarVictims(Pageable pageable) {
        return warVictimRepository.findByIsDeathTrueAndIsSelectedTrue(pageable);
    }

    @Override
    public Page<WarVictim> getWarVictimsByUsername(String username, Pageable pageable) {
        return warVictimRepository.findByUsername(username, pageable);
    }

    @Override
    public Page<WarVictim> getWarVictimsByUserFullname(String userFullname, Pageable pageable) {
        return warVictimRepository.findByUserFullname(userFullname, pageable);
    }

    @Override
    public Page<WarVictim> getWarVictimsByResidenceRegion(String region, Pageable pageable) {
        return warVictimRepository.findByResidenceRegionContainingIgnoreCase(region, pageable);
    }

    @Override
    public Page<WarVictim> getWarVictimsByRecordTypeAndRegion(RecordType recordType, String region, Pageable pageable) {
        return warVictimRepository.findByRecordTypeAndResidenceRegionContainingIgnoreCaseAndIsSelectedTrue(recordType, region, pageable);
    }

    @Override
    public List<WarVictim> getLatestWarVictimsBySelectionStatusAndRecordTypeAndUsername(Boolean isSelected, RecordType recordType, String username) {
        // Implémenter le filtrage en fonction de ces critères
        return warVictimRepository.findByIsSelectedAndRecordTypeAndUsername(isSelected, recordType, username);
    }

    @Override
    public void saveSelectedProfile(Long profileId) {
        // Vérifie si l'ID du profil est valide
        if (profileId == null) {
            throw new IllegalArgumentException("L'ID du profil ne peut pas être nul.");
        }

        // Récupère le profil correspondant à l'ID fourni
        Optional<WarVictim> warVictimOpt = warVictimRepository.findById(profileId);

        // Vérifie si le profil existe
        if (!warVictimOpt.isPresent()) {
            throw new IllegalArgumentException("Le profil avec l'ID " + profileId + " est introuvable.");
        }

        // Récupère l'objet WarVictim
        WarVictim warVictim = warVictimOpt.get();

        // Applique les modifications nécessaires (par exemple, marquer comme sélectionné)
        warVictim.setIsSelected(true); // Assurez-vous que le champ `isSelected` existe dans la classe WarVictim

        // Sauvegarde les modifications en base de données
        warVictimRepository.save(warVictim);
    }

    @Override
    public Map<String, Object> getStatistics(LocalDate startDate, LocalDate endDate) {
        List<WarVictim> filteredWarVictims;

        // Gestion des cas où aucune date n'est spécifiée
        if (startDate == null && endDate == null) {
            // Retourner toutes les victimes
            filteredWarVictims = warVictimRepository.findAll();
        } else if (startDate == null) {
            // Filtrer jusqu'à endDate
            filteredWarVictims = warVictimRepository.findByDateOfRecordBefore(endDate);
        } else if (endDate == null) {
            // Filtrer à partir de startDate
            filteredWarVictims = warVictimRepository.findByDateOfRecordAfter(startDate);
        } else {
            // Filtrer entre startDate et endDate
            filteredWarVictims = warVictimRepository.findByDateOfRecordBetween(startDate, endDate);
        }

        // Calcul des statistiques sur la liste filtrée
        long totalVictims = filteredWarVictims.size();
        long deceasedVictims = filteredWarVictims.stream().filter(WarVictim::getIsDeath).count();
        long rejectedVictims = filteredWarVictims.stream().filter(wv -> !wv.getIsSelected()).count();

        Map<String, Long> victimsByGender = filteredWarVictims.stream()
                .collect(Collectors.groupingBy(WarVictim::getGender, Collectors.counting()));

        Map<String, Long> victimsByRecordType = filteredWarVictims.stream()
                .collect(Collectors.groupingBy(wv -> wv.getRecordType().getLabel(), Collectors.counting()));

        Map<String, Long> victimsByResidenceRegion = filteredWarVictims.stream()
                .collect(Collectors.groupingBy(WarVictim::getResidenceRegion, Collectors.counting()));

        // Retour des statistiques
        return Map.of(
                "totalVictims", totalVictims,
                "deceasedVictims", deceasedVictims,
                "rejectedVictims", rejectedVictims,
                "victimsByGender", victimsByGender,
                "victimsByRecordType", victimsByRecordType,
                "victimsByResidenceRegion", victimsByResidenceRegion
        );
    }

    @Override
    public Map<String, Object> getStatisticsUsername(LocalDate startDate, LocalDate endDate, String username) {
        List<WarVictim> filteredWarVictims;

        // Gestion des cas où aucune date n'est spécifiée
        if (startDate == null && endDate == null) {
            // Retourner toutes les victimes pour l'utilisateur
            filteredWarVictims = warVictimRepository.findByUsername(username);
        } else if (startDate == null) {
            // Filtrer jusqu'à endDate pour l'utilisateur
            filteredWarVictims = warVictimRepository.findByUsernameAndDateOfRecordBefore(username, endDate);
        } else if (endDate == null) {
            // Filtrer à partir de startDate pour l'utilisateur
            filteredWarVictims = warVictimRepository.findByUsernameAndDateOfRecordAfter(username, startDate);
        } else {
            // Filtrer entre startDate et endDate pour l'utilisateur
            filteredWarVictims = warVictimRepository.findByUsernameAndDateOfRecordBetween(username, startDate, endDate);
        }

        // Calcul des statistiques sur la liste filtrée
        long totalVictims = filteredWarVictims.size();
        long deceasedVictims = filteredWarVictims.stream().filter(WarVictim::getIsDeath).count();
        long rejectedVictims = filteredWarVictims.stream().filter(wv -> !wv.getIsSelected()).count();

        Map<String, Long> victimsByGender = filteredWarVictims.stream()
                .collect(Collectors.groupingBy(WarVictim::getGender, Collectors.counting()));

        Map<String, Long> victimsByRecordType = filteredWarVictims.stream()
                .collect(Collectors.groupingBy(wv -> wv.getRecordType().getLabel(), Collectors.counting()));

        Map<String, Long> victimsByResidenceRegion = filteredWarVictims.stream()
                .collect(Collectors.groupingBy(WarVictim::getResidenceRegion, Collectors.counting()));

        // Retour des statistiques
        return Map.of(
                "totalVictims", totalVictims,
                "deceasedVictims", deceasedVictims,
                "rejectedVictims", rejectedVictims,
                "victimsByGender", victimsByGender,
                "victimsByRecordType", victimsByRecordType,
                "victimsByResidenceRegion", victimsByResidenceRegion
        );
    }



    // New method for importing WarVictims from an Excel file with duplicate checking
    public void importWarVictimsFromExcel(MultipartFile file, String recordType) throws IOException {
        List<WarVictim> newWarVictims = new ArrayList<>();

        try (InputStream inputStream = file.getInputStream(); Workbook workbook = new XSSFWorkbook(inputStream)) {
            Sheet sheet = workbook.getSheetAt(0);

            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row == null) continue;

                String fullname = getStringCellValue(row.getCell(1));
                String matricule = getStringCellValue(row.getCell(6));

                // Check if the record already exists based on fullname and matricule
                boolean exists = warVictimRepository.existsByFullnameAndMatricule(fullname, matricule);
                if (exists) {
                    continue; // Skip this record if it already exists in the database
                }

                // Create a new WarVictim object and populate its fields
                WarVictim warVictim = new WarVictim();
                warVictim.setFullname(fullname);
                warVictim.setMatricule(matricule);
                warVictim.setBirthDate(getDateCellValue(row.getCell(2)));
                warVictim.setBirthPlace(getStringCellValue(row.getCell(3)));
                warVictim.setGender(getStringCellValue(row.getCell(4)));
                warVictim.setProfession(getStringCellValue(row.getCell(5)));
                warVictim.setResidenceRegion(getStringCellValue(row.getCell(7)));
                warVictim.setResidenceOrigin(getStringCellValue(row.getCell(8)));
                warVictim.setCivilDiploma(getStringCellValue(row.getCell(9)));
                warVictim.setMilitaryDiploma(getStringCellValue(row.getCell(10)));
                warVictim.setCampaignOrMilitaryOperation(getStringCellValue(row.getCell(11)));
                warVictim.setRetirementActNumber(getStringCellValue(row.getCell(12)));
                warVictim.setOccupationOrReconversionActivity(getStringCellValue(row.getCell(13)));
                warVictim.setHealthStatus(getStringCellValue(row.getCell(14)));
                warVictim.setDeathMessage(getStringCellValue(row.getCell(15)));
                warVictim.setDeathDate(getDateCellValue(row.getCell(16)));
                warVictim.setType(getStringCellValue(row.getCell(17)));
                warVictim.setGrade(getStringCellValue(row.getCell(18)));
                warVictim.setRecordType(RecordType.valueOf(recordType));
                warVictim.setIsDeath(row.getCell(20) != null && row.getCell(20).getCellType() == CellType.BOOLEAN && row.getCell(20).getBooleanCellValue());
                warVictim.setUsername(getStringCellValue(row.getCell(21)));
                warVictim.setUserFullname(getStringCellValue(row.getCell(22)));
                // Add to list of new victims if it's not a duplicate
                newWarVictims.add(warVictim);
            }

            // Save all non-duplicate WarVictim records in bulk
            warVictimRepository.saveAll(newWarVictims);
        }
    }

    // Helper method to safely get String cell values
    private String getStringCellValue(Cell cell) {
        return cell != null && cell.getCellType() == CellType.STRING ? cell.getStringCellValue() : null;
    }

    // Helper method to safely parse dates
    private LocalDate getDateCellValue(Cell cell) {
        if (cell != null && cell.getCellType() == CellType.STRING) {
            try {
                return LocalDate.parse(cell.getStringCellValue());
            } catch (DateTimeParseException e) {
                // Handle the parsing error (e.g., log it or throw an exception)
                System.err.println("Date parsing error: " + e.getMessage());
            }
        }
        return null; // Return null if not parsable or not a string cell
    }

    public ByteArrayResource exportWarVictimsToExcel(RecordType recordType) throws IOException {
        String[] columns = {"ID", "Nom complet", "Date de naissance", "Lieu de naissance", "Genre", "Profession",
                "Matricule", "Région de résidence", "Origine de résidence", "Diplôme civil",
                "Diplôme militaire", "Campagne ou opération militaire", "Numéro d'acte de retraite",
                "Activité d'occupation ou de reconversion", "État de santé", "Message de décès",
                "Date de décès", "Type", "Grade", "Type d'enregistrement", "Est décédé",
                "Date d'enregistrement", "Utilisateur", "Opérateur de saisie"};

        String sheetName = switch (recordType) {
            case VICTIME_DE_GUERRE -> "Victimes de guerre";
            case ANCIEN_COMBATTANT -> "Anciens combattants";
            case MORT_EN_OPERATIONS -> "Morts en opérations";
        };

        try (Workbook workbook = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Sheet sheet = workbook.createSheet(sheetName);

            Row headerRow = sheet.createRow(0);
            for (int i = 0; i < columns.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(columns[i]);
            }
            // Ajout d'un en-tête supplémentaire pour le contact téléphonique
            headerRow.createCell(24).setCellValue("Contact téléphonique");

            List<WarVictim> warVictims = warVictimRepository.findByRecordType(recordType);
            int rowIdx = 1;
            for (WarVictim warVictim : warVictims) {
                Row row = sheet.createRow(rowIdx++);
                row.createCell(0).setCellValue(warVictim.getId());
                row.createCell(1).setCellValue(warVictim.getFullname());
                row.createCell(2).setCellValue(warVictim.getBirthDate() != null ? warVictim.getBirthDate().toString() : "");
                row.createCell(3).setCellValue(warVictim.getBirthPlace());
                row.createCell(4).setCellValue(warVictim.getGender());
                row.createCell(5).setCellValue(warVictim.getProfession());
                row.createCell(6).setCellValue(warVictim.getMatricule());
                row.createCell(7).setCellValue(warVictim.getResidenceRegion());
                row.createCell(8).setCellValue(warVictim.getResidenceOrigin());
                row.createCell(9).setCellValue(warVictim.getCivilDiploma());
                row.createCell(10).setCellValue(warVictim.getMilitaryDiploma());
                row.createCell(11).setCellValue(warVictim.getCampaignOrMilitaryOperation());
                row.createCell(12).setCellValue(warVictim.getRetirementActNumber());
                row.createCell(13).setCellValue(warVictim.getOccupationOrReconversionActivity());
                row.createCell(14).setCellValue(warVictim.getHealthStatus());
                row.createCell(15).setCellValue(warVictim.getDeathMessage());
                row.createCell(16).setCellValue(warVictim.getDeathDate() != null ? warVictim.getDeathDate().toString() : "");
                row.createCell(17).setCellValue(warVictim.getType());
                row.createCell(18).setCellValue(warVictim.getGrade());
                row.createCell(19).setCellValue(warVictim.getRecordType().name());
                row.createCell(20).setCellValue(warVictim.getIsDeath() != null ? warVictim.getIsDeath().toString() : "");
                row.createCell(21).setCellValue(warVictim.getDateOfRecord() != null ? warVictim.getDateOfRecord().toString() : "");
                row.createCell(22).setCellValue(warVictim.getUsername());
                row.createCell(23).setCellValue(warVictim.getUserFullname());
                row.createCell(24).setCellValue(warVictim.getPhoneNumber());
            }

            workbook.write(out);
            return new ByteArrayResource(out.toByteArray());
        }
    }

}
