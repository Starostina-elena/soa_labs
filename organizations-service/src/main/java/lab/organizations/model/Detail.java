package lab.organizations.model;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;

@XmlAccessorType(XmlAccessType.FIELD)
public final class Detail {
    private String parameter;
    private String message;

    private Detail() {
    }

    public Detail(String parameter, String message) {
        this.parameter = parameter;
        this.message = message;
    }
}
