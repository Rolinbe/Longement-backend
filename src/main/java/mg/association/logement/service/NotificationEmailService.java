package mg.association.logement.service;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
@Service
public class NotificationEmailService {
 private final ObjectProvider<JavaMailSender> sender;
 private final String from;
 private final boolean enabled;
 public NotificationEmailService(ObjectProvider<JavaMailSender> sender,
   @Value("${app.mail.from:}") String from,@Value("${app.mail.enabled:false}") boolean enabled){
  this.sender=sender;this.from=from;this.enabled=enabled;
 }
 public boolean disponible(){return enabled&&!from.isBlank()&&sender.getIfAvailable()!=null;}
 public void envoyer(String to,String subject,String body){
  JavaMailSender mail=sender.getIfAvailable();
  if(!disponible()||mail==null)return;
  SimpleMailMessage msg=new SimpleMailMessage();msg.setFrom(from);msg.setTo(to);msg.setSubject(subject);msg.setText(body);mail.send(msg);
 }
}
