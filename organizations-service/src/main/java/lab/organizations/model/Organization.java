package lab.organizations.model;

import java.time.OffsetDateTime;

public final class Organization {
    public final long id;
    public final OffsetDateTime creationDate;
    public final boolean deleted;
    public final Input data;

    public Organization(long id, OffsetDateTime creationDate, boolean deleted, Input data) {
        this.id = id;
        this.creationDate = creationDate;
        this.deleted = deleted;
        this.data = data;
    }
}
