package cm.eureka.warvictimsservice.web;

import cm.eureka.warvictimsservice.dto.WarVictimDetail;
import cm.eureka.warvictimsservice.dto.WarVictimSummary;
import cm.eureka.warvictimsservice.entities.WarVictim;
import cm.eureka.warvictimsservice.enums.RecordType;
import cm.eureka.warvictimsservice.helper.HttpResponse;
import cm.eureka.warvictimsservice.service.WarVictimService;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpHeaders;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;
import org.apache.http.HttpStatus;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.net.URI;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/war-victims")
@RequiredArgsConstructor
public class WarVictimController {

    private final WarVictimService warVictimService;

    @PostMapping
    public ResponseEntity<HttpResponse> createWarVictim(@Valid @RequestBody WarVictim warVictim) {
        try {
            String fullname = warVictim.getFullname();
            String matricule = warVictim.getMatricule();
            RecordType recordType = warVictim.getRecordType();

            Optional<WarVictim> warVictimWithSameFullname = warVictimService.getWarVictimByFullnameAndRecordType(fullname, recordType);
            Optional<WarVictim> warVictimWithSameMatricule = (matricule != null && !matricule.isBlank())
                    ? warVictimService.getWarVictimByMatriculeAndRecordType(matricule, recordType)
                    : Optional.empty();

            if (warVictimWithSameFullname.isPresent() || warVictimWithSameMatricule.isPresent()) {
                return ResponseEntity.status(HttpStatus.SC_CONFLICT).body(
                        HttpResponse.builder()
                                .timeStamp(LocalDateTime.now().toString())
                                .message("Le nom complet ou le matricule est déjà associé à un autre enregistrement. Veuillez vérifier les informations saisies.")
                                .statusCode(HttpStatus.SC_CONFLICT)
                                .build()
                );
            }

            WarVictim newWarVictim = warVictimService.saveWarVictim(warVictim);
            URI location = ServletUriComponentsBuilder
                    .fromCurrentRequest()
                    .path("/{id}")
                    .buildAndExpand(newWarVictim.getId())
                    .toUri();

            return ResponseEntity.created(location).body(
                    HttpResponse.builder()
                            .timeStamp(LocalDateTime.now().toString())
                            .data(Map.of("warVictim", newWarVictim))
                            .message("La victime de guerre a été créée avec succès.")
                            .statusCode(HttpStatus.SC_CREATED)
                            .build()
            );
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.SC_INTERNAL_SERVER_ERROR).body(
                    HttpResponse.builder()
                            .timeStamp(LocalDateTime.now().toString())
                            .message(e.getMessage())
                            .statusCode(HttpStatus.SC_INTERNAL_SERVER_ERROR)
                            .build()
            );
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<HttpResponse> updateWarVictim(
            @PathVariable Long id,
            @Valid @RequestBody WarVictim warVictim) {
        try {
            // Vérifier si l'entité à mettre à jour existe
            Optional<WarVictim> existingWarVictim = Optional.ofNullable(warVictimService.getWarVictimById(id));
            if (existingWarVictim.isEmpty()) {
                return ResponseEntity.status(HttpStatus.SC_NOT_FOUND).body(
                        HttpResponse.builder()
                                .timeStamp(LocalDateTime.now().toString())
                                .message("La victime de guerre avec l'ID " + id + " n'existe pas.")
                                .statusCode(HttpStatus.SC_NOT_FOUND)
                                .build()
                );
            }

            // Préserver les champs internes non modifiables par l'agent
            WarVictim existing = existingWarVictim.get();
            warVictim.setId(id);
            warVictim.setIsSelected(existing.getIsSelected());
            warVictim.setRejectionObservation(existing.getRejectionObservation());
            warVictim.setDateOfRecord(existing.getDateOfRecord());
            WarVictim updatedWarVictim = warVictimService.saveWarVictim(warVictim);

            return ResponseEntity.ok(
                    HttpResponse.builder()
                            .timeStamp(LocalDateTime.now().toString())
                            .data(Map.of("warVictim", updatedWarVictim))
                            .message("La victime de guerre a été mise à jour avec succès.")
                            .statusCode(HttpStatus.SC_OK)
                            .build()
            );

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.SC_INTERNAL_SERVER_ERROR).body(
                    HttpResponse.builder()
                            .timeStamp(LocalDateTime.now().toString())
                            .message(e.getMessage())
                            .statusCode(HttpStatus.SC_INTERNAL_SERVER_ERROR)
                            .build()
            );
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<HttpResponse> getWarVictimById(@PathVariable Long id) {
        try {
            System.out.println("Request for WarVictim with ID: " + id);

            // Récupérer le profil de victime de guerre par ID
            WarVictim warVictim = warVictimService.getWarVictimById(id);

            // Vérifie si l'entité existe et retourne 404 si ce n'est pas le cas
            if (warVictim == null) {
                return ResponseEntity.status(HttpStatus.SC_NOT_FOUND).body(
                        HttpResponse.builder()
                                .timeStamp(LocalDateTime.now().toString())
                                .message("WarVictim with ID " + id + " not found")
                                .statusCode(HttpStatus.SC_NOT_FOUND)
                                .build()
                );
            }

            // Retourne un DTO enrichi (documents sans payload)
            WarVictimDetail detail = WarVictimDetail.fromEntity(warVictim);

            return ResponseEntity.ok().body(HttpResponse.builder()
                    .data(Map.of("warVictim", detail))
                    .timeStamp(LocalDateTime.now().toString())
                    .message("WarVictim fetched successfully")
                    .statusCode(HttpStatus.SC_OK)
                    .build()
            );

        } catch (Exception e) {
            // Gère toute autre exception non anticipée avec un code 500
            return ResponseEntity.status(HttpStatus.SC_INTERNAL_SERVER_ERROR).body(
                    HttpResponse.builder()
                            .timeStamp(LocalDateTime.now().toString())
                            .message("An error occurred while fetching the WarVictim: " + e.getMessage())
                            .statusCode(HttpStatus.SC_INTERNAL_SERVER_ERROR)
                            .build()
            );
        }
    }

    // RESTful endpoint
    @DeleteMapping("/{id}")
    public ResponseEntity<HttpResponse> deleteWarVictim(@PathVariable Long id) {
        try {
            // Vérifie si la victime de guerre existe avant de supprimer
            WarVictim warVictim = warVictimService.getWarVictimById(id);
            if (warVictim == null) {
                return ResponseEntity.status(HttpStatus.SC_NOT_FOUND).body(
                        HttpResponse.builder()
                                .timeStamp(LocalDateTime.now().toString())
                                .message("WarVictim with ID " + id + " not found")
                                .statusCode(HttpStatus.SC_NOT_FOUND)
                                .build()
                );
            }

            // Supprime la victime de guerre
            warVictimService.deleteWarVictim(id);

            // Retourne une réponse de succès avec un statut 200 (OK) et un message
            return ResponseEntity.ok(
                    HttpResponse.builder()
                            .timeStamp(LocalDateTime.now().toString())
                            .message("WarVictim with ID " + id + " deleted successfully")
                            .statusCode(HttpStatus.SC_OK)
                            .build()
            );

        } catch (Exception e) {
            // Gère toute autre exception avec un code 500
            return ResponseEntity.status(HttpStatus.SC_INTERNAL_SERVER_ERROR).body(
                    HttpResponse.builder()
                            .timeStamp(LocalDateTime.now().toString())
                            .message("An error occurred while deleting the WarVictim: " + e.getMessage())
                            .statusCode(HttpStatus.SC_INTERNAL_SERVER_ERROR)
                            .build()
            );
        }
    }



    @GetMapping
    public List<WarVictim> getAllWarVictims() {
        return warVictimService.getAllWarVictims();
    }

    @GetMapping("/latest-victims/{recordType}")
    public ResponseEntity<HttpResponse> getLatestWarVictims(@PathVariable String recordType,
                                                            @RequestParam(required = false) String username) {
        try {
            // Convertir le recordType en enum
            RecordType recordTypeEnum;
            try {
                recordTypeEnum = RecordType.valueOf(recordType.toUpperCase());
            } catch (IllegalArgumentException e) {
                return ResponseEntity.badRequest().body(
                        HttpResponse.builder()
                                .timeStamp(LocalDateTime.now().toString())
                                .message("Type d'enregistrement invalide. Utilisez 'rejected' ou 'selected'.")
                                .statusCode(HttpStatus.SC_BAD_REQUEST)
                                .build()
                );
            }

            // Récupérer les victimes en fonction du recordType et éventuellement du username
            List<WarVictim> warVictims =
                    warVictimService.getLatestWarVictimsBySelectionStatusAndRecordTypeAndUsername(
                            false, recordTypeEnum, username);

            // On convertit en DTO légers pour éviter la sérialisation des champs LOB
            List<WarVictimSummary> summaries = warVictims.stream()
                    .map(WarVictimSummary::fromEntity)
                    .toList();

            // Si des victimes sont trouvées, retourner une réponse avec les données
            return ResponseEntity.ok().body(
                    HttpResponse.builder()
                            .data(Map.of("warVictims", summaries))
                            .timeStamp(LocalDateTime.now().toString())
                            .message("Les victimes de guerre ont été récupérées avec succès.")
                            .statusCode(HttpStatus.SC_OK)
                            .build()
            );
        } catch (Exception e) {
            // En cas d'erreur, retourner une réponse avec code HTTP 500
            return ResponseEntity.status(HttpStatus.SC_INTERNAL_SERVER_ERROR).body(
                    HttpResponse.builder()
                            .timeStamp(LocalDateTime.now().toString())
                            .message("Une erreur est survenue lors de la récupération des victimes de guerre : " + e.getMessage())
                            .statusCode(HttpStatus.SC_INTERNAL_SERVER_ERROR)
                            .build()
            );
        }
    }

    @GetMapping("/paginated")
    public ResponseEntity<HttpResponse> getWarVictims(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam RecordType record) {  // Ajout de record comme paramètre optionnel
        Pageable pageable = PageRequest.of(page, size);

        // Appel du service avec le filtre recordType
        Page<WarVictim> warVictimsPage;
        if (record != null) {
            warVictimsPage = warVictimService.getWarVictimsByRecordType(record, pageable);
        } else {
            warVictimsPage = warVictimService.getWarVictims(pageable);
        }

        return ResponseEntity.ok().body(HttpResponse.builder()
                .data(Map.of(
                        "warVictims", warVictimsPage.getContent(),
                        "totalPages", warVictimsPage.getTotalPages(),
                        "totalElements", warVictimsPage.getTotalElements(),
                        "currentPage", warVictimsPage.getNumber()
                ))
                .timeStamp(LocalDateTime.now().toString())
                .message("War victims fetched successfully")
                .statusCode(HttpStatus.SC_OK)
                .build()
        );
    }

    // Variante de l'endpoint paginé activée quand le paramètre "region" est présent
    @GetMapping(value = "/paginated", params = {"region"})
    public ResponseEntity<HttpResponse> getWarVictimsByRegionFilter(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam String region,
            @RequestParam(required = false) RecordType record) {
        Pageable pageable = PageRequest.of(page, size);

        Page<WarVictim> warVictimsPage = (record != null)
                ? warVictimService.getWarVictimsByRecordTypeAndRegion(record, region.trim(), pageable)
                : warVictimService.getWarVictimsByResidenceRegion(region.trim(), pageable);

        return ResponseEntity.ok().body(HttpResponse.builder()
                .data(Map.of(
                        "warVictims", warVictimsPage.getContent(),
                        "totalPages", warVictimsPage.getTotalPages(),
                        "totalElements", warVictimsPage.getTotalElements(),
                        "currentPage", warVictimsPage.getNumber()
                ))
                .timeStamp(LocalDateTime.now().toString())
                .message("War victims fetched successfully (region filter)")
                .statusCode(HttpStatus.SC_OK)
                .build()
        );
    }


    @GetMapping("/paginated/by-region")
    public ResponseEntity<HttpResponse> getWarVictimsByRegion(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam String region,
            @RequestParam(required = false) RecordType record) {
        Pageable pageable = PageRequest.of(page, size);

        Page<WarVictim> warVictimsPage;
        if (record != null) {
            warVictimsPage = warVictimService.getWarVictimsByRecordTypeAndRegion(record, region.trim(), pageable);
        } else {
            warVictimsPage = warVictimService.getWarVictimsByResidenceRegion(region.trim(), pageable);
        }

        return ResponseEntity.ok().body(HttpResponse.builder()
                .data(Map.of(
                        "warVictims", warVictimsPage.getContent(),
                        "totalPages", warVictimsPage.getTotalPages(),
                        "totalElements", warVictimsPage.getTotalElements(),
                        "currentPage", warVictimsPage.getNumber()
                ))
                .timeStamp(LocalDateTime.now().toString())
                .message("War victims by region fetched successfully")
                .statusCode(HttpStatus.SC_OK)
                .build()
        );
    }


    // New endpoint to get the ten most recent WarVictim records

    @GetMapping("/deceased/paginated")
    public ResponseEntity<HttpResponse> getDeceasedWarVictims(@RequestParam(defaultValue = "0") int page,
                                                              @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<WarVictim> deceasedWarVictimsPage = warVictimService.getDeceasedWarVictims(pageable);

        return ResponseEntity.ok().body(HttpResponse.builder()
                .data(Map.of(
                        "warVictims", deceasedWarVictimsPage.getContent(),
                        "totalPages", deceasedWarVictimsPage.getTotalPages(),
                        "totalElements", deceasedWarVictimsPage.getTotalElements(),
                        "currentPage", deceasedWarVictimsPage.getNumber()
                ))
                .timeStamp(LocalDateTime.now().toString())
                .message("Deceased war victims fetched successfully")
                .statusCode(HttpStatus.SC_OK)
                .build()
        );
    }

    @GetMapping("/export/excel")
    public ResponseEntity<ByteArrayResource> exportWarVictimsToExcel(@RequestParam RecordType recordType) {
        try {
            ByteArrayResource resource = warVictimService.exportWarVictimsToExcel(recordType);
            HttpHeaders headers = new HttpHeaders();
            headers.add("Content-Disposition", "attachment; filename=" + recordType.name().toLowerCase() + ".xlsx");

            return ResponseEntity.ok()
                    .headers(headers)
                    .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                    .body(resource);
        } catch (IOException e) {
            return ResponseEntity.status(HttpStatus.SC_INTERNAL_SERVER_ERROR).build();
        }
    }

    // Endpoint to import data from Excel
    @PostMapping("/import/excel")
    public ResponseEntity<HttpResponse> importFromExcel(@RequestParam("file") MultipartFile file, @RequestParam("recordType") String recordType) {
        try {
            // Call the service method with the file and record type
            warVictimService.importWarVictimsFromExcel(file, recordType);

            // Return a successful response
            return ResponseEntity.ok(HttpResponse.builder()
                    .timeStamp(LocalDateTime.now().toString())
                    .message("Data imported successfully for record type: " + recordType)
                    .statusCode(HttpStatus.SC_OK) // Using HttpStatus.OK.value() for status code
                    .build()
            );
        } catch (IOException e) {
            // Handle any IOException that occurs
            return ResponseEntity.status(HttpStatus.SC_INTERNAL_SERVER_ERROR).body(HttpResponse.builder()
                    .timeStamp(LocalDateTime.now().toString())
                    .message("Failed to import data: " + e.getMessage())
                    .statusCode(HttpStatus.SC_INTERNAL_SERVER_ERROR) // Using HttpStatus.INTERNAL_SERVER_ERROR.value()
                    .build()
            );
        }
    }
    @GetMapping("/statistics/{username}")
    public ResponseEntity<HttpResponse> getStatistics(
            @PathVariable String username,
            @RequestParam(required = false) LocalDate startDate,
            @RequestParam(required = false) LocalDate endDate) {
        try {
            // Appel du service pour obtenir les statistiques
            Map<String, Object> statistics = warVictimService.getStatisticsUsername(startDate, endDate, username);

            // Message personnalisé pour l'utilisateur
            String userMessage = "Les statistiques des victimes ont été récupérées avec succès pour l'utilisateur : " + username + ".";

            // Retourner les statistiques
            return ResponseEntity.ok(HttpResponse.builder()
                    .data(statistics)
                    .timeStamp(LocalDateTime.now().toString())
                    .message(userMessage)
                    .statusCode(HttpStatus.SC_OK)
                    .build());
        } catch (Exception e) {
            // Gestion des erreurs avec mention du username
            String errorMessage = "Une erreur est survenue pour l'utilisateur : " + username + ". Détails : " + e.getMessage();

            return ResponseEntity.status(HttpStatus.SC_INTERNAL_SERVER_ERROR).body(
                    HttpResponse.builder()
                            .timeStamp(LocalDateTime.now().toString())
                            .message(errorMessage)
                            .statusCode(HttpStatus.SC_INTERNAL_SERVER_ERROR)
                            .build());
        }
    }

    @GetMapping("/statistics")
    public ResponseEntity<HttpResponse> getStatistics(
            @RequestParam(required = false) LocalDate startDate,
            @RequestParam(required = false) LocalDate endDate) {
        try {
            // Appel du service pour obtenir les statistiques
            Map<String, Object> statistics = warVictimService.getStatistics(startDate, endDate);

            // Retourner les statistiques
            return ResponseEntity.ok(HttpResponse.builder()
                    .data(statistics)
                    .timeStamp(LocalDateTime.now().toString())
                    .message("Les statistiques des victimes ont été récupérées avec succès.")
                    .statusCode(HttpStatus.SC_OK)
                    .build());
        } catch (Exception e) {
            // Gestion des erreurs
            return ResponseEntity.status(HttpStatus.SC_INTERNAL_SERVER_ERROR).body(
                    HttpResponse.builder()
                            .timeStamp(LocalDateTime.now().toString())
                            .message("Une erreur est survenue : " + e.getMessage())
                            .statusCode(HttpStatus.SC_INTERNAL_SERVER_ERROR)
                            .build());
        }
    }

    /**
     * Endpoint avec pagination pour obtenir les WarVictims par username
     */
    @GetMapping("/by-username-paginated")
    public ResponseEntity<HttpResponse> getWarVictimsByUsernamePaginated(
            @RequestParam String username,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        try {
            Pageable pageable = PageRequest.of(page, size);
            Page<WarVictim> warVictimsPage = warVictimService.getWarVictimsByUsername(username, pageable);

            return ResponseEntity.ok().body(HttpResponse.builder()
                    .data(Map.of(
                            "warVictims", warVictimsPage.getContent(),
                            "totalPages", warVictimsPage.getTotalPages(),
                            "totalElements", warVictimsPage.getTotalElements(),
                            "currentPage", warVictimsPage.getNumber()
                    ))
                    .timeStamp(LocalDateTime.now().toString())
                    .message("War victims fetched successfully for username: " + username)
                    .statusCode(HttpStatus.SC_OK)
                    .build()
            );
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.SC_INTERNAL_SERVER_ERROR).body(HttpResponse.builder()
                    .timeStamp(LocalDateTime.now().toString())
                    .message("An error occurred: " + e.getMessage())
                    .statusCode(HttpStatus.SC_INTERNAL_SERVER_ERROR)
                    .build()
            );
        }
    }

    /**
     * Endpoint avec pagination pour obtenir les WarVictims par userFullname
     */
    @GetMapping("/by-fullname-paginated")
    public ResponseEntity<HttpResponse> getWarVictimsByUserFullnamePaginated(
            @RequestParam String userFullname,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        try {
            Pageable pageable = PageRequest.of(page, size);
            Page<WarVictim> warVictimsPage = warVictimService.getWarVictimsByUserFullname(userFullname, pageable);

            return ResponseEntity.ok().body(HttpResponse.builder()
                    .data(Map.of(
                            "warVictims", warVictimsPage.getContent(),
                            "totalPages", warVictimsPage.getTotalPages(),
                            "totalElements", warVictimsPage.getTotalElements(),
                            "currentPage", warVictimsPage.getNumber()
                    ))
                    .timeStamp(LocalDateTime.now().toString())
                    .message("War victims fetched successfully for userFullname: " + userFullname)
                    .statusCode(HttpStatus.SC_OK)
                    .build()
            );
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.SC_INTERNAL_SERVER_ERROR).body(HttpResponse.builder()
                    .timeStamp(LocalDateTime.now().toString())
                    .message("An error occurred: " + e.getMessage())
                    .statusCode(HttpStatus.SC_INTERNAL_SERVER_ERROR)
                    .build()
            );
        }
    }

