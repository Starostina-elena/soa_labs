package lab.organizations.repository;

import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.criteria.*;

import lab.organizations.api.ApiException;
import lab.organizations.config.HibernateConfig;
import lab.organizations.model.Condition;
import lab.organizations.model.Input;
import lab.organizations.model.OrganizationData;
import lab.organizations.model.OrganizationList;
import lab.organizations.model.SearchQuery;
import lab.organizations.model.Type;
import lab.organizations.model.OrganizationEntity;

import org.hibernate.*;
import org.hibernate.query.NullPrecedence;
import org.hibernate.query.criteria.JpaRoot;

import java.time.OffsetDateTime;
import java.util.*;

@ApplicationScoped
public class OrganizationStore {
    private SessionFactory sessions;

    @PostConstruct
    public void init() {
        sessions = HibernateConfig.create(OrganizationEntity.class);
    }

    private OrganizationEntity find(Session session, long id) {
        var organization = session.find(OrganizationEntity.class, id);
        if (organization == null || organization.deleted) throw ApiException.missing();
        return organization;
    }

    public OrganizationData create(Input input) {
        return sessions.fromTransaction(session -> {
            var organization = new OrganizationEntity(input);
            session.persist(organization);
            return new OrganizationData(organization);
        });
    }

    public OrganizationData get(long id) {
        return sessions.fromTransaction(session -> new OrganizationData(find(session, id)));
    }

    public OrganizationData update(long id, Input input) {
        return sessions.fromTransaction(session -> {
            var organization = find(session, id);
            organization.setData(input);
            return new OrganizationData(organization);
        });
    }

    public void delete(long id) {
        sessions.inTransaction(session -> find(session, id).deleted = true);
    }

    public void deleteType(Type type) {
        sessions.inTransaction(session -> {
            var organization = OrganizationRepository.findFirstActiveByType(session, type).orElseThrow(ApiException::missing);
            organization.deleted = true;
        });
    }

    private Expression<?> expression(JpaRoot<OrganizationEntity> root, String field) {
        return switch (field) {
            case "coordinates.x" -> root.get("x");
            case "coordinates.y" -> root.get("y");
            case "postalAddress.street" -> root.get("street");
            case "postalAddress.zipCode" -> root.get("zipCode");
            case "creationDate" -> root.get("created").cast(OffsetDateTime.class);
            default -> root.get(field);
        };
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private Predicate[] filters(CriteriaBuilder builder, JpaRoot<OrganizationEntity> root, List<Condition> conditions) {
        var predicates = new ArrayList<Predicate>();
        predicates.add(builder.isFalse(root.get("deleted")));

        for (Condition condition : conditions) {
            Expression field = expression(root, condition.field);
            Object value = condition.value;
            predicates.add(switch (condition.operation) {
                case "eq" -> builder.equal(field, value);
                case "gt" -> builder.greaterThan(field, (Comparable) value);
                case "gte" -> builder.greaterThanOrEqualTo(field, (Comparable) value);
                case "lt" -> builder.lessThan(field, (Comparable) value);
                case "lte" -> builder.lessThanOrEqualTo(field, (Comparable) value);
                case "contains" -> builder.gt(builder.locate(field, (String) value), 0);
                case "in" -> field.in((List<?>) value);
                default -> throw new IllegalArgumentException("Неизвестный оператор фильтра");
            });
        }

        return predicates.toArray(Predicate[]::new);
    }

    public OrganizationList search(SearchQuery request) {
        return sessions.fromTransaction(session -> {
            long total = count(session, request.filters);
            var builder = session.getCriteriaBuilder();
            var query = builder.createQuery(OrganizationEntity.class);
            var root = query.from(OrganizationEntity.class);
            query.select(root).where(filters(builder, root, request.filters));

            var order = new ArrayList<Order>();
            for (String key : request.sort) {
                boolean descending = key.startsWith("-");
                var field = expression(root, descending ? key.substring(1) : key);
                order.add((descending ? builder.desc(field) : builder.asc(field)).nullPrecedence(NullPrecedence.LAST));
            }
            order.add(builder.asc(root.get("id")));
            query.orderBy(order).offset((long) (request.page - 1) * request.size).fetch(request.size);

            var items = session.createSelectionQuery(query).getResultList().stream().map(OrganizationData::new).toList();
            return new OrganizationList(request.page, request.size, total, items);
        });
    }

    private long count(Session session, List<Condition> conditions) {
        var builder = session.getCriteriaBuilder();
        var query = builder.createQuery(Long.class);
        var organization = query.from(OrganizationEntity.class);
        query.select(builder.count(organization)).where(filters(builder, organization, conditions));
        return session.createSelectionQuery(query).getSingleResult();
    }

    public long countAnnualTurnover(float value) {
        var conditions = List.of(new Condition("annualTurnover", "gt", value));
        return sessions.fromTransaction(session -> count(session, conditions));
    }
}
