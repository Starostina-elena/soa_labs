package lab.organizations.api;

import java.time.OffsetDateTime;
import java.time.format.DateTimeParseException;
import java.util.*;

import jakarta.validation.Validator;
import lab.organizations.model.Detail;
import lab.organizations.model.Input;
import lab.organizations.model.OrganizationData;
import lab.organizations.model.Type;

public final class Validation {
    private final List<Detail> errors = new ArrayList<>();

    void error(String field, String message) {
        errors.add(new Detail(field, message));
    }

    void validate(Validator validator, Object body) {
        for (var violation : validator.validate(body)) {
            error(violation.getPropertyPath().toString(), violation.getMessage());
        }
    }

    Float decimal(String value, String field, boolean required) {
        if (value == null) {
            if (required) error(field, "Обязательное поле");
            return null;
        }
        float number;
        try {
            number = Float.parseFloat(value.trim());
        } catch (NumberFormatException e) {
            number = Float.NaN;
        }
        if (Float.isFinite(number)) return number;
        error(field, "Ожидается конечное число float");
        return null;
    }

    OffsetDateTime date(String value, String field) {
        try {
            return OffsetDateTime.parse(value.trim());
        } catch (DateTimeParseException e) {
            error(field, "Ожидается date-time с часовым поясом");
            return null;
        }
    }

    Type type(String value, String field) {
        if (value == null) return null;
        try {
            return Type.valueOf(value.trim());
        } catch (IllegalArgumentException e) {
            error(field, "Допустимы PUBLIC, TRUST, OPEN_JOINT_STOCK_COMPANY");
            return null;
        }
    }

    void finish() {
        if (!errors.isEmpty()) throw new ApiException(400, "Некорректный запрос", errors);
    }

    static long id(String raw) {
        var validation = new Validation();
        Long id = validation.positiveId(raw, "id");
        validation.finish();
        return id;
    }

    Long positiveId(String raw, String field) {
        long id;
        try {
            id = Long.parseLong(raw);
        } catch (NumberFormatException e) {
            id = 0;
        }
        if (id > 0) return id;
        error(field, "Ожидается целое число int64 >= 1");
        return null;
    }

    Input input(OrganizationData data, Validator validator) {
        if (data == null) {
            error("body", "Тело запроса обязательно");
            return null;
        }
        validate(validator, data);
        Float turnover = decimal(data.annualTurnover, "annualTurnover", false);
        if (turnover != null && turnover <= 0) error("annualTurnover", "Должно быть > 0");
        Type type = type(data.type, "type");
        if (!errors.isEmpty()) return null;

        var coordinates = data.coordinates;
        var address = data.postalAddress;
        return new Input(data.name, coordinates.x, coordinates.y, turnover, data.fullName, type, address.street, address.zipCode);
    }
}
