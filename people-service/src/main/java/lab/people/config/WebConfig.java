package lab.people.config;

import java.util.List;

import lab.people.api.Errors;
import lab.people.api.PeopleController;
import lab.people.client.OrganizationClient;
import lab.people.repository.PeopleStore;
import lab.people.service.PeopleService;
import org.springframework.context.annotation.*;
import org.springframework.core.env.Environment;
import org.springframework.http.converter.*;
import org.springframework.web.servlet.config.annotation.*;

@Configuration
@EnableWebMvc
public class WebConfig implements WebMvcConfigurer {
    private final Environment environment;

    public WebConfig(Environment environment) {
        this.environment = environment;
    }

    @Bean
    PeopleStore peopleStore() {
        return new PeopleStore();
    }

    @Bean
    OrganizationClient organizationClient() {
        return new OrganizationClient(environment.getRequiredProperty("ORG_API_URL"));
    }

    @Bean
    PeopleService peopleService(PeopleStore store, OrganizationClient client) {
        return new PeopleService(store, client);
    }

    @Bean
    PeopleController peopleController(PeopleService service) {
        return new PeopleController(service);
    }

    @Bean
    Errors errors() {
        return new Errors();
    }

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**").allowedOrigins(environment.getRequiredProperty("CLIENT_ORIGIN")).allowedMethods("GET", "POST", "PATCH", "DELETE")
                .allowedHeaders("Content-Type", "Accept");
    }

    @Override
    public void configureMessageConverters(List<HttpMessageConverter<?>> converters) {
        converters.add(new XmlConverter());
    }
}
