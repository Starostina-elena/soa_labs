package lab.organizations.model;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlRootElement;

import java.time.OffsetDateTime;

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

    public OrganizationData(OrganizationEntity entity) {
        id = entity.id;
        creationDate = OffsetDateTime.parse(entity.created).toString();
        deleted = entity.deleted;
        name = entity.name;
        coordinates = new Coordinates(entity.x, entity.y);
        annualTurnover = Float.toString(entity.annualTurnover);
        fullName = entity.fullName;
        type = entity.type == null ? null : entity.type.name();
        postalAddress = new Address(entity.street, entity.zipCode);
    }
}
