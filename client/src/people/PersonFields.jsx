export default function PersonFields({ name, ids, onNameChange, onIdsChange }) {
    return (
        <div className="fields">
            <label>
                Имя
                <input
                    required
                    value={name}
                    onChange={(e) => onNameChange(e.target.value)}
                />
            </label>
            <label>
                ID организаций через запятую
                <input
                    value={ids}
                    placeholder="1, 2, 3"
                    onChange={(e) => onIdsChange(e.target.value)}
                />
            </label>
        </div>
    );
}
