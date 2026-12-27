package mg.association.logement.service;

import java.time.Instant;
import java.util.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import mg.association.logement.entity.*;
import mg.association.logement.enums.*;
import mg.association.logement.repository.*;

@Service
public class AgentDiagnosticService {
    private final MembreRepository membres;
    private final LogementRepository logements;
    private final ChambreRepository chambres;
    private final AttributionRepository attributions;
    private final CampagneRepository campagnes;
    private final PropositionRepository propositions;

    public AgentDiagnosticService(MembreRepository membres, LogementRepository logements,
            ChambreRepository chambres, AttributionRepository attributions,
            CampagneRepository campagnes, PropositionRepository propositions) {
        this.membres=membres; this.logements=logements; this.chambres=chambres;
        this.attributions=attributions; this.campagnes=campagnes; this.propositions=propositions;
    }

    @Transactional(readOnly=true)
    public Map<String,Object> analyser() {
        List<Membre> ms=membres.findAll();
        List<Logement> ls=logements.findAll();
        List<Chambre> cs=chambres.findAllByOrderByLogementNomAscNumeroAsc();
        List<Attribution> as=attributions.findAll();
        List<Campagne> cps=campagnes.findAll();
        List<Proposition> ps=propositions.findAll();
        List<Map<String,Object>> alertes=new ArrayList<>();
        long actifs=ms.stream().filter(m->m.getStatut()==StatutMembre.ACTIF).count();
        long archives=ms.stream().filter(m->m.getStatut()==StatutMembre.ARCHIVE).count();
        long campagnesActives=cps.stream().filter(c->c.getStatut()==StatutCampagne.EN_COURS).count();
        long heberges=as.stream().filter(a->a.getStatut()==StatutAttribution.ACTIVE || a.getStatut()==StatutAttribution.TERMINEE
            || (a.getStatut()==StatutAttribution.ANNULEE && !Boolean.FALSE.equals(a.getMembreDejaHeberge())))
            .map(a->a.getMembre().getId()).distinct().count();
        long nonHeberges=ms.stream().filter(m->m.getStatut()==StatutMembre.ACTIF)
            .filter(m->as.stream().noneMatch(a->Objects.equals(a.getMembre().getId(),m.getId()) &&
                (a.getStatut()==StatutAttribution.ACTIVE || a.getStatut()==StatutAttribution.TERMINEE ||
                (a.getStatut()==StatutAttribution.ANNULEE && !Boolean.FALSE.equals(a.getMembreDejaHeberge()))))).count();
        long logementsSansChambre=ls.stream().filter(l->cs.stream().noneMatch(c->Objects.equals(c.getLogement().getId(),l.getId()))).count();
        long maintenance=cs.stream().filter(c->c.getStatut()==StatutChambre.MAINTENANCE).count();
        long indisponibles=cs.stream().filter(c->c.getStatut()==StatutChambre.INDISPONIBLE).count();
        long sansType=cs.stream().filter(c->c.getTypeChambre()==null).count();
        long placesLibres=0, chambresPartiellementLibres=0;
        for(Chambre c:cs) {
            if(c.getStatut()!=StatutChambre.DISPONIBLE || c.getLogement().getStatut()!=StatutLogement.ACTIF || c.getTypeChambre()==null) continue;
            long occupees=as.stream().filter(a->Objects.equals(a.getChambre().getId(),c.getId())
                && a.getStatut()==StatutAttribution.ACTIVE && a.getCampagne().getStatut()==StatutCampagne.EN_COURS).count();
            int capacite=c.getCapacite()==null?0:c.getCapacite();
            long libres=Math.max(0,capacite-occupees); placesLibres+=libres;
            if(libres>0 && libres<capacite) chambresPartiellementLibres++;
        }
        long chambresDisponibles=cs.stream().filter(c->c.getStatut()==StatutChambre.DISPONIBLE &&
            c.getLogement().getStatut()==StatutLogement.ACTIF && c.getTypeChambre()!=null).count();
        long enAttente=ps.stream().filter(p->p.getStatut()==StatutProposition.EN_ATTENTE).count();

        if(campagnesActives==0) alerte(alertes,"INFO","Aucune campagne en cours","Les attributions et les propositions automatiques nécessitent une campagne active.","Campagnes");
        if(campagnesActives>1) alerte(alertes,"HAUTE","Plusieurs campagnes actives","Plusieurs campagnes sont en cours. Vérifiez laquelle doit recevoir les nouvelles attributions.","Campagnes");
        if(nonHeberges>0 && campagnesActives>0) alerte(alertes,"INFO",nonHeberges+" membre(s) actif(s) non hébergé(s)","Ces membres peuvent être étudiés selon l'ordre de priorité des promotions.","Membres");
        if(logementsSansChambre>0) alerte(alertes,"MOYENNE",logementsSansChambre+" logement(s) sans chambre","Ajoutez ou vérifiez les chambres associées à ces logements.","Logements");
        if(maintenance>0) alerte(alertes,"MOYENNE",maintenance+" chambre(s) en maintenance","Ces chambres ne sont pas proposées à l'hébergement.","Chambres");
        if(indisponibles>0) alerte(alertes,"INFO",indisponibles+" chambre(s) indisponible(s)","Vérifiez si leur indisponibilité est toujours nécessaire.","Chambres");
        if(sansType>0) alerte(alertes,"HAUTE",sansType+" chambre(s) sans type défini","Leur capacité ne peut pas être évaluée correctement.","Chambres");
        if(enAttente>0) alerte(alertes,"INFO",enAttente+" proposition(s) en attente","Les propositions nécessitent une décision du responsable.","Assistant");
        if(placesLibres>0 && nonHeberges==0) alerte(alertes,"INFO","Places libres sans candidat identifié","L'agent n'a pas trouvé de membre actif éligible non hébergé.","Assistant");

        Map<String,Object> stats=new LinkedHashMap<>();
        stats.put("membresTotal",ms.size()); stats.put("membresActifs",actifs); stats.put("membresArchives",archives);
        stats.put("membresHebergesDistincts",heberges); stats.put("membresNonHeberges",nonHeberges);
        stats.put("logementsTotal",ls.size()); stats.put("chambresTotal",cs.size());
        stats.put("chambresDisponibles",chambresDisponibles); stats.put("chambresPartiellementLibres",chambresPartiellementLibres);
        stats.put("placesLibres",placesLibres); stats.put("chambresMaintenance",maintenance);
        stats.put("chambresIndisponibles",indisponibles); stats.put("chambresSansType",sansType);
        stats.put("campagnesActives",campagnesActives); stats.put("propositionsEnAttente",enAttente);
        Map<String,Object> result=new LinkedHashMap<>();
        result.put("dateAnalyse",Instant.now().toString()); result.put("niveau","SURVEILLANCE");
        result.put("statistiques",stats); result.put("nombreAlertes",alertes.size()); result.put("alertes",alertes);
        result.put("resume",alertes.isEmpty()?"Aucun problème détecté avec les règles de contrôle actuelles.":alertes.size()+" point(s) à examiner par le responsable.");
        return result;
    }

