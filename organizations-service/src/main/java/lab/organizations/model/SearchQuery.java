package lab.organizations.model;

import java.util.List;

public final class SearchQuery {
    public final int page;
    public final int size;
    public final List<String> sort;
    public final List<Condition> filters;

    public SearchQuery(int page, int size, List<String> sort, List<Condition> filters) {
        this.page = page;
        this.size = size;
        this.sort = sort;
        this.filters = filters;
    }
}
