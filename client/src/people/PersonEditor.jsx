import { useState } from 'react';
import { api, personXml } from '../api/index.js';
import PersonFields from './PersonFields.jsx';

export default function PersonEditor({ person, act, busy, onSave, onCancel }) {
    const [name, setName] = useState(person.name);
    const [ids, setIds] = useState(person.organizationIds.join(', '));
    return (
        <section>
            <h2>Изменить сотрудника №{person.id}</h2>
            <form
                onSubmit={(e) => {
                    e.preventDefault();
                    act(async () => {
                        await api('people', `/persons/${person.id}`, 'PATCH', personXml(name, ids));
                        await onSave();
                    }, 'Сотрудник изменён.');
                }}
            >
                <fieldset disabled={busy}>
                    <PersonFields name={name} ids={ids} onNameChange={setName} onIdsChange={setIds} />
                    <button>Сохранить сотрудника</button>
                    <button type="button" className="secondary" onClick={onCancel}>
                        Назад к сотрудникам
                    </button>
                </fieldset>
            </form>
        </section>
    );
}
