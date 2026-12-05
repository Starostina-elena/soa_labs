package lab.organizations.model;

import jakarta.persistence.*;

import lab.organizations.model.Model.*;

import org.hibernate.annotations.Formula;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;

@Entity(name = "Organization")
@Table(name = "organizations")
public class OrganizationEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @Column(length = 64)
    public String created;

    @Formula("created::timestamptz")
    public OffsetDateTime creationDate;

    public boolean deleted;

    public String name;
    public long x;
    public long y;

    @Column(name = "turnover")
    public float annualTurnover;

    @Column(name = "full_name")
    public String fullName;

    @Enumerated(EnumType.STRING)
    @Column(name = "org_type")
    public Type type;

    public String street;

    @Column(name = "zip_code")
    public String zipCode;

    public OrganizationEntity() {
    }

    public OrganizationEntity(Input data) {
        created = OffsetDateTime.now(ZoneOffset.UTC).toString();
        setData(data);
    }

    public void setData(Input data) {
        name = data.name;
        x = data.x;
        y = data.y;
        annualTurnover = data.annualTurnover;
        fullName = data.fullName;
        type = data.type;
        street = data.street;
        zipCode = data.zipCode;
    }

    public Organization toModel() {
        Input data = new Input(name, x, y, annualTurnover, fullName, type, street, zipCode);
        return new Organization(id, OffsetDateTime.parse(created), deleted, data);
    }
}
