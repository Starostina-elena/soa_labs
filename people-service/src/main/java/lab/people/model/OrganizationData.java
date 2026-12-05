package lab.people.model;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Null;
import jakarta.validation.constraints.Size;
import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlRootElement;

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

    public OrganizationData(String name, long x, int y, float turnover, String fullName, Type type, String street, String zipCode) {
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