    @Transactional(readOnly=true)
    public Map<String,Object> repondre(String question) {
        if(question==null || question.isBlank()) throw new IllegalArgumentException("Écrivez une question pour l’agent.");
        Map<String,Object> rapport=analyser();
        @SuppressWarnings("unchecked") Map<String,Object> s=(Map<String,Object>)rapport.get("statistiques");
        String q=question.toLowerCase(Locale.ROOT);
        String answer;
        if(q.contains("place") || q.contains("libre") || q.contains("disponible") || q.contains("chambre")) {
            answer="L’application compte actuellement "+s.get("placesLibres")+" place(s) libre(s), réparties dans "+s.get("chambresDisponibles")+" chambre(s) disponible(s). "+s.get("chambresPartiellementLibres")+" chambre(s) sont partiellement occupées.";
        } else if(q.contains("non héberg") || q.contains("non heberg") || q.contains("priorit") || q.contains("membre")) {
            answer="Il y a "+s.get("membresActifs")+" membre(s) actif(s), dont "+s.get("membresNonHeberges")+" membre(s) actif(s) non hébergé(s). Les propositions suivent l’ordre d’ancienneté des promotions et doivent être validées par un responsable.";
        } else if(q.contains("proposition")) {
            answer="Il y a actuellement "+s.get("propositionsEnAttente")+" proposition(s) en attente. Vous pouvez les consulter dans « Propositions du bot » et accepter ou refuser chaque proposition.";
        } else if(q.contains("campagne")) {
            answer="L’application compte "+s.get("campagnesActives")+" campagne(s) en cours. Une campagne active est nécessaire pour enregistrer de nouvelles attributions.";
        } else if(q.contains("maintenance") || q.contains("indisponible")) {
            answer=s.get("chambresMaintenance")+" chambre(s) sont en maintenance, "+s.get("chambresIndisponibles")+" sont indisponibles et "+s.get("chambresSansType")+" n’ont pas de type défini.";
        } else if(q.contains("alerte") || q.contains("probl") || q.contains("anomal")) {
            @SuppressWarnings("unchecked") List<Map<String,Object>> alerts=(List<Map<String,Object>>)rapport.get("alertes");
            answer="J’ai détecté "+alerts.size()+" point(s) à examiner. "+alerts.stream().map(a->a.get("titre")+": "+a.get("detail")).reduce((a,b)->a+" ").orElse("Aucun problème détecté.");
        } else if(q.contains("logement")) {
            answer="L’application contient "+s.get("logementsTotal")+" logement(s) et "+s.get("chambresTotal")+" chambre(s). "+s.get("membresArchives")+" membre(s) sont archivés.";
        } else {
            answer="Je peux vous renseigner sur les places libres, les chambres, les membres non hébergés, les propositions, les campagnes, les logements et les alertes. Posez-moi une question précise sur l’un de ces sujets.";
        }
        Map<String,Object> result=new LinkedHashMap<>(); result.put("question",question.trim());
        result.put("reponse",answer); result.put("date",Instant.now().toString()); return result;
    }

    private void alerte(List<Map<String,Object>> list,String niveau,String titre,String detail,String module) {
        Map<String,Object> a=new LinkedHashMap<>(); a.put("niveau",niveau); a.put("titre",titre);
        a.put("detail",detail); a.put("module",module); list.add(a);
    }
}