    @PostMapping("/save-selected")
    public ResponseEntity<HttpResponse> saveSelectedProfile(@RequestBody Map<String, Long> requestPayload) {
        try {
            // Extraire l'ID du profil du payload
            Long profileId = requestPayload.get("profileId");

            // Vérification si l'ID est fourni
            if (profileId == null) {
                return ResponseEntity.badRequest().body(
                        HttpResponse.builder()
                                .timeStamp(LocalDateTime.now().toString())
                                .message("Aucun ID de profil fourni.")
                                .statusCode(HttpStatus.SC_BAD_REQUEST)
                                .build()
                );
            }

            // Appeler le service pour sauvegarder le profil sélectionné
            warVictimService.saveSelectedProfile(profileId);

            // Réponse de succès
            return ResponseEntity.ok(HttpResponse.builder()
                    .timeStamp(LocalDateTime.now().toString())
                    .message("Profil sélectionné sauvegardé avec succès.")
                    .statusCode(HttpStatus.SC_OK)
                    .build()
            );
        } catch (Exception e) {
            // Gestion des exceptions
            return ResponseEntity.status(HttpStatus.SC_INTERNAL_SERVER_ERROR).body(
                    HttpResponse.builder()
                            .timeStamp(LocalDateTime.now().toString())
                            .message("Une erreur est survenue : " + e.getMessage())
                            .statusCode(HttpStatus.SC_INTERNAL_SERVER_ERROR)
                            .build()
            );
        }
    }

