package mg.association.logement.dto;
import java.time.Instant;
import java.util.List;
public record RapportActiviteResponse(String responsable,int periodeJours,long nombreActions,List<Action> actions){
 public record Action(Instant date,String methode,String ressource,String nomResponsable,String prenomMembre){}
}
