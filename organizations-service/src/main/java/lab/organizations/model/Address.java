package lab.organizations.model;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;

@XmlAccessorType(XmlAccessType.FIELD)
public class Address {
    @NotNull(message = "Обязательное поле")
    @Size(min = 1, message = "Строка не должна быть пустой")
    public String street;

    @NotNull(message = "Обязательное поле")
    public String zipCode;

    public Address() {
    }

    public Address(String street, String zipCode) {
        this.street = street;
        this.zipCode = zipCode;
    }
}
