package lab.organizations.model;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;

@XmlAccessorType(XmlAccessType.FIELD)
public class Filters {
    public LongRange id;

    public StringFilter name;

    public CoordinatesFilter coordinates;

    public Range creationDate;

    public Range annualTurnover;

    public StringFilter fullName;

    public TypeFilter type;

    public AddressFilter postalAddress;
}
