document.addEventListener('DOMContentLoaded', function () {
    const container = document.getElementById('lignes-container');
    const template = document.getElementById('ligne-template');
    const addButton = document.getElementById('btn-add-ligne');

    function renumber() {
        const rows = container.querySelectorAll('.ligne-row');
        rows.forEach(function (row, index) {
            row.querySelectorAll('[name]').forEach(function (field) {
                field.name = field.name.replace(/lignes\[\d+\]/, 'lignes[' + index + ']');
            });
        });
    }

    addButton.addEventListener('click', function () {
        const index = container.querySelectorAll('.ligne-row').length;
        const clone = template.content.cloneNode(true);
        clone.querySelectorAll('[name]').forEach(function (field) {
            field.name = field.name.replace('__INDEX__', index);
        });
        container.appendChild(clone);
    });

    container.addEventListener('click', function (event) {
        if (event.target.classList.contains('btn-remove-ligne')) {
            const row = event.target.closest('.ligne-row');
            if (container.querySelectorAll('.ligne-row').length > 1) {
                row.remove();
                renumber();
            } else {
                alert('Une commande doit contenir au moins une ligne.');
            }
        }
    });
});