package lab.organizations.model;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlElementWrapper;
import jakarta.xml.bind.annotation.XmlRootElement;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

@XmlRootElement(name = "error")
@XmlAccessorType(XmlAccessType.FIELD)
public class ErrorData {
    public String timestamp;

    public String message;

    @XmlElementWrapper(name = "errors")
    @XmlElement(name = "errorDetail")
    public List<Detail> errors = new ArrayList<>();

    public ErrorData() {
    }

    public ErrorData(String message, List<Detail> details) {
        timestamp = Instant.now().truncatedTo(ChronoUnit.SECONDS).toString();
        this.message = message;
        errors = List.copyOf(details);
    }
}
