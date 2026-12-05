package lab.organizations.model;

import jakarta.validation.Valid;
import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;

@XmlAccessorType(XmlAccessType.FIELD)
public class AddressFilter {
    @Valid
    public StringFilter street;

    @Valid
    public StringFilter zipCode;
}
