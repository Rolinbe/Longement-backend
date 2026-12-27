package mg.association.logement.audit;
import jakarta.servlet.http.*;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import mg.association.logement.entity.JournalActivite;
import mg.association.logement.repository.JournalActiviteRepository;
import mg.association.logement.repository.MembreRepository;
@Component
public class JournalActiviteInterceptor implements HandlerInterceptor {
 private final JournalActiviteRepository journal;
 private final MembreRepository membres;
 public JournalActiviteInterceptor(JournalActiviteRepository journal,MembreRepository membres){this.journal=journal;this.membres=membres;}
 @Override public void afterCompletion(HttpServletRequest req,HttpServletResponse res,Object handler,Exception ex){
  String m=req.getMethod();
  String uri=req.getRequestURI();
  boolean mutation=m.equals("POST")||m.equals("PUT")||m.equals("PATCH")||m.equals("DELETE");
  boolean lectureSignature=m.equals("GET")&&uri.matches("/api/membres/\\d+/documents/signature");
  if(!(mutation||lectureSignature)||res.getStatus()<200||res.getStatus()>=300)return;
  if(!uri.startsWith("/api/")||uri.startsWith("/api/auth/"))return;
  Authentication a=SecurityContextHolder.getContext().getAuthentication();
  if(a==null||!a.isAuthenticated())return;
  Object p=a.getPrincipal();
  String email=p instanceof OidcUser u?u.getEmail():a.getName();
  String nom=p instanceof OidcUser u?u.getFullName():a.getName();
  if(email==null||email.isBlank()||email.equals("anonymousUser"))return;
  JournalActivite j=new JournalActivite(); j.setEmailResponsable(email.toLowerCase());
  j.setNomResponsable(nom==null||nom.isBlank()?email:nom);
  if(uri.matches("/api/membres/\\d+(/archiver|/desarchiver|/documents/signature)?")) {
   String[] segments=uri.split("/");
   try {
    Long membreId=Long.valueOf(segments[3]);
    membres.findById(membreId).ifPresent(membre->j.setPrenomMembre(membre.getPrenom()));
   } catch(NumberFormatException ignored) {}
  }
  j.setMethode(m); j.setRessource(uri.length()>500?uri.substring(0,500):uri); journal.save(j);
 }
}
