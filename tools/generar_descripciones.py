#!/usr/bin/env python3
"""
PokeDexterity · Generador de sql/09_descripciones.sql

El dataset de PokéAPI no trae entrada de la Pokédex en español para los
Pokémon 899 a 1025 (Hisui y Paldea). El equipo los tradujo desde el texto
oficial en inglés en docs/descripciones_traducidas.csv (separador ';',
UTF-8). Este script convierte ese archivo en UPDATE de SQL.

Uso:
    python tools/generar_descripciones.py
"""
import csv
from pathlib import Path

RAIZ = Path(__file__).resolve().parent.parent
ENTRADA = RAIZ / "docs" / "descripciones_traducidas.csv"
SALIDA = RAIZ / "sql" / "09_descripciones.sql"


def sql_txt(texto):
    return "'" + texto.replace("'", "''") + "'"


def main():
    with open(ENTRADA, encoding="utf-8-sig", newline="") as f:
        filas = list(csv.DictReader(f, delimiter=";"))
    vacias = [f["numero_nacional"] for f in filas if not f["descripcion_es"].strip()]
    if vacias:
        raise SystemExit(f"Faltan traducciones: {vacias}")

    valores = ",\n".join(
        f"    ({int(f['numero_nacional'])}, {sql_txt(' '.join(f['descripcion_es'].split()))})"
        for f in sorted(filas, key=lambda x: int(x["numero_nacional"])))
    total = len(filas)

    SALIDA.write_text(f"""-- =====================================================================
-- PokeDexterity · 09_descripciones.sql   (ARCHIVO GENERADO: no editar a mano)
-- Generado con tools/generar_descripciones.py desde docs/descripciones_traducidas.csv.
-- Ejecutar conectado como postgres a la base "pokedex", después de 05.
--
-- Carga la descripción en español de los {total} Pokémon (899 a 1025) que el
-- dataset de PokéAPI solo trae en inglés. Las traducciones las hizo el equipo
-- a partir del texto oficial en inglés.
-- El CSV es la fuente de estas descripciones: se actualizan las que estén
-- vacías o sean distintas al texto del archivo. Se puede ejecutar varias veces
-- (si ya están al día, no cambia nada).
-- =====================================================================

BEGIN;

UPDATE pokemon p
SET descripcion = v.descripcion
FROM (VALUES
{valores}
) AS v(numero_nacional, descripcion)
WHERE p.numero_nacional = v.numero_nacional
  AND p.descripcion IS DISTINCT FROM v.descripcion;

-- Comprobación: si quedó alguno sin descripción, se revierte todo
DO $$
DECLARE
    faltantes INTEGER;
BEGIN
    SELECT count(*) INTO faltantes
    FROM pokemon WHERE numero_nacional BETWEEN 899 AND 1025 AND descripcion IS NULL;
    IF faltantes > 0 THEN
        RAISE EXCEPTION 'Quedaron % Pokémon sin descripción entre 899 y 1025', faltantes;
    END IF;
END;
$$;

COMMIT;
""", encoding="utf-8")
    print(f"Listo: {SALIDA.name} con {total} descripciones")


if __name__ == "__main__":
    main()
