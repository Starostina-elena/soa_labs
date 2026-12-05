package lab.organizations.model;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlRootElement;

@XmlRootElement(name = "organization")
@XmlAccessorType(XmlAccessType.FIELD)
public class OrganizationData {
    public String id;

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

    public OrganizationData(Input input) {
        name = input.name;
        coordinates = new Coordinates(input.x, input.y);
        annualTurnover = Float.toString(input.annualTurnover);
        fullName = input.fullName;
        type = input.type == null ? null : input.type.name();
        postalAddress = new Address(input.street, input.zipCode);
    }

    public OrganizationData(Organization organization) {
        this(organization.data);
        id = Long.toString(organization.id);
        creationDate = organization.creationDate.toString();
        deleted = organization.deleted;
    }
}
