package lab.people.config;

import jakarta.xml.bind.JAXBException;
import jakarta.xml.bind.Unmarshaller;
import jakarta.xml.bind.ValidationEvent;
import org.springframework.http.converter.xml.Jaxb2RootElementHttpMessageConverter;

public class XmlConverter extends Jaxb2RootElementHttpMessageConverter {
    @Override
    protected void customizeUnmarshaller(Unmarshaller unmarshaller) {
        try {
            unmarshaller.setEventHandler(event -> event.getSeverity() == ValidationEvent.WARNING);
        } catch (JAXBException e) {
            throw new IllegalStateException("Не удалось настроить чтение XML", e);
        }
    }
}
