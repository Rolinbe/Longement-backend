package mg.association.logement.service;
import java.time.LocalDateTime;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import mg.association.logement.entity.Chambre;
import mg.association.logement.enums.StatutAttribution;
import mg.association.logement.enums.StatutChambre;
import mg.association.logement.repository.*;
@Component
public class AssistantEmailScheduler {
 private static final Logger log=LoggerFactory.getLogger(AssistantEmailScheduler.class);
 private final ChambreRepository chambres; private final AttributionRepository attributions;
 private final ResponsableAutoriseRepository responsables; private final NotificationEmailService emails;
 public AssistantEmailScheduler(ChambreRepository c,AttributionRepository a,ResponsableAutoriseRepository r,NotificationEmailService e){
  chambres=c;attributions=a;responsables=r;emails=e;
 }
 @Scheduled(fixedDelay=1209600000L,initialDelay=1209600000L)
 @Transactional(readOnly=true)
 public void notifierDisponibilites(){
  if(!emails.disponible()){log.info("E-mail AESNA inactif : configuration SMTP absente ou désactivée.");return;}
  long libres=chambres.findAll().stream().filter(c->c.getStatut()==StatutChambre.DISPONIBLE).mapToLong(this::placesLibres).sum();
  if(libres<=0){log.info("Aucun e-mail AESNA : aucune place disponible.");return;}
  String corps="Bonjour,\n\nL'Assistant AESNA vous informe qu'il reste "+libres+" place(s) disponible(s).\n\nContrôle : "+LocalDateTime.now()+"\n\nAssistant AESNA";
  responsables.findAll().stream().filter(r->r.isActif()).forEach(r->{
   try{emails.envoyer(r.getEmail(),"AESNA - Chambres disponibles",corps);}
   catch(Exception ex){log.error("Échec d'envoi du rappel AESNA à {}",r.getEmail(),ex);}
  });
 }
 private long placesLibres(Chambre c){
  int capacite=c.getTypeChambre()==null?c.getCapacite():c.getTypeChambre().getCapacite();
  long occupees=attributions.compterPlacesOccupees(c.getId(),StatutAttribution.ACTIVE);
  return Math.max(0,capacite-occupees);
 }
}
