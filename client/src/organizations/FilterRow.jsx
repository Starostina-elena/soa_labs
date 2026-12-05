import { typeNames, types } from '../api/index.js';

const comparisonOperators = [
    ['eq', '='],
    ['gt', '>'],
    ['gte', '>='],
    ['lt', '<'],
    ['lte', '<='],
];

const operatorsByKind = {
    string: [['eq', '='], ['contains', 'содержит']],
    type: [['eq', '='], ['in', 'в списке']],
    number: comparisonOperators,
    date: comparisonOperators,
};

export default function FilterRow({ kind, filter, onChange, onRemove }) {
    const operators = operatorsByKind[kind];
    let placeholder = '';
    if (kind === 'date') {
        placeholder = '2026-01-01T00:00:00Z';
    } else if (filter.op === 'in') {
        placeholder = 'PUBLIC, TRUST';
    }

    return (
        <div className="row">
            <label>
                Условие
                <select
                    value={filter.op}
                    onChange={(e) => onChange({ op: e.target.value, value: '' })}
                >
                    {operators.map(([operator, label]) => (
                        <option key={operator} value={operator}>
                            {label}
                        </option>
                    ))}
                </select>
            </label>
            <label>
                Значение
                {kind === 'type' && filter.op === 'eq' ? (
                    <select
                        required
                        value={filter.value}
                        onChange={(e) => onChange({ value: e.target.value })}
                    >
                        <option value="">Выберите тип</option>
                        {types.map((t) => (
                            <option key={t} value={t}>
                                {typeNames[t]}
                            </option>
                        ))}
                    </select>
                ) : (
                    <input
                        required
                        value={filter.value}
                        onChange={(e) => onChange({ value: e.target.value })}
                        placeholder={placeholder}
                    />
                )}
            </label>
            <button
                type="button"
                className="secondary"
                onClick={onRemove}
            >
                Убрать условие
            </button>
        </div>
    );
}