    @PutMapping("/{id}/reject")
    public ResponseEntity<HttpResponse> rejectWarVictim(@PathVariable Long id, @RequestBody Map<String, String> requestPayload) {
        try {
            // Vérifier si la victime de guerre existe
            Optional<WarVictim> existingWarVictim = Optional.ofNullable(warVictimService.getWarVictimById(id));
            if (existingWarVictim.isEmpty()) {
                return ResponseEntity.status(HttpStatus.SC_NOT_FOUND).body(
                        HttpResponse.builder()
                                .timeStamp(LocalDateTime.now().toString())
                                .message("La victime de guerre avec l'ID " + id + " n'existe pas.")
                                .statusCode(HttpStatus.SC_NOT_FOUND)
                                .build()
                );
            }

            // Extraire l'observation du payload de la requête
            String rejectObservation = requestPayload.get("observation");

            // Vérifier si une observation a été fournie
            if (rejectObservation == null || rejectObservation.trim().isEmpty()) {
                return ResponseEntity.status(HttpStatus.SC_BAD_REQUEST).body(
                        HttpResponse.builder()
                                .timeStamp(LocalDateTime.now().toString())
                                .message("L'observation est requise pour rejeter la victime de guerre.")
                                .statusCode(HttpStatus.SC_BAD_REQUEST)
                                .build()
                );
            }

            // Mettre à jour l'état de la victime de guerre à "rejetée" et ajouter l'observation
            WarVictim warVictim = existingWarVictim.get();
            warVictim.setIsSelected(false);  // Supposons que "isSelected" soit le champ qui indique si la victime est rejetée
            warVictim.setRejectionObservation(rejectObservation);  // Ajoutez l'observation (il faut une colonne pour ça dans la base)

            // Sauvegarder l'état mis à jour
            WarVictim updatedWarVictim = warVictimService.saveWarVictim(warVictim);

            return ResponseEntity.ok(HttpResponse.builder()
                    .timeStamp(LocalDateTime.now().toString())
                    .data(Map.of("warVictim", updatedWarVictim))
                    .message("La victime de guerre a été rejetée avec succès.")
                    .statusCode(HttpStatus.SC_OK)
                    .build()
            );
        } catch (Exception e) {
            // Gérer les erreurs avec un code HTTP 500
            return ResponseEntity.status(HttpStatus.SC_INTERNAL_SERVER_ERROR).body(
                    HttpResponse.builder()
                            .timeStamp(LocalDateTime.now().toString())
                            .message("Une erreur est survenue lors du rejet de la victime de guerre: " + e.getMessage())
                            .statusCode(HttpStatus.SC_INTERNAL_SERVER_ERROR)
                            .build()
            );
        }
    }

    // Backward-compatible legacy endpoint
    @DeleteMapping("/{id}/delete")
    public ResponseEntity<HttpResponse> deleteWarVictimLegacy(@PathVariable Long id) {
        return deleteWarVictim(id);
    }
}

