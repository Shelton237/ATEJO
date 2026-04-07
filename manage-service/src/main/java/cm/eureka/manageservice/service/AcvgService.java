package cm.eureka.manageservice.service;

import cm.eureka.manageservice.entities.Acvg;
import java.util.List;
import java.util.Optional;

public interface AcvgService {
    List<Acvg> getAllAcvgs();
    Optional<Acvg> getAcvgById(Long id);
    Acvg createAcvg(Acvg acvg);
    Acvg updateAcvg(Long id, Acvg acvgDetails);
    void deleteAcvg(Long id);

    Acvg getAcvgByNumberMatricule(String numeroMatricule);
}