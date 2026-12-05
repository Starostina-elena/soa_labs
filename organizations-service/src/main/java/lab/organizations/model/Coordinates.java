package lab.organizations.model;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;

@XmlAccessorType(XmlAccessType.FIELD)
public class Coordinates {
    public String x;

    public String y;

    public Coordinates() {
    }

    public Coordinates(long x, long y) {
        this.x = Long.toString(x);
        this.y = Long.toString(y);
    }
}
