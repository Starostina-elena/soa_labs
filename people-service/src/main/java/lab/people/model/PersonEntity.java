package lab.people.model;

import jakarta.persistence.*;

import org.hibernate.annotations.FetchMode;
import org.hibernate.annotations.FetchProfile;

import java.util.HashSet;
import java.util.Set;

@Entity(name = "Person")
@Table(name = "persons")
@FetchProfile(name = "person-with-organizations", fetchOverrides = @FetchProfile.FetchOverride(entity = PersonEntity.class, association = "organizationIds", mode = FetchMode.JOIN))
public class PersonEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    public String name;

    public boolean deleted;

    @ElementCollection
    @CollectionTable(name = "person_organizations", joinColumns = @JoinColumn(name = "person_id"))
    @Column(name = "organization_id", nullable = false)
    private Set<Long> organizationIds = new HashSet<>();

    public Set<Long> getOrganizationIds() {
        return organizationIds;
    }
}
