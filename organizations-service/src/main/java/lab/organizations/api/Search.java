package lab.organizations.api;

import lab.organizations.model.Condition;
import lab.organizations.model.Filters;
import lab.organizations.model.LongRange;
import lab.organizations.model.OrganizationListRequest;
import lab.organizations.model.Range;
import lab.organizations.model.SearchQuery;
import lab.organizations.model.StringFilter;
import lab.organizations.model.Type;
import lab.organizations.model.TypeFilter;

import java.util.*;

final class Search {
    final List<String> sort = new ArrayList<>();

    final List<Condition> filters = new ArrayList<>();

    static final Set<String> FIELDS = Set.of("id", "name", "coordinates.x", "coordinates.y", "creationDate", "annualTurnover", "fullName", "type", "postalAddress.street", "postalAddress.zipCode");

    static SearchQuery parse(OrganizationListRequest request) {
        var result = new Search();
        if (request == null) return new SearchQuery(1, 10, List.of(), List.of());
        var validation = new Validation();
        int page = pageNumber(request.page, "page", 1, validation);
        int size = pageNumber(request.size, "size", 10, validation);
        for (String key : request.sort) {
            if (key != null && FIELDS.contains(key.startsWith("-") ? key.substring(1) : key)) result.sort.add(key);
            else validation.error("sort", "Неизвестное поле сортировки: " + key);
        }
        Filters f = request.filters;
        if (f != null) {
            result.longRange(f.id, "id");
            result.strings(f.name, "name", validation);
            result.range(f.creationDate, "creationDate", validation);
            result.range(f.annualTurnover, "annualTurnover", validation);
            result.strings(f.fullName, "fullName", validation);
            result.types(f.type, validation);
            if (f.coordinates != null) {
                result.longRange(f.coordinates.x, "coordinates.x");
                result.longRange(f.coordinates.y, "coordinates.y");
            }
            if (f.postalAddress != null) {
                result.strings(f.postalAddress.street, "postalAddress.street", validation);
                result.strings(f.postalAddress.zipCode, "postalAddress.zipCode", validation);
            }
        }
        validation.finish();
        return new SearchQuery(page, size, result.sort, result.filters);
    }

    private static int pageNumber(Long value, String field, int fallback, Validation validation) {
        if (value == null) return fallback;
        if (value >= 1 && value <= Integer.MAX_VALUE) return value.intValue();
        validation.error(field, "Должно быть от 1 до 2147483647");
        return fallback;
    }

    private void range(Range filter, String field, Validation validation) {
        if (filter == null) return;
        String[] operations = {"eq", "gt", "gte", "lt", "lte"};
        String[] values = {filter.eq, filter.gt, filter.gte, filter.lt, filter.lte};
        for (int i = 0; i < operations.length; i++) {
            if (values[i] == null) continue;
            String path = "filters." + field + "." + operations[i];
            Object expected;
            if (field.equals("creationDate")) {
                expected = validation.date(values[i], path);
            } else {
                expected = validation.decimal(values[i], path, false);
            }
            String operation = operations[i];
            if (expected != null) filters.add(new Condition(field, operation, expected));
        }
    }

    private void longRange(LongRange range, String field) {
        if (range == null) return;
        if (range.eq != null) filters.add(new Condition(field, "eq", range.eq));
        if (range.gt != null) filters.add(new Condition(field, "gt", range.gt));
        if (range.gte != null) filters.add(new Condition(field, "gte", range.gte));
        if (range.lt != null) filters.add(new Condition(field, "lt", range.lt));
        if (range.lte != null) filters.add(new Condition(field, "lte", range.lte));
    }

    private void strings(StringFilter filter, String field, Validation validation) {
        if (filter == null) return;
        String equal = validation.string(filter.eq, "filters." + field + ".eq", false, true);
        String contains = validation.string(filter.contains, "filters." + field + ".contains", false, true);
        if (equal != null) filters.add(new Condition(field, "eq", equal));
        if (contains != null) filters.add(new Condition(field, "contains", contains));
    }

    private void types(TypeFilter filter, Validation validation) {
        if (filter == null) return;
        Type equal = validation.type(filter.eq, "filters.type.eq");
        if (equal != null) filters.add(new Condition("type", "eq", equal));
        if (filter.in != null) {
            var allowed = new LinkedHashSet<Type>();
            for (String value : filter.in) {
                Type type = validation.type(value, "filters.type.in");
                if (type != null) allowed.add(type);
            }
            filters.add(new Condition("type", "in", List.copyOf(allowed)));
        }
    }
}
