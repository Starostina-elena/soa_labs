import { useEffect, useRef, useState } from 'react';
import FilterRow from './FilterRow.jsx';

export default function ColumnFilter({ column, filters, busy, onApply, onClose }) {
    const [field, label, kind] = column;
    const emptyFilter = { field, op: kind === 'string' ? 'contains' : 'eq', value: '' };
    const [conditions, setConditions] = useState(filters.length ? filters : [emptyFilter]);
    const [error, setError] = useState(null);
    const dialog = useRef(null);

    useEffect(() => {
        dialog.current.showModal();
    }, []);

    function apply(nextConditions) {
        setError(null);
        onApply(nextConditions, setError);
    }

    return (
        <dialog
            ref={dialog}
            className="column-filter"
            aria-labelledby="column-filter-title"
            onClose={onClose}
            onCancel={(event) => {
                if (busy) {
                    event.preventDefault();
                }
            }}
        >
            <h3 id="column-filter-title">Фильтр: {label}</h3>
            <form
                onSubmit={(event) => {
                    event.preventDefault();
                    apply(conditions);
                }}
            >
                <fieldset disabled={busy}>
                    {conditions.map((filter, index) => (
                        <FilterRow
                            key={index}
                            kind={kind}
                            filter={filter}
                            onChange={(patch) => setConditions(conditions.map((condition, i) =>
                                i === index ? { ...condition, ...patch } : condition
                            ))}
                            onRemove={() => setConditions(conditions.filter((_, i) => i !== index))}
                        />
                    ))}
                    {error && (
                        <p role="alert" className="filter-error">
                            {[error.message, ...(error.details ?? [])].join(' ')}
                        </p>
                    )}
                    <div className="row filter-actions">
                        <button type="submit">Применить</button>
                        <button
                            type="button"
                            className="secondary"
                            onClick={() => setConditions([...conditions, emptyFilter])}
                        >
                            Добавить условие
                        </button>
                        {filters.length > 0 && (
                            <button type="button" className="secondary" onClick={() => apply([])}>
                                Сбросить фильтр
                            </button>
                        )}
                        <button type="button" className="secondary" onClick={() => dialog.current.close()}>
                            Закрыть
                        </button>
                    </div>
                </fieldset>
            </form>
        </dialog>
    );
}
