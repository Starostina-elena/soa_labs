package lab.people.model;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlElementWrapper;
import jakarta.xml.bind.annotation.XmlRootElement;

import java.util.ArrayList;
import java.util.List;

@XmlRootElement(name = "persons")
@XmlAccessorType(XmlAccessType.FIELD)
public class PersonList {
    @XmlElementWrapper(name = "items")
    @XmlElement(name = "person")
    public List<PersonData> items = new ArrayList<>();

    public PersonList() {
    }

    public PersonList(List<PersonData> items) {
        this.items = items;
    }
}
