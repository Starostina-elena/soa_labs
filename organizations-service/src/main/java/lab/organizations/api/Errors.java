package lab.organizations.api;

import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.WebApplicationException;
import jakarta.xml.bind.UnmarshalException;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

import lab.organizations.model.Detail;
import lab.organizations.model.ErrorData;

@Provider
public class Errors implements ExceptionMapper<Exception> {
    private static final Logger LOG = Logger.getLogger(Errors.class.getName());

    @Override
    public Response toResponse(Exception exception) {
        if (exception instanceof ApiException api) return response(api.status, api.getMessage(), api.details);
        if (exception instanceof BadRequestException && exception.getCause() instanceof UnmarshalException) {
            String message = "Некорректный XML";
            return response(400, message, List.of(new Detail("body", message)));
        }
        if (exception instanceof WebApplicationException web) {
            int status = web.getResponse().getStatus();
            String message = switch (status) {
                case 404 -> "Ресурс не найден";
                case 405 -> "Метод не поддерживается";
                case 406 -> "Поддерживается ответ application/xml";
                case 415 -> "Используйте Content-Type: application/xml";
                default -> "Некорректный HTTP-запрос";
            };
            return xml(Response.status(status).allow(web.getResponse().getAllowedMethods()), message, List.of());
        }
        LOG.log(Level.SEVERE, "Ошибка обработки запроса", exception);
        return response(500, "Внутренняя ошибка сервиса", List.of());
    }

    static Response response(int status, String message, List<Detail> errors) {
        return xml(Response.status(status), message, errors);
    }

    private static Response xml(Response.ResponseBuilder response, String message, List<Detail> details) {
        return response.type(MediaType.APPLICATION_XML_TYPE).entity(new ErrorData(message, details)).build();
    }
}
