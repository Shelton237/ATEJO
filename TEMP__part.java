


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
            List<WarVictim> warVictims;
                warVictims = warVictimService.getLatestWarVictimsBySelectionStatusAndRecordTypeAndUsername(
                        false, recordTypeEnum, username);

            // Si des victimes sont trouvées, retourner une réponse avec les données
            return ResponseEntity.ok().body(
                    HttpResponse.builder()
                            .data(Map.of("warVictims", warVictims))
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
