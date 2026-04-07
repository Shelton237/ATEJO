package cm.eureka.manageservice.entities;
import cm.eureka.manageservice.enums.CategoryOrigin;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

@Entity
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
@ToString
@Table(name = "deceased")
public class Deceased {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "firstname", nullable = false)
    private String firstname;  // Nom

    @Column(name = "lastname", nullable = false)
    private String lastname;  // Prénom

    @Column(name = "date_death", nullable = false)
    private LocalDate dateDeath;  // Date de décès

    @Enumerated(EnumType.STRING)
    @Column(name = "category_origin", nullable = false)
    private CategoryOrigin categoryOrigin;  // Catégorie d'origine (Ancien Combattant, Victime de Guerre, Mort en Opérations)

    @Column(name = "details_deaths", length = 500)
    private String detailsDeaths;  // Détails du décès
}
