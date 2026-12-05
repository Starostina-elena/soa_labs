package lab.organizations.model;

import jakarta.validation.constraints.Size;
import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;

@XmlAccessorType(XmlAccessType.FIELD)
public class StringFilter {
    @Size(min = 1, message = "Строка не должна быть пустой")
    public String eq;

    @Size(min = 1, message = "Строка не должна быть пустой")
    public String contains;
}
