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

    // Música: botón Sí/No. Nunca suena sola: solo si el usuario la activó.
    // La preferencia se guarda en el navegador y la posición de cada pista se
    // recuerda al cambiar de página (cada página recarga el HTML).
    const audio = document.getElementById('musica');
    const boton = document.getElementById('boton-musica');
    if (audio && boton) {
        const CLAVE = 'pokedexterity.musica';
        const clavePosicion = 'pokedexterity.musica.pos.' + audio.dataset.pista;
        const leer = (almacen, clave) => { try { return almacen.getItem(clave); } catch (e) { return null; } };
        const guardar = (almacen, clave, valor) => { try { almacen.setItem(clave, valor); } catch (e) { /* sin almacenamiento */ } };
        let activa = leer(localStorage, CLAVE) === 'si';
        audio.volume = 0.35;

        const pintar = () => {
            boton.setAttribute('aria-pressed', String(activa));
            boton.textContent = !activa ? '♪ Música: No'
                : (audio.paused ? '♪ Música: Sí (clic para reanudar)' : '♪ Música: Sí');
        };
        const reproducir = () => audio.play().catch(() => { /* el navegador pide un clic */ }).finally(pintar);

        audio.addEventListener('loadedmetadata', () => {
            const posicion = parseFloat(leer(sessionStorage, clavePosicion));
            if (!Number.isNaN(posicion) && posicion < audio.duration) {
                audio.currentTime = posicion;
            }
        }, { once: true });
        audio.addEventListener('play', pintar);
        audio.addEventListener('pause', pintar);

        boton.addEventListener('click', () => {
            if (activa && audio.paused) {          // activa pero bloqueada: reanudar
                reproducir();
                return;
            }
            activa = !activa;
            guardar(localStorage, CLAVE, activa ? 'si' : 'no');
            if (activa) { reproducir(); } else { audio.pause(); pintar(); }
        });
        window.addEventListener('pagehide', () => {
            guardar(sessionStorage, clavePosicion, String(audio.currentTime));
        });

        pintar();
        if (activa) { reproducir(); }
    }
});
