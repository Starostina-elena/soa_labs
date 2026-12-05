package lab.people.service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import lab.people.api.ApiException;
import lab.people.client.OrganizationClient;
import lab.people.model.Model.Detail;
import lab.people.model.Model.Input;
import lab.people.model.Model.OrganizationRef;
import lab.people.model.Model.Person;
import lab.people.model.Model.PersonInput;
import lab.people.repository.PeopleStore;

public final class PeopleService {
    private final PeopleStore store;
    private final OrganizationClient organizations;

    public PeopleService(PeopleStore store, OrganizationClient organizations) {
        this.store = store;
        this.organizations = organizations;
    }

    public static final class View {
        public final Person person;
        public final List<OrganizationRef> references;

        public View(Person person, List<OrganizationRef> references) {
            this.person = person;
            this.references = references;
        }
    }

    private List<OrganizationRef> references(Person person, Map<Long, OrganizationRef> cache) {
        var references = new ArrayList<OrganizationRef>();
        for (long id : person.organizationIds) {
            if (!cache.containsKey(id)) {
                cache.put(id, organizations.find(id));
            }
            OrganizationRef organization = cache.get(id);
            if (organization != null) {
                references.add(organization);
            }
        }
        return references;
    }

    public List<View> all() {
        Map<Long, OrganizationRef> cache = new HashMap<>();
        List<View> people = new ArrayList<>();
        for (Person person : store.all()) {
            people.add(new View(person, references(person, cache)));
        }
        return people;
    }

    public View get(long id) {
        Person person = store.get(id);
        return new View(person, references(person, new HashMap<>()));
    }

    private List<OrganizationRef> requireOrganizations(PersonInput input) {
        var errors = new ArrayList<Detail>();
        var refs = new ArrayList<OrganizationRef>();
        for (int i = 0; i < input.organizationIds.size(); i++) {
            OrganizationRef ref = organizations.find(input.organizationIds.get(i));
            if (ref == null) {
                errors.add(new Detail("organizationIds[" + i + "]",
                        "Организация не существует или удалена"));
            } else {
                refs.add(ref);
            }
        }
        if (!errors.isEmpty()) {
            throw new ApiException(400, "Некорректные организации сотрудника", errors);
        }
        return refs;
    }

    public View create(PersonInput input) {
        var refs = requireOrganizations(input);
        return new View(store.create(input), refs);
    }

    public View update(long id, PersonInput input) {
        store.get(id);
        var refs = requireOrganizations(input);
        return new View(store.update(id, input), refs);
    }

    public void delete(long id) {
        store.delete(id);
    }

    public void fire(long id) {
        if (organizations.find(id) == null) {
            throw ApiException.missing("id");
        }
        store.fire(id);
    }

    public OrganizationRef merge(long firstId, long secondId, Input input) {
        if (firstId == secondId) {
            throw ApiException.bad("id2", "Для объединения нужны две разные организации");
        }

        var errors = new ArrayList<Detail>();
        if (organizations.find(firstId) == null) {
            errors.add(new Detail("id1", "Организация не найдена"));
        }
        if (organizations.find(secondId) == null) {
            errors.add(new Detail("id2", "Организация не найдена"));
        }
        if (!errors.isEmpty()) {
            throw new ApiException(404, "Исходные организации не найдены", errors);
        }

        OrganizationRef created = organizations.create(input);
        store.moveEmployees(firstId, secondId, created.id);
        organizations.delete(firstId);
        organizations.delete(secondId);
        return created;
    }
}
