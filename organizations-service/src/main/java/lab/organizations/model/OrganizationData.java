package lab.organizations.model;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Null;
import jakarta.validation.constraints.Size;
import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlRootElement;

import java.time.OffsetDateTime;
import java.time.temporal.ChronoUnit;

@XmlRootElement(name = "organization")
@XmlAccessorType(XmlAccessType.FIELD)
public class OrganizationData {
    @Null(message = "Поле доступно только для чтения")
    public Long id;

    @Null(message = "Поле доступно только для чтения")
    public String creationDate;

    @Null(message = "Поле доступно только для чтения")
    public Boolean deleted;

    @NotNull(message = "Обязательное поле")
    @Size(min = 1, message = "Строка не должна быть пустой")
    public String name;

    @NotNull(message = "Обязательное поле")
    @Valid
    public Coordinates coordinates;

    @NotNull(message = "Обязательное поле")
    public String annualTurnover;

    @NotNull(message = "Обязательное поле")
    public String fullName;

    public String type;

    @NotNull(message = "Обязательное поле")
    @Valid
    public Address postalAddress;

    public OrganizationData() {
    }

    public OrganizationData(OrganizationEntity entity) {
        id = entity.id;
        creationDate = OffsetDateTime.parse(entity.created).toInstant().truncatedTo(ChronoUnit.SECONDS).toString();
        deleted = entity.deleted;
        name = entity.name;
        coordinates = new Coordinates(entity.x, Math.toIntExact(entity.y));
        annualTurnover = Float.toString(entity.annualTurnover);
        fullName = entity.fullName;
        type = entity.type == null ? null : entity.type.name();
        postalAddress = new Address(entity.street, entity.zipCode);
    }
}
