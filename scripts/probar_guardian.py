"""Prueba de migración y demo sobre un emulador desechable sin Aguarda instalada."""
import argparse
import json
from pathlib import Path
import re
import sqlite3
import subprocess
import tempfile
import time
import xml.etree.ElementTree as ET

ROOT = Path(__file__).resolve().parents[1]
PKG = "com.example.aguardapp"
parser = argparse.ArgumentParser(description=__doc__)
parser.add_argument("--adb", default="adb")
parser.add_argument("--serial", required=True)
parser.add_argument("--repetir",action="store_true",help="Repetir sobre el mismo hogar ficticio de esta prueba")
args = parser.parse_args()
if not args.serial.startswith("emulator-"):
    raise SystemExit("Se requiere un emulador temporal.")
def adb(*cmd, data=None):
    return subprocess.run([args.adb, "-s", args.serial, *cmd], input=data, stdout=subprocess.PIPE, check=True).stdout

if not args.repetir and PKG.encode() in adb("shell", "pm", "list", "packages", PKG):
    raise SystemExit("Usa un emulador sin Aguarda para conservar cualquier instalación previa.")

def nodos():
    xml = adb("exec-out", "uiautomator", "dump", "/dev/tty")
    if b"<?xml" not in xml or b"</hierarchy>" not in xml:
        return []
    return list(ET.fromstring(xml[xml.index(b"<?xml"):xml.index(b"</hierarchy>")+12]).iter("node"))

def buscar(texto, direccion=0, tocar=False):
    for _ in range(10):
        for n in nodos():
            if texto in n.get("text",""):
                if tocar:
                    x,y,xx,yy=map(int,re.findall(r"\d+",n.get("bounds")))
                    adb("shell","input","tap",str((x+xx)//2),str((y+yy)//2))
                    time.sleep(.45)
                return
        if direccion:
            y1,y2=(1700,650) if direccion>0 else (650,1700)
            adb("shell","input","swipe","500",str(y1),"500",str(y2),"330")
        time.sleep(.4)
    raise AssertionError("No se encontró " + texto)

if args.repetir:
    if b'name="2025-01-01"' not in adb("shell","run-as",PKG,"cat","shared_prefs/ahorro.xml"):
        raise SystemExit("Falta el historial ficticio de esta prueba.")
    adb("install","-r",str(ROOT/"app/build/outputs/apk/debug/app-debug.apk"))
    adb("shell","am","force-stop",PKG)
else:
    with tempfile.TemporaryDirectory() as carpeta:
        archivo=Path(carpeta)/"fixture.db"
        esquema=json.loads(next((ROOT/"app/schemas").glob("*/4.json")).read_text())["database"]
        with sqlite3.connect(archivo) as db:
            for entidad in esquema["entities"]:
                for sql in [entidad["createSql"]]+[i["createSql"] for i in entidad.get("indices",[])]:
                    db.execute(sql.replace("${TABLE_NAME}",entidad["tableName"]))
            for sql in esquema["setupQueries"]:
                db.execute(sql)
            db.execute("PRAGMA user_version=4")
            db.execute("INSERT INTO usuario VALUES ('prueba',1)")
            db.execute("INSERT INTO perfil_hogar VALUES ('prueba','CISTERNA',1000,4,4,1,0,'08:00',20,20)")
        adb("install",str(ROOT/"app/build/outputs/apk/debug/app-debug.apk"))
        adb("shell","run-as",PKG,"mkdir","-p","databases","shared_prefs")
        adb("shell",f"run-as {PKG} sh -c 'cat > databases/aguardapp.db'",data=archivo.read_bytes())
        prefs=b'<map><set name="2025-01-01"><string>ducha-corta</string></set></map>'
        adb("shell",f"run-as {PKG} sh -c 'cat > shared_prefs/ahorro.xml'",data=prefs)

def abrir():
    adb("shell","am","start","-W","-n",PKG+"/.MainActivity")
    buscar("Ahorro",1,True)
    buscar("30 / 100 XP")

abrir()
buscar("Probar demostración",1,True)
buscar("500 / 550 XP",-1)
buscar("Grifo responsable",1,True)
buscar("Completar misión",tocar=True)
buscar("530 / 550 XP",-1)
buscar("Protege tu reserva",1,True)
buscar("Registrar consulta",tocar=True)
buscar("550 / 750 XP",-1)
adb("shell","input","swipe","500","550","500","1950","350")
time.sleep(.6)
captura=ROOT/"app/build/outputs/guardian/represa-demo.png"
captura.parent.mkdir(parents=True,exist_ok=True)
captura.write_bytes(adb("exec-out","screencap","-p"))
buscar("Salir de demo",1,True)
buscar("30 / 100 XP",-1)
adb("shell","am","force-stop",PKG)
abrir()
print("Migración v4, aporte histórico, demo, ascenso, aislamiento y reinicio verificados.")
