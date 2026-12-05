package lab.people.model;

import jakarta.persistence.*;

import java.io.Serializable;
import java.util.Objects;

@Entity
@Table(name = "person_organizations")
@IdClass(Employment.Key.class)
public class Employment {
    @Id
    @Column(name = "person_id")
    public Long personId;

    @Id
    @Column(name = "organization_id")
    public Long organizationId;

    public static class Key implements Serializable {
        public Long personId;
        public Long organizationId;

        public Key() {
        }

        @Override
        public boolean equals(Object other) {
            if (!(other instanceof Key)) {
                return false;
            }
            Key key = (Key) other;
            return Objects.equals(personId, key.personId)
                    && Objects.equals(organizationId, key.organizationId);
        }

        @Override
        public int hashCode() {
            return Objects.hash(personId, organizationId);
        }
    }

    public Employment() {
    }

    public Employment(long personId, long organizationId) {
        this.personId = personId;
        this.organizationId = organizationId;
    }
}
