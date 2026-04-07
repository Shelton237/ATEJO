package cm.eureka.warvictimsservice.dto;

import cm.eureka.warvictimsservice.entities.WarVictim;
import cm.eureka.warvictimsservice.enums.RecordType;

import java.time.LocalDate;

/**
 * Lightweight representation of a war victim used for list endpoints that do not require
 * heavy LOB fields such as PDF documents. This prevents serialization errors caused by
 * lazy LOB streams while still exposing all information needed by the UI.
 */
public record WarVictimSummary(
        Long id,
        String fullname,
        LocalDate birthDate,
        String profession,
        String grade,
        String phoneNumber,
        String photoBase64,
        String type,
        LocalDate deathDate,
        String deathMessage,
        String residenceRegion,
        String residenceOrigin,
        String civilDiploma,
        String militaryDiploma,
        String campaignOrMilitaryOperation,
        String retirementActNumber,
        String occupationOrReconversionActivity,
        String healthStatus,
        String rejectionObservation,
        RecordType recordType,
        Boolean isDeath,
        Boolean isSelected,
        String username,
        String userFullname,
        String matricule,
        LocalDate dateOfRecord) {

    public static WarVictimSummary fromEntity(WarVictim victim) {
        return new WarVictimSummary(
                victim.getId(),
                victim.getFullname(),
                victim.getBirthDate(),
                victim.getProfession(),
                victim.getGrade(),
                victim.getPhoneNumber(),
                victim.getPhotoBase64(),
                victim.getType(),
                victim.getDeathDate(),
                victim.getDeathMessage(),
                victim.getResidenceRegion(),
                victim.getResidenceOrigin(),
                victim.getCivilDiploma(),
                victim.getMilitaryDiploma(),
                victim.getCampaignOrMilitaryOperation(),
                victim.getRetirementActNumber(),
                victim.getOccupationOrReconversionActivity(),
                victim.getHealthStatus(),
                victim.getRejectionObservation(),
                victim.getRecordType(),
                Boolean.TRUE.equals(victim.getIsDeath()),
                Boolean.TRUE.equals(victim.getIsSelected()),
                victim.getUsername(),
                victim.getUserFullname(),
                victim.getMatricule(),
                victim.getDateOfRecord()
        );
    }
}

