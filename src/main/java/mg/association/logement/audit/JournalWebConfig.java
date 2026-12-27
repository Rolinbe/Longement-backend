package mg.association.logement.audit;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.*;
@Configuration
public class JournalWebConfig implements WebMvcConfigurer {
 private final JournalActiviteInterceptor interceptor;
 public JournalWebConfig(JournalActiviteInterceptor interceptor){this.interceptor=interceptor;}
 @Override public void addInterceptors(InterceptorRegistry r){r.addInterceptor(interceptor);}
}
