package lab.organizations.model;

import jakarta.validation.Valid;
import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;

@XmlAccessorType(XmlAccessType.FIELD)
public class Filters {
    public LongRange id;

    @Valid
    public StringFilter name;

    public CoordinatesFilter coordinates;

    public Range creationDate;

    public Range annualTurnover;

    @Valid
    public StringFilter fullName;

    public TypeFilter type;

    @Valid
    public AddressFilter postalAddress;
}
