package lab.organizations.model;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlElementWrapper;
import jakarta.xml.bind.annotation.XmlRootElement;

import java.util.ArrayList;
import java.util.List;

@XmlRootElement(name = "organizations")
@XmlAccessorType(XmlAccessType.FIELD)
public class OrganizationList {
    public int page;

    public int size;

    public long total;

    @XmlElementWrapper(name = "items")
    @XmlElement(name = "organization")
    public List<OrganizationData> items = new ArrayList<>();

    public OrganizationList() {
    }

    public OrganizationList(int page, int size, long total, List<Organization> items) {
        this.page = page;
        this.size = size;
        this.total = total;
        this.items = items.stream().map(OrganizationData::new).toList();
    }
}
