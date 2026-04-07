package cm.eureka.warvictimsservice.entities;

import cm.eureka.warvictimsservice.enums.RecordType;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "war_victims",
        indexes = {
                @Index(name = "idx_war_victims_username", columnList = "username"),
                @Index(name = "idx_war_victims_record_type", columnList = "record_type")
        })
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class WarVictim {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull
    @Size(min = 1, max = 255)
    private String fullname;

    @Column(name = "birth_date")
    private LocalDate birthDate;

    @Size(max = 255)
    @Column(name = "birth_place")
    private String birthPlace;

    @Size(max = 50)
    private String gender;

    @Size(max = 255)
    private String profession;

    @Size(max = 50)
    private String matricule;

    @Column(name = "photo_base64", columnDefinition = "TEXT")
    private String photoBase64;

    @Size(max = 50)
    @Column(name = "phone_number")
    private String phoneNumber;

    @Size(max = 255)
    @Column(name = "residence_region")
    private String residenceRegion;

    @Size(max = 255)
    @Column(name = "residence_origin")
    private String residenceOrigin;

    @Size(max = 255)
    @Column(name = "civil_diploma")
    private String civilDiploma;

    @Size(max = 255)
    @Column(name = "military_diploma")
    private String militaryDiploma;

    @Size(max = 255)
    @Column(name = "campaign_or_military_operation")
    private String campaignOrMilitaryOperation;

    @Size(max = 255)
    @Column(name = "retirement_act_number")
    private String retirementActNumber;

    @Size(max = 255)
    @Column(name = "occupation_or_reconversion_activity")
    private String occupationOrReconversionActivity;

    @Size(max = 255)
    @Column(name = "health_status")
    private String healthStatus;

    @Size(max = 255)
    @Column(name = "death_message")
    private String deathMessage;

    @Column(name = "death_date")
    private LocalDate deathDate;

    @Size(max = 50)
    private String type;

    @Size(max = 255)
    @Column(name = "rejection_observation")
    private String rejectionObservation;

    @Size(max = 255)
    private String grade;

    @Enumerated(EnumType.STRING)
    @Column(name = "record_type", nullable = false)
    private RecordType recordType;

    @Column(name = "is_selected", nullable = false)
    private Boolean isSelected = false;

    @Column(name = "is_death", nullable = false)
    private Boolean isDeath = false;

    @Size(max = 255)
    @Column(name = "user_fullname")
    private String userFullname;

    @NotNull
    @Size(max = 50)
    @Column(name = "username", nullable = false)
    private String username;

    @Column(name = "date_of_record", nullable = false, updatable = false)
    private LocalDate dateOfRecord;

    @ElementCollection(fetch = FetchType.LAZY)
    @CollectionTable(name = "war_victim_documents", joinColumns = @JoinColumn(name = "war_victim_id"))
    @Builder.Default
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private List<DocumentAttachment> documents = new ArrayList<>();

    @PrePersist
    protected void onCreate() {
        if (dateOfRecord == null) {
            dateOfRecord = LocalDate.now();
        }
        if (isSelected == null) {
            isSelected = false;
        }
        if (isDeath == null) {
            isDeath = false;
        }
    }
}
