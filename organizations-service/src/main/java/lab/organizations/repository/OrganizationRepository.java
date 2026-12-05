package lab.organizations.repository;

import lab.organizations.model.Model.Type;
import lab.organizations.model.OrganizationEntity;
import lab.organizations.model.OrganizationEntity_;

import org.hibernate.Session;
import org.hibernate.annotations.processing.Find;
import org.hibernate.query.Order;
import org.hibernate.query.Page;

import java.util.List;
import java.util.Optional;

interface OrganizationRepository {
    @Find
    List<OrganizationEntity> findByType(Session session, Type type, boolean deleted, Page page, Order<? super OrganizationEntity> order);

    static Optional<OrganizationEntity> findFirstActiveByType(Session session, Type type) {
        return OrganizationRepository_.findByType(session, type, false, Page.first(1), Order.asc(OrganizationEntity_.id)).stream().findFirst();
    }
}
