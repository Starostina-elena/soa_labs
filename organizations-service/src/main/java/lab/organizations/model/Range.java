package lab.organizations.model;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;

@XmlAccessorType(XmlAccessType.FIELD)
public class Range {
    public String eq;

    public String gt;

    public String gte;

    public String lt;

    public String lte;
}
