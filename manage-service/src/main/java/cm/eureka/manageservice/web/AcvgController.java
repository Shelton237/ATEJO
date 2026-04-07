package cm.eureka.manageservice.web;

import cm.eureka.manageservice.entities.Acvg;
import cm.eureka.manageservice.service.AcvgService;
import org.apache.hc.core5.http.HttpStatus;
import cm.eureka.manageservice.helper.HttpResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/acvgs")
public class AcvgController {

    @Autowired
    private AcvgService acvgService;

    @GetMapping
    public List<Acvg> getAllAcvgs() {
        return acvgService.getAllAcvgs();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Acvg> getAcvgById(@PathVariable Long id) {
        return acvgService.getAcvgById(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<HttpResponse> createAcvg(@RequestBody Acvg acvg) {
        try {
            String numeroMatricule = acvg.getNumeroMatricule();

            Acvg acvgWithSameNumeroMatricule = acvgService.getAcvgByNumberMatricule(numeroMatricule);

            if (acvgWithSameNumeroMatricule != null) {
                return ResponseEntity.status(HttpStatus.SC_CONFLICT).body(
                        HttpResponse.builder()
                                .timeStamp(LocalDateTime.now().toString())
                                .message("Acvg Number Matricule already exists for another acvg")
                                .statusCode(HttpStatus.SC_CONFLICT)
                                .build()
                );
            }

            Acvg newAcvg = acvgService.createAcvg(acvg);

            URI location = ServletUriComponentsBuilder
                    .fromCurrentRequest()
                    .path("/{id}")
                    .buildAndExpand(newAcvg.getId())
                    .toUri();

            return ResponseEntity.created(location).body(
                    HttpResponse.builder()
                            .timeStamp(LocalDateTime.now().toString())
                            .data(Map.of("acvg", newAcvg))
                            .message("Acvg created")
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
    public ResponseEntity<Acvg> updateAcvg(@PathVariable Long id, @RequestBody Acvg acvgDetails) {
        try {
            Acvg updatedAcvg = acvgService.updateAcvg(id, acvgDetails);
            return ResponseEntity.ok(updatedAcvg);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAcvg(@PathVariable Long id) {
        try {
            acvgService.deleteAcvg(id);
            return ResponseEntity.noContent().build();
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }
}