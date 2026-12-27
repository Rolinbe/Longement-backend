package mg.association.logement.service;

import java.util.List;
import java.util.Comparator;
import java.text.Normalizer;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import mg.association.logement.dto.LogementRequest;
import mg.association.logement.dto.LogementResponse;
import mg.association.logement.dto.LogementCodeResponse;
import mg.association.logement.entity.Logement;
import mg.association.logement.enums.StatutLogement;
import mg.association.logement.repository.LogementRepository;
import mg.association.logement.repository.ChambreRepository;

@Service
@Transactional
public class LogementService {
    private final LogementRepository repository;
    private final ChambreRepository chambreRepository;

    public LogementService(LogementRepository repository, ChambreRepository chambreRepository) {
        this.repository = repository;
        this.chambreRepository = chambreRepository;
    }

    @Transactional(readOnly = true)
    public List<LogementResponse> lister() {
        return repository.findAllByOrderByNomAsc().stream().map(this::reponse).toList();
    }

    @Transactional(readOnly = true)
    public List<LogementCodeResponse> codesParType(String type) {
        String typeNormalise = Normalizer.normalize(type == null ? "" : type.trim(), Normalizer.Form.NFD)
            .replaceAll("\\p{M}", "").toLowerCase();
        if (!typeNormalise.equals("batiment") && !typeNormalise.equals("prefat")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Type de logement invalide.");
        }
        return repository.findAll().stream()
            .filter(l -> l.getStatut() == StatutLogement.ACTIF)
            .filter(l -> {
                String adresse = Normalizer.normalize(l.getAdresse(), Normalizer.Form.NFD)
                    .replaceAll("\\p{M}", "").toLowerCase();
                return typeNormalise.equals("prefat") ? adresse.startsWith("prefat") : adresse.startsWith("batiment");
            })
            .map(l -> new LogementCodeResponse(l.getId(), l.getNom()))
            .sorted(Comparator.comparing((LogementCodeResponse c) -> c.code().replaceAll("-.*$", ""), String.CASE_INSENSITIVE_ORDER)
                .thenComparingInt(c -> {
                    String digits = c.code().replaceFirst("^.*?-", "");
                    try { return Integer.parseInt(digits); } catch (NumberFormatException e) { return Integer.MAX_VALUE; }
                })
                .thenComparing(LogementCodeResponse::code, String.CASE_INSENSITIVE_ORDER))
            .toList();
    }

    public LogementResponse creer(LogementRequest request) {
        String code = request.code().trim().toUpperCase();
        if (repository.existsByNomIgnoreCase(code)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ce code de logement existe déjà.");
        }
        Logement logement = new Logement();
        appliquer(logement, request);
        return reponse(repository.save(logement));
    }

    public LogementResponse modifier(Long id, LogementRequest request) {
        Logement logement = trouverEntite(id);
        String code = request.code().trim().toUpperCase();
        if (repository.existsByNomIgnoreCaseAndIdNot(code, id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ce code de logement existe déjà.");
        }
        appliquer(logement, request);
        return reponse(repository.save(logement));
    }

    public LogementResponse changerStatut(Long id, StatutLogement statut) {
        Logement logement = trouverEntite(id);
        logement.setStatut(statut);
        return reponse(repository.save(logement));
    }

    private void appliquer(Logement logement, LogementRequest request) {
        logement.setNom(request.code().trim().toUpperCase());
        logement.setAdresse(request.adresse().trim());
        logement.setDescription(request.description() == null ? null : request.description().trim());
    }

    private Logement trouverEntite(Long id) {
        return repository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Logement introuvable."));
    }

    private LogementResponse reponse(Logement logement) {
        return new LogementResponse(logement.getId(), logement.getNom(), logement.getAdresse(),
            logement.getDescription(), logement.getStatut(), chambreRepository.countByLogementId(logement.getId()));
    }
}
