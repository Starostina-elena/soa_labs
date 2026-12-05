package lab.people.repository;

import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;

import lab.people.api.ApiException;
import lab.people.config.HibernateConfig;
import lab.people.model.Model.Person;
import lab.people.model.Model.PersonInput;
import lab.people.model.PersonEntity;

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

    private Person view(PersonEntity person) {
        return new Person(person.id, person.name, person.getOrganizationIds().stream().sorted().toList());
    }

    public Person get(long id) {
        return sessions.fromTransaction(session -> view(find(session, id)));
    }

    public List<Person> all() {
        return sessions.fromTransaction(session -> {
            var builder = session.getCriteriaBuilder();
            var query = builder.createQuery(PersonEntity.class);
            var person = query.from(PersonEntity.class);
            person.fetch("organizationIds", JoinType.LEFT);

            query.select(person).distinct(true).where(builder.isFalse(person.get("deleted"))).orderBy(builder.asc(person.get("id")));

            return session.createSelectionQuery(query).getResultList().stream().map(this::view).toList();
        });
    }

    public Person create(PersonInput input) {
        return sessions.fromTransaction(session -> {
            var person = new PersonEntity();
            person.name = input.name;
            person.getOrganizationIds().addAll(input.organizationIds);
            session.persist(person);
            return view(person);
        });
    }

    public Person update(long id, PersonInput input) {
        return sessions.fromTransaction(session -> {
            var person = find(session, id);
            person.name = input.name;
            Set<Long> organizationIds = person.getOrganizationIds();
            organizationIds.clear();
            organizationIds.addAll(input.organizationIds);
            return view(person);
        });
    }

    public void delete(long id) {
        sessions.inTransaction(session -> find(session, id).deleted = true);
    }

    private List<PersonEntity> peopleInOrganizations(Session session, List<Long> organizationIds) {
        var builder = session.getCriteriaBuilder();
        var query = builder.createQuery(PersonEntity.class);
        var person = query.from(PersonEntity.class);
        person.fetch("organizationIds", JoinType.LEFT);

        var membership = person.<Set<Long>>get("organizationIds");
        var conditions = organizationIds.stream().map(id -> builder.isMember(id, membership)).toArray(Predicate[]::new);
        query.select(person).distinct(true).where(builder.or(conditions));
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
