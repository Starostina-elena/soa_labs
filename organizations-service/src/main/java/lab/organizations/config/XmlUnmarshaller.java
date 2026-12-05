package lab.organizations.config;

import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.ext.ContextResolver;
import jakarta.ws.rs.ext.Provider;
import jakarta.xml.bind.JAXBContext;
import jakarta.xml.bind.JAXBException;
import jakarta.xml.bind.Unmarshaller;
import jakarta.xml.bind.ValidationEvent;
import lab.organizations.model.OrganizationData;
import lab.organizations.model.OrganizationListRequest;

@Provider
@Produces(MediaType.APPLICATION_XML)
public class XmlUnmarshaller implements ContextResolver<Unmarshaller> {
    private final JAXBContext context;

    public XmlUnmarshaller() {
        try {
            context = JAXBContext.newInstance(OrganizationData.class, OrganizationListRequest.class);
        } catch (JAXBException e) {
            throw new IllegalStateException("Не удалось настроить чтение XML", e);
        }
    }

    @Override
    public Unmarshaller getContext(Class<?> type) {
        if (type != OrganizationData.class && type != OrganizationListRequest.class) return null;
        try {
            var unmarshaller = context.createUnmarshaller();
            unmarshaller.setEventHandler(event -> event.getSeverity() == ValidationEvent.WARNING);
            return unmarshaller;
        } catch (JAXBException e) {
            throw new IllegalStateException("Не удалось настроить чтение XML", e);
        }
    }
}
