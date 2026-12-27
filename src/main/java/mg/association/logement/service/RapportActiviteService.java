package mg.association.logement.service;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import mg.association.logement.dto.RapportActiviteResponse;
import mg.association.logement.repository.JournalActiviteRepository;
@Service
public class RapportActiviteService {
 private final JournalActiviteRepository journal;
 public RapportActiviteService(JournalActiviteRepository journal){this.journal=journal;}
 @Transactional(readOnly=true)
 public RapportActiviteResponse generer(String email,int jours){
  int periode=Math.max(1,Math.min(jours,365));
  var list=journal.findAllByDateActionGreaterThanEqualOrderByDateActionDesc(Instant.now().minus(periode,ChronoUnit.DAYS));
  var actions=list.stream().map(a->new RapportActiviteResponse.Action(a.getDateAction(),a.getMethode(),a.getRessource(),a.getNomResponsable()==null||a.getNomResponsable().isBlank()?a.getEmailResponsable():a.getNomResponsable(),a.getPrenomMembre())).toList();
  return new RapportActiviteResponse(email,periode,actions.size(),actions);
 }
}
