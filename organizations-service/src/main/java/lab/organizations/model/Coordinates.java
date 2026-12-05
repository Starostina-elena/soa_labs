package lab.organizations.model;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;

@XmlAccessorType(XmlAccessType.FIELD)
public class Coordinates {
    public Long x;

    public Long y;

    public Coordinates() {
    }

    public Coordinates(long x, long y) {
        this.x = x;
        this.y = y;
    }
}
