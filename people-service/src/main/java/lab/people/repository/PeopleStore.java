package lab.people.repository;

import jakarta.persistence.criteria.JoinType;

import lab.people.api.ApiException;
import lab.people.config.HibernateConfig;
import lab.people.model.Person;
import lab.people.model.PersonInput;
import lab.people.model.PersonEntity;
import lab.people.model.PersonEntity_;

import org.hibernate.Session;
import org.hibernate.SessionFactory;

import java.util.List;
import java.util.Set;

public final class PeopleStore {
    private final SessionFactory sessions = HibernateConfig.create(PersonEntity.class);

    private PersonEntity find(Session session, long id) {
        var person = session.find(PersonEntity.class, id);
        if (person == null || person.deleted) {
            throw ApiException.missing("id");
        }
        return person;
    }

    private Person toPerson(PersonEntity person) {
        return new Person(person.id, person.name, person.getOrganizationIds().stream().sorted().toList());
    }

    public Person get(long id) {
        try (Session session = sessions.openSession()) {
            PersonEntity person = find(session, id);
            List<Long> organizationIds = person.getOrganizationIds().stream().sorted().toList();
            return new Person(person.id, person.name, organizationIds);
        }
    }

    public List<Person> all() {
        try (Session session = sessions.openSession()) {
            return PersonRepository.findActive(session).stream().map(this::toPerson).toList();
        }
    }

    public Person create(PersonInput input) {
        return sessions.fromTransaction(session -> {
            var person = new PersonEntity();
            person.name = input.name;
            person.getOrganizationIds().addAll(input.organizationIds);
            session.persist(person);
            return toPerson(person);
        });
    }

    public Person update(long id, PersonInput input) {
        return sessions.fromTransaction(session -> {
            var person = find(session, id);
            person.name = input.name;
            Set<Long> organizationIds = person.getOrganizationIds();
            organizationIds.clear();
            organizationIds.addAll(input.organizationIds);
            return toPerson(person);
        });
    }

    public void delete(long id) {
        sessions.inTransaction(session -> find(session, id).deleted = true);
    }

    private List<PersonEntity> peopleInOrganizations(Session session, List<Long> organizationIds) {
        var query = session.getCriteriaBuilder().createQuery(PersonEntity.class);
        var person = query.from(PersonEntity.class);
        person.fetch(PersonEntity_.organizationIds, JoinType.LEFT);
        query.select(person).distinct(true).where(person.join(PersonEntity_.organizationIds).in(organizationIds));
        return session.createSelectionQuery(query).getResultList();
    }

    public void fire(long organizationId) {
        sessions.inTransaction(session -> {
            for (PersonEntity person : peopleInOrganizations(session, List.of(organizationId))) {
                person.getOrganizationIds().remove(organizationId);
            }
        });
    }

    public void moveEmployees(long firstId, long secondId, long newOrganizationId) {
        var sourceIds = List.of(firstId, secondId);
        sessions.inTransaction(session -> {
            for (PersonEntity person : peopleInOrganizations(session, sourceIds)) {
                Set<Long> organizationIds = person.getOrganizationIds();
                organizationIds.removeAll(sourceIds);
                if (!person.deleted) {
                    organizationIds.add(newOrganizationId);
                }
            }
        });
    }
}
