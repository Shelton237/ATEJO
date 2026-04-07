package cm.eureka.warvictimsservice.dto;

import cm.eureka.warvictimsservice.entities.WarVictim;
import cm.eureka.warvictimsservice.enums.RecordType;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

public record WarVictimDetail(
        Long id,
        String fullname,
        LocalDate birthDate,
        String birthPlace,
        String gender,
        String profession,
        String grade,
        String phoneNumber,
        String photoBase64,
        String residenceRegion,
        String residenceOrigin,
        String civilDiploma,
        String militaryDiploma,
        String campaignOrMilitaryOperation,
        String retirementActNumber,
        String occupationOrReconversionActivity,
        String healthStatus,
        String deathMessage,
        LocalDate deathDate,
        String type,
        String rejectionObservation,
        RecordType recordType,
        Boolean isSelected,
        Boolean isDeath,
        String userFullname,
        String username,
        LocalDate dateOfRecord,
        List<DocumentAttachmentDto> documents
) {

    public static WarVictimDetail fromEntity(WarVictim warVictim) {
        List<DocumentAttachmentDto> attachmentDtos = warVictim.getDocuments() == null
                ? List.of()
                : warVictim.getDocuments()
                .stream()
                .map(DocumentAttachmentDto::fromEntity)
                .collect(Collectors.toList());

        return new WarVictimDetail(
                warVictim.getId(),
                warVictim.getFullname(),
                warVictim.getBirthDate(),
                warVictim.getBirthPlace(),
                warVictim.getGender(),
                warVictim.getProfession(),
                warVictim.getGrade(),
                warVictim.getPhoneNumber(),
                warVictim.getPhotoBase64(),
                warVictim.getResidenceRegion(),
                warVictim.getResidenceOrigin(),
                warVictim.getCivilDiploma(),
                warVictim.getMilitaryDiploma(),
                warVictim.getCampaignOrMilitaryOperation(),
                warVictim.getRetirementActNumber(),
                warVictim.getOccupationOrReconversionActivity(),
                warVictim.getHealthStatus(),
                warVictim.getDeathMessage(),
                warVictim.getDeathDate(),
                warVictim.getType(),
                warVictim.getRejectionObservation(),
                warVictim.getRecordType(),
                warVictim.getIsSelected(),
                warVictim.getIsDeath(),
                warVictim.getUserFullname(),
                warVictim.getUsername(),
                warVictim.getDateOfRecord(),
                attachmentDtos
        );
    }
}
