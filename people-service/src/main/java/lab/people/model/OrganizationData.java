package lab.people.model;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlRootElement;

@XmlRootElement(name = "organization")
@XmlAccessorType(XmlAccessType.FIELD)
public class OrganizationData {
    public Long id;

    public String creationDate;

    public Boolean deleted;

    public String name;

    public Coordinates coordinates;

    public String annualTurnover;

    public String fullName;

    public String type;

    public Address postalAddress;

    public OrganizationData() {
    }

    public OrganizationData(String name, long x, long y, float turnover, String fullName, Type type, String street, String zipCode) {
        this.name = name;
        coordinates = new Coordinates(x, y);
        annualTurnover = Float.toString(turnover);
        this.fullName = fullName;
        this.type = type == null ? null : type.name();
        postalAddress = new Address(street, zipCode);
    }

    public OrganizationData(OrganizationRef reference) {
        id = reference.id;
        name = reference.name;
    }
}
