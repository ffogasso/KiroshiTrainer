"""Empacota um único JAR executável. Rode build.py antes para gerar o cliente."""
import os
import shutil
import subprocess
from pathlib import Path
from zipfile import ZipFile, ZipInfo, ZIP_DEFLATED

os.chdir(Path(__file__).resolve().parent)
classes = Path(".build/installer")
classes.mkdir(parents=True, exist_ok=True)
res = Path("installer/src/main/resources")
sources = Path("installer/src/main/java/kiroshi/Installer.java")
files = [res / "Kiroshi-1.8.9.json", res / "kiroshi-client-0.3.0.jar"]
for source in files:
    if not source.is_file():
        raise SystemExit("Falta " + str(source) + ". Execute build.py antes.")
compiler = ["javac"] if shutil.which("javac") else ["java", "-m", "jdk.compiler/com.sun.tools.javac.Main"]
subprocess.run(compiler + ["-encoding", "UTF-8", "-source", "8", "-target", "8", "-proc:none",
                           "-d", str(classes), str(sources)], check=True)
out = Path("dist/Kiroshi-1.8.9.jar")
out.parent.mkdir(exist_ok=True)
with ZipFile(out, "w") as jar:
    jar.writestr(ZipInfo("META-INF/MANIFEST.MF"),
                 b"Manifest-Version: 1.0\r\nMain-Class: kiroshi.Installer\r\n\r\n")
    name = "kiroshi/Installer.class"
    jar.writestr(ZipInfo(name), (classes / name).read_bytes(), compress_type=ZIP_DEFLATED)
    for resource in files:
        jar.writestr(ZipInfo(resource.name), resource.read_bytes(), compress_type=ZIP_DEFLATED)
print(out)
