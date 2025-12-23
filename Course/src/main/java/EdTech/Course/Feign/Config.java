package EdTech.Course.Feign;

import feign.RequestInterceptor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.servlet.http.HttpServletRequest;

@Configuration
public class Config {

    @Bean
    public RequestInterceptor userServiceAuthInterceptor() {
        return requestTemplate -> {
            ServletRequestAttributes attrs = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (attrs != null) {
                HttpServletRequest currentRequest = attrs.getRequest();
                if (currentRequest != null) {
                    String auth = currentRequest.getHeader("Authorization");
                    if (auth != null && !auth.isEmpty()) {
                        requestTemplate.header("Authorization", auth);
                        return;
                    }
                }
            }
        };
    }
}

