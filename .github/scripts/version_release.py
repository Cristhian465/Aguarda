"""Calcula la versión del próximo release a partir de etiquetas y commits."""

import os
from pathlib import Path
import re
import subprocess


def git(*args):
    return subprocess.check_output(["git", *args], encoding="utf-8").strip()


def version(tag):
    match = re.fullmatch(r"v(\d+)\.(\d+)(?:\.(\d+))?", tag)
    if match:
        return tuple(int(number or 0) for number in match.groups())
    return None


def calcular():
    tags = [(version(tag), tag) for tag in git("tag", "--list", "v*").splitlines() if version(tag)]
    actuales = set(git("tag", "--points-at", "HEAD").splitlines())
    existentes = [(numero, tag) for numero, tag in tags if tag in actuales]
    if existentes:
        numero, tag = max(existentes)
        return tag, numero

    numero = max((numero for numero, _ in tags), default=(1, 1, 0))
    alcanzables = set(git("tag", "--merged", "HEAD").splitlines())
    anteriores = [(numero, tag) for numero, tag in tags if tag in alcanzables]
    rango = f"{max(anteriores)[1]}..HEAD" if anteriores else "HEAD"
    mensajes = git("log", "--format=%B", rango)
    if re.search(r"(?im)^BREAKING[ -]CHANGE\s*:|^[a-z]+(?:\([^\n)]+\))?!:", mensajes):
        numero = (numero[0] + 1, 0, 0)
    elif re.search(r"(?im)^feat(?:\([^\n)]+\))?:|^(?:agregar|añadir|implementar|incorporar)\b", mensajes):
        numero = (numero[0], numero[1] + 1, 0)
    else:
        numero = (numero[0], numero[1], numero[2] + 1)
    return "v" + ".".join(map(str, numero)), numero


def main():
    tag, numero = calcular()
    # La historia completa conserva un código creciente entre versiones de master.
    codigo = int(git("rev-list", "--count", "HEAD"))
    salida = f"VERSION={tag}\nVERSION_NAME={'.'.join(map(str, numero))}\nVERSION_CODE={codigo}\n"
    print(salida, end="")
    if os.environ.get("GITHUB_ENV"):
        with Path(os.environ["GITHUB_ENV"]).open("a", encoding="utf-8") as archivo:
            archivo.write(salida)


if __name__ == "__main__":
    main()
