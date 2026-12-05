package lab.people.client;

import java.net.URI;
import java.net.http.HttpClient;
import java.time.Duration;
import java.util.List;

import lab.people.api.ApiException;
import lab.people.config.XmlConverter;
import lab.people.model.Detail;
import lab.people.model.ErrorData;
import lab.people.model.OrganizationData;
import lab.people.model.OrganizationRef;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.http.converter.HttpMessageNotWritableException;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

public final class OrganizationClient {
    private final RestClient http;

    public OrganizationClient(String baseUrl) {
        URI base = URI.create(baseUrl.endsWith("/") ? baseUrl : baseUrl + "/");
        if (!"https".equals(base.getScheme()) || base.getHost() == null || base.getUserInfo() != null || base.getQuery() != null || base.getFragment() != null)
            throw new IllegalArgumentException("organizations.url должен быть HTTPS base URL без credentials/query/fragment");
        var client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(3)).build();
        var factory = new JdkClientHttpRequestFactory(client);
        factory.setReadTimeout(Duration.ofSeconds(8));

        http = RestClient.builder().baseUrl(base).requestFactory(factory)
                .defaultHeader(HttpHeaders.ACCEPT, MediaType.APPLICATION_XML_VALUE)
                .messageConverters(List.of(new XmlConverter())).build();
    }

    private OrganizationRef reference(OrganizationData data) {
        if (data == null || data.id == null || data.id < 1 || data.name == null || data.name.isEmpty() || Boolean.TRUE.equals(data.deleted)) {
            throw ApiException.unavailable();
        }
        return new OrganizationRef(data.id, data.name);
    }

    public OrganizationRef find(long id) {
        try {
            var response = http.get().uri("organizations/{id}", id).retrieve().toEntity(OrganizationData.class);
            if (response.getStatusCode() != HttpStatus.OK) throw ApiException.unavailable();
            var organization = reference(response.getBody());
            if (organization.id != id) throw ApiException.unavailable();
            return organization;
        } catch (HttpClientErrorException.NotFound e) {
            return null;
        }
    }

    public OrganizationRef create(OrganizationData input) {
        try {
            var response = http.post().uri("organizations").contentType(MediaType.APPLICATION_XML)
                    .body(input).retrieve().toEntity(OrganizationData.class);
            if (response.getStatusCode() != HttpStatus.CREATED) throw ApiException.unavailable();
            return reference(response.getBody());
        } catch (HttpClientErrorException.BadRequest e) {
            throw rejected(e);
        } catch (HttpMessageNotWritableException e) {
            throw ApiException.unavailable();
        }
    }

    private static ApiException rejected(HttpClientErrorException.BadRequest response) {
        var error = response.getResponseBodyAs(ErrorData.class);
        if (error == null || error.errors == null) return ApiException.unavailable();
        for (Detail detail : error.errors) {
            if (detail == null || detail.getParameter() == null || detail.getMessage() == null) return ApiException.unavailable();
        }
        return new ApiException(400, "Сервис организаций отклонил данные", error.errors);
    }

    public void delete(long id) {
        try {
            var response = http.delete().uri("organizations/{id}", id).retrieve().toBodilessEntity();
            if (response.getStatusCode() != HttpStatus.NO_CONTENT) throw ApiException.unavailable();
        } catch (HttpClientErrorException.NotFound e) {
            return;
        }
    }
}
