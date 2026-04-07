package cm.eureka.manageservice.service.impl;

import cm.eureka.manageservice.entities.Acvg;
import cm.eureka.manageservice.repositories.AcvgRepository;
import cm.eureka.manageservice.service.AcvgService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class AcvgServiceImpl implements AcvgService {

    @Autowired
    private AcvgRepository acvgRepository;

    @Override
    public List<Acvg> getAllAcvgs() {
        return acvgRepository.findAll();
    }

    @Override
    public Optional<Acvg> getAcvgById(Long id) {
        return acvgRepository.findById(id);
    }

    @Override
    public Acvg createAcvg(Acvg acvg) {
        return acvgRepository.save(acvg);
    }

    @Override
    public Acvg updateAcvg(Long id, Acvg acvgDetails) {
        return acvgRepository.findById(id).map(acvg -> {
            acvg.setFirstname(acvgDetails.getFirstname());
            acvg.setLastname(acvgDetails.getLastname());
            acvg.setDateBirth(acvgDetails.getDateBirth());
            acvg.setPlaceBirth(acvgDetails.getPlaceBirth());
            acvg.setSexe(acvgDetails.getSexe());
            acvg.setCorps(acvgDetails.getCorps());
            acvg.setGrade(acvgDetails.getGrade());
            acvg.setNumeroMatricule(acvgDetails.getNumeroMatricule());
            acvg.setRegionOrigine(acvgDetails.getRegionOrigine());
            acvg.setRegionResidence(acvgDetails.getRegionResidence());
            acvg.setDepartementResidence(acvgDetails.getDepartementResidence());
            acvg.setDiplomesCivils(acvgDetails.getDiplomesCivils());
            acvg.setDiplomesMilitaires(acvgDetails.getDiplomesMilitaires());
            acvg.setCampagnesOperations(acvgDetails.getCampagnesOperations());
            acvg.setNumeroActeRetraite(acvgDetails.getNumeroActeRetraite());
            acvg.setOccupation(acvgDetails.getOccupation());
            acvg.setEtatSante(acvgDetails.getEtatSante());
            acvg.setCategoryAcvg(acvgDetails.getCategoryAcvg());
            acvg.setDateDeath(acvgDetails.getDateDeath());
            return acvgRepository.save(acvg);
        }).orElseThrow(() -> new RuntimeException("ACVG not found with id " + id));
    }

    @Override
    public Acvg getAcvgByNumberMatricule(String numeroMatricule) {
        return acvgRepository.findByNumeroMatricule(numeroMatricule);
    }
    @Override
    public void deleteAcvg(Long id) {
        acvgRepository.deleteById(id);
    }
}