package lab.people.model;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlElementWrapper;
import jakarta.xml.bind.annotation.XmlRootElement;

import java.util.List;

@XmlRootElement(name = "person")
@XmlAccessorType(XmlAccessType.FIELD)
public class PersonData {
    public Long id;

    public String name;

    public Boolean deleted;

    @XmlElementWrapper(name = "organizationIds")
    @XmlElement(name = "organizationId")
    public List<Long> organizationIds;

    @XmlElementWrapper(name = "organizations")
    @XmlElement(name = "organization")
    public List<OrganizationData> organizations;

    public PersonData() {
    }

    public PersonData(Person person, List<OrganizationRef> references) {
        id = person.id;
        name = person.name;
        deleted = false;
        organizationIds = references.stream().map(ref -> ref.id).toList();
        organizations = references.stream().map(OrganizationData::new).toList();
    }
}
