package lab.organizations.model;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlRootElement;

@XmlRootElement(name = "countResult")
@XmlAccessorType(XmlAccessType.FIELD)
public class CountResult {
    public long count;

    public CountResult() {
    }

    public CountResult(long count) {
        this.count = count;
    }
}
