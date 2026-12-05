package lab.organizations.model;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;

@XmlAccessorType(XmlAccessType.FIELD)
public class ErrorDetail {
    public String parameter;

    public String message;

    public ErrorDetail() {
    }

    public ErrorDetail(Detail detail) {
        parameter = detail.parameter;
        message = detail.message;
    }
}
