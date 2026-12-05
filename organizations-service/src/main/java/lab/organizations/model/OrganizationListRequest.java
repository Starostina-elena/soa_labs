package lab.organizations.model;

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
    public String page;

    public String size;

    @XmlElementWrapper(name = "sort")
    @XmlElement(name = "string")
    public List<String> sort = new ArrayList<>();

    public Filters filters;
}
