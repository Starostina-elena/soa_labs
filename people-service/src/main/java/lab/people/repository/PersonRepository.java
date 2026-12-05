package lab.people.repository;

import lab.people.model.PersonEntity;
import lab.people.model.PersonEntity_;

import org.hibernate.Session;
import org.hibernate.annotations.processing.Find;
import org.hibernate.query.Order;

import java.util.List;

interface PersonRepository {
    @Find(enabledFetchProfiles = "person-with-organizations")
    List<PersonEntity> findAll(Session session, boolean deleted, Order<? super PersonEntity> order);

    static List<PersonEntity> findActive(Session session) {
        return PersonRepository_.findAll(session, false, Order.asc(PersonEntity_.id)).stream().distinct().toList();
    }
}
