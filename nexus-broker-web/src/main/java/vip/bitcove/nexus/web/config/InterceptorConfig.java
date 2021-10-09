package vip.bitcove.nexus.web.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import vip.bitcove.nexus.web.component.PrivateAccessInterceptor;
import vip.bitcove.nexus.web.component.RedisCredentials;

/**
 * @author yehuan
 */
@Configuration
public class InterceptorConfig implements WebMvcConfigurer {

    @Autowired
    PrivateAccessInterceptor privateAccessInterceptor;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(privateAccessInterceptor).addPathPatterns(privateAccessInterceptor.includePaths());
    }

    @Bean
    public PrivateAccessInterceptor v2AuthInterceptor(@Autowired RedisCredentials credentials) {
        return new PrivateAccessInterceptor(credentials);
    }
}
