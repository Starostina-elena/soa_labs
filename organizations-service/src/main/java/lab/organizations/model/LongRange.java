package lab.organizations.model;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;

@XmlAccessorType(XmlAccessType.FIELD)
public class LongRange {
    public Long eq;
    public Long gt;
    public Long gte;
    public Long lt;
    public Long lte;
}
