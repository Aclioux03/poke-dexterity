// PokeDexterity · interacciones puntuales (la validación real está en el servidor).
document.addEventListener('DOMContentLoaded', () => {
    // Formulario: el tipo secundario no puede ser igual al principal.
    const tipo1 = document.getElementById('idTipo1');
    const tipo2 = document.getElementById('idTipo2');
    if (tipo1 && tipo2) {
        const sincronizar = () => {
            for (const opcion of tipo2.options) {
                opcion.disabled = opcion.value !== '' && opcion.value === tipo1.value;
            }
            if (tipo2.value !== '' && tipo2.value === tipo1.value) {
                tipo2.value = '';
            }
        };
        tipo1.addEventListener('change', sincronizar);
        sincronizar();
    }
});
