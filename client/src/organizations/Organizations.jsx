import { useEffect, useState } from 'react';
import {
    api,
    types,
    typeNames,
    fields,
    emptyOrganization,
    text,
    organizationXml,
    readOrganization,
    searchXml,
} from '../api/index.js';
import OrganizationFields from './OrganizationFields.jsx';
import OrganizationEditor from './OrganizationEditor.jsx';
import Merge from './Merge.jsx';
import ColumnFilter from './ColumnFilter.jsx';

const defaultPageSize = '10';
const columnLabels = {
    'coordinates.x': 'X',
    'coordinates.y': 'Y',
    annualTurnover: 'Оборот',
};
const columnCount = fields.length + 1;

export default function Organizations({ act, busy }) {
    const [items, setItems] = useState([]);
    const [page, setPage] = useState(1);
    const [size, setSize] = useState(defaultPageSize);
    const [total, setTotal] = useState(0);
    const [applied, setApplied] = useState({ size: defaultPageSize, sorting: [], filters: [] });
    const [filterColumn, setFilterColumn] = useState(null);
    const [form, setForm] = useState({ ...emptyOrganization });
    const [editing, setEditing] = useState(null);
    const [deleteType, setDeleteType] = useState('PUBLIC');
    const [turnover, setTurnover] = useState('100');
    const [count, setCount] = useState(null);

    async function load(number = page, criteria = applied) {
        const doc = await api(
            'org',
            '/organizations/search',
            'POST',
            searchXml(number, criteria.size, criteria.sorting, criteria.filters),
        );
        setItems([...doc.querySelectorAll('items > organization')].map(readOrganization));
        setTotal(Number(text(doc, 'total')));
        setPage(number);
        setApplied(criteria);
    }
    useEffect(() => {
        act(() => load(1));
    }, []);
    async function open(id) {
        const doc = await api('org', `/organizations/${encodeURIComponent(id)}`);
        setEditing(readOrganization(doc.documentElement));
    }
    function reset() {
        setForm({ ...emptyOrganization });
    }
    function applyColumnFilters(conditions, onError) {
        const filters = applied.filters.filter(({ field }) => field !== filterColumn[0]);
        act(async () => {
            try {
                await load(1, { ...applied, filters: [...filters, ...conditions] });
                setFilterColumn(null);
            } catch (error) {
                onError(error);
            }
        });
    }

    async function removeOrganization(id) {
        await api('org', `/organizations/${id}`, 'DELETE');
        await load();
    }

    function toggleSort(field) {
        const sorting = [...applied.sorting];
        const index = sorting.findIndex((sort) => sort.field === field);

        if (index === -1) {
            sorting.push({ field, desc: false });
        } else if (sorting[index].desc) {
            sorting.splice(index, 1);
        } else {
            sorting[index] = { field, desc: true };
        }

        act(() => load(1, { ...applied, sorting }));
    }

    if (editing)
        return (
            <OrganizationEditor
                organization={editing}
                act={act}
                busy={busy}
                onSave={async () => {
                    await load();
                    setEditing(null);
                }}
                onCancel={() => setEditing(null)}
            />
        );

    return (
        <>
            <section>
                <h2>Организации</h2>
                <form
                    className="row"
                    onSubmit={(event) => {
                        event.preventDefault();
                        act(() => load(1, { ...applied, size }));
                    }}
                >
                    <label>
                        Записей на странице
                        <input
                            type="number"
                            min="1"
                            max="2147483647"
                            required
                            disabled={busy}
                            value={size}
                            onChange={(event) => setSize(event.target.value)}
                        />
                    </label>
                    <button type="submit" disabled={busy}>Показать</button>
                    <button
                        type="button"
                        className="secondary"
                        disabled={busy || (!applied.sorting.length && !applied.filters.length)}
                        onClick={() => act(() => load(1, { ...applied, sorting: [], filters: [] }))}
                    >
                        Очистить условия
                    </button>
                </form>
                <p>Найдено: {total}</p>
                <div className="table-wrap">
                    <table className="organizations-table">
                        <thead>
                            <tr>
                                {fields.map((column) => {
                                    const [field, label] = column;
                                    const count = applied.filters.filter((filter) => filter.field === field).length;
                                    const sortIndex = applied.sorting.findIndex((sort) => sort.field === field);
                                    const sort = applied.sorting[sortIndex];
                                    const direction = sort?.desc ? 'descending' : 'ascending';
                                    const sortStatus = sort
                                        ? (sort.desc ? 'по убыванию' : 'по возрастанию')
                                        : 'выключена';
                                    const priority = sort && applied.sorting.length > 1 ? sortIndex + 1 : null;

                                    return (
                                        <th
                                            key={field}
                                            scope="col"
                                            aria-sort={sortIndex === 0 ? direction : undefined}
                                        >
                                            <button
                                                type="button"
                                                className="column-sort"
                                                disabled={busy}
                                                aria-label={`Сортировка: ${label}, ${sortStatus}${priority ? `, приоритет ${priority}` : ''}`}
                                                title={sort ? (sort.desc ? 'Убрать сортировку' : 'По убыванию') : 'По возрастанию'}
                                                onClick={() => toggleSort(field)}
                                            >
                                                {columnLabels[field] ?? label}
                                                <span aria-hidden="true">
                                                    {sort ? (sort.desc ? '↓' : '↑') : '↕'}{priority}
                                                </span>
                                            </button>
                                            <button
                                                type="button"
                                                className={count ? 'filter-button' : 'filter-button secondary'}
                                                disabled={busy}
                                                aria-haspopup="dialog"
                                                aria-label={`Фильтр: ${label}${count ? `, условий: ${count}` : ''}`}
                                                onClick={() => setFilterColumn(column)}
                                            >
                                                {count ? `Фильтр (${count})` : 'Фильтр'}
                                            </button>
                                        </th>
                                    );
                                })}
                                <th scope="col">Действия</th>
                            </tr>
                        </thead>
                        <tbody>
                            {items.map((o) => (
                                <tr key={o.id}>
                                    <td>{o.id}</td>
                                    <td>{o.name}</td>
                                    <td>{o.x}</td>
                                    <td>{o.y}</td>
                                    <td>{new Date(o.creationDate).toLocaleString('ru-RU')}</td>
                                    <td>{o.annualTurnover}</td>
                                    <td>{o.fullName || '—'}</td>
                                    <td>{typeNames[o.type] || '—'}</td>
                                    <td>{o.street}</td>
                                    <td>{o.zipCode || '—'}</td>
                                    <td>
                                        <button
                                            disabled={busy}
                                            onClick={() => act(() => open(o.id))}
                                        >
                                            Изменить
                                        </button>
                                        <button
                                            disabled={busy}
                                            className="secondary"
                                            onClick={() =>
                                                act(() => removeOrganization(o.id), 'Организация удалена.')
                                            }
                                        >
                                            Удалить
                                        </button>
                                    </td>
                                </tr>
                            ))}
                            {!items.length && (
                                <tr>
                                    <td colSpan={columnCount}>Организаций нет</td>
                                </tr>
                            )}
                        </tbody>
                    </table>
                </div>
                {filterColumn && (
                    <ColumnFilter
                        column={filterColumn}
                        filters={applied.filters.filter(({ field }) => field === filterColumn[0])}
                        busy={busy}
                        onApply={applyColumnFilters}
                        onClose={() => setFilterColumn(null)}
                    />
                )}
                <form
                    className="row"
                    onSubmit={(e) => {
                        e.preventDefault();
                        act(() => load(Number(page)));
                    }}
                >
                    <button
                        type="button"
                        disabled={busy || Number(page) <= 1}
                        onClick={() => act(() => load(Number(page) - 1))}
                    >
                        Назад
                    </button>
                    <label>
                        Страница
                        <input
                            type="number"
                            min="1"
                            max="2147483647"
                            required
                            value={page}
                            onChange={(e) => setPage(e.target.value)}
                        />
                    </label>
                    <button disabled={busy} type="submit">
                        Перейти
                    </button>
                    <button
                        type="button"
                        disabled={busy || Number(page) * Number(applied.size) >= total}
                        onClick={() => act(() => load(Number(page) + 1))}
                    >
                        Дальше
                    </button>
                </form>
            </section>
            <section>
                <h2>Новая организация</h2>
                <form
                    onSubmit={(e) => {
                        e.preventDefault();
                        act(async () => {
                            await api('org', '/organizations', 'POST', organizationXml(form));
                            reset();
                            await load(1);
                        }, 'Организация создана.');
                    }}
                >
                    <fieldset disabled={busy}>
                        <OrganizationFields value={form} onChange={setForm} />
                        <button>Создать организацию</button>
                        <button type="button" className="secondary" onClick={reset}>
                            Очистить
                        </button>
                    </fieldset>
                </form>
            </section>
            <section>
                <h2>Дополнительные операции</h2>
                <form
                    className="row"
                    onSubmit={(e) => {
                        e.preventDefault();
                        act(async () => {
                            const doc = await api(
                                'org',
                                `/organizations/count-annual-turnover?annualTurnover=${encodeURIComponent(turnover)}`,
                            );
                            setCount(text(doc, 'count'));
                        });
                    }}
                >
                    <label>
                        Оборот больше
                        <input
                            required
                            type="number"
                            min="0"
                            step="any"
                            value={turnover}
                            onChange={(e) => setTurnover(e.target.value)}
                        />
                    </label>
                    <button disabled={busy}>Посчитать</button>
                    {count !== null && <span role="status">Количество: {count}</span>}
                </form>
                <form
                    className="row"
                    onSubmit={(e) => {
                        e.preventDefault();
                        act(async () => {
                            await api('org', `/organizations/type/${deleteType}`, 'DELETE');
                            reset();
                            await load(1);
                        }, 'Организация удалена.');
                    }}
                >
                    <label>
                        Тип для удаления
                        <select value={deleteType} onChange={(e) => setDeleteType(e.target.value)}>
                            {types.map((t) => (
                                <option key={t} value={t}>
                                    {typeNames[t]}
                                </option>
                            ))}
                        </select>
                    </label>
                    <button disabled={busy} className="secondary">
                        Удалить одну организацию
                    </button>
                </form>
                <Merge
                    act={act}
                    busy={busy}
                    onMerge={async () => {
                        await load(1);
                        setCount(null);
                    }}
                />
            </section>
        </>
    );
}
