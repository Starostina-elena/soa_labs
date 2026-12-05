package lab.organizations.model;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlElementWrapper;
import jakarta.xml.bind.annotation.XmlRootElement;

import java.util.ArrayList;
import java.util.List;

@XmlRootElement(name = "organizationListRequest")
@XmlAccessorType(XmlAccessType.FIELD)
public class OrganizationListRequest {
    @Min(value = 1, message = "Должно быть от 1 до 2147483647")
    @Max(value = Integer.MAX_VALUE, message = "Должно быть от 1 до 2147483647")
    public Long page;

    @Min(value = 1, message = "Должно быть от 1 до 2147483647")
    @Max(value = Integer.MAX_VALUE, message = "Должно быть от 1 до 2147483647")
    public Long size;

    @XmlElementWrapper(name = "sort")
    @XmlElement(name = "string")
    public List<String> sort = new ArrayList<>();

    @Valid
    public Filters filters;
}
