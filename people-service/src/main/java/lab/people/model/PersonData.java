package lab.people.model;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Null;
import jakarta.validation.constraints.Size;
import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlElementWrapper;
import jakarta.xml.bind.annotation.XmlRootElement;

import java.util.List;

@XmlRootElement(name = "person")
@XmlAccessorType(XmlAccessType.FIELD)
public class PersonData {
    @Null(message = "Поле доступно только для чтения")
    public Long id;

    @NotNull(message = "Обязательное поле")
    @Size(min = 1, message = "Строка не должна быть пустой")
    public String name;

    @Null(message = "Поле доступно только для чтения")
    public Boolean deleted;

    @XmlElementWrapper(name = "organizationIds")
    @XmlElement(name = "organizationId")
    public List<@NotNull(message = "Обязательное поле") @Min(value = 1, message = "ID должен быть >= 1") Long> organizationIds;

    @XmlElementWrapper(name = "organizations")
    @XmlElement(name = "organization")
    @Null(message = "Поле доступно только для чтения")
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
