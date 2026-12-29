"""Compila o cliente a partir de uma instalação oficial existente do Minecraft Java 1.8.9."""
import hashlib
import os
import shutil
import subprocess
import sys
import urllib.request
from pathlib import Path
from zipfile import ZipFile, ZipInfo, ZIP_DEFLATED

ROOT = Path(__file__).resolve().parent
os.chdir(ROOT)
WORK = ROOT / ".build"
LIB = WORK / "lib"
LIB.mkdir(parents=True, exist_ok=True)
FORGE = "https://maven.minecraftforge.net/"
MOJANG = "https://libraries.minecraft.net/"
ASSETS = {
    "userdev.jar": (FORGE + "net/minecraftforge/forge/1.8.9-11.15.1.2318-1.8.9/forge-1.8.9-11.15.1.2318-1.8.9-userdev.jar", "62be30583a9a3fb1be844d5b82e9f105fce8e2efb8b68ce0bdf7f742025b5af2"),
    "srg.zip": (FORGE + "de/oceanlabs/mcp/mcp/1.8.9/mcp-1.8.9-srg.zip", "ea6fdd37e68569a378fd149b0ab7cfede1de7fa3e794f4ed81f9018366fbdc51"),
    "SpecialSource.jar": ("https://repo.maven.apache.org/maven2/net/md-5/SpecialSource/1.11.4/SpecialSource-1.11.4-shaded.jar", "e2cab24b1c12400ad73b15972bb21e4273a0dc7081c8b3c136ddfdd824c78518"),
    "lib/lwjgl.jar": (MOJANG + "org/lwjgl/lwjgl/lwjgl/2.9.4-nightly-20150209/lwjgl-2.9.4-nightly-20150209.jar", "833e721817f70d1445eec13d8ce5a86e12af70efac5014356302e2bbc68b3fe2"),
    "lib/guava.jar": (MOJANG + "com/google/guava/guava/17.0/guava-17.0.jar", "8c36a80ea613d0b6b8040a17cf837c5bbe3677bc1b06a058a6c174fdb787ebbc"),
    "lib/authlib.jar": (MOJANG + "com/mojang/authlib/1.5.21/authlib-1.5.21.jar", "ce7a9c86ebebf30b89929026f4a0a3c58ce0f4d47937d6dc086ae4fd0c77544a"),
    "lib/netty.jar": (MOJANG + "io/netty/netty-all/4.0.23.Final/netty-all-4.0.23.Final.jar", "50510e9c9874b539b98ef931fe7eeeb002f6b5b1976ea37669b9493426294561"),
}

def run(*args):
    subprocess.run([str(x) for x in args], check=True)

def check(path, digest):
    if not path.is_file() or hashlib.sha256(path.read_bytes()).hexdigest() != digest:
        sys.exit("Arquivo ausente ou diferente do esperado: " + str(path))

default = Path(os.environ.get("APPDATA", Path.home())) / ".minecraft/versions/1.8.9/1.8.9.jar"
client = Path(sys.argv[1]).resolve() if len(sys.argv) > 1 else default
check(client, "14f0d96d1a56fb4f5c3b2233d00699525893fe5ce3dcf181e7de59120595d298")
for name, (url, digest) in ASSETS.items():
    path = WORK / name
    if not path.is_file():
        with urllib.request.urlopen(url, timeout=90) as response:
            path.write_bytes(response.read())
    check(path, digest)

# A API do Forge e o cliente de compilação usam os mesmos nomes SRG em tempo de execução.
for archive, item in [("srg.zip", "joined.srg"), ("userdev.jar", "classes.jar")]:
    with ZipFile(WORK / archive) as data:
        (WORK / item).write_bytes(data.read(item))
for source, result in [(client, "client-srg.jar"), (WORK / "classes.jar", "forge-srg.jar")]:
    run("java", "-jar", WORK / "SpecialSource.jar", "-q", "-i", source, "-m", WORK / "joined.srg", "-o", LIB / result)

compiler = ["javac"] if shutil.which("javac") else ["java", "-m", "jdk.compiler/com.sun.tools.javac.Main"]
classpath = os.pathsep.join(str(p) for p in sorted(LIB.glob("*.jar")))
for src in ["src", "test"]:
    output = WORK / src
    if output.exists():
        shutil.rmtree(output)
    output.mkdir()
    run(*compiler, "-encoding", "UTF-8", "-source", "8", "-target", "8", "-proc:none",
        "-cp", classpath, "-d", output, *sorted(Path("client", src).rglob("*.java")))
    classpath += os.pathsep + str(output)
run("java", "-cp", classpath, "kiroshi.Checks")
artifact = ROOT / "installer/src/main/resources/kiroshi-client-0.3.0.jar"
artifact.parent.mkdir(parents=True, exist_ok=True)
with ZipFile(artifact, "w") as out:
    for path in sorted((WORK / "src/kiroshi").glob("*.class")):
        out.writestr(ZipInfo("kiroshi/" + path.name), path.read_bytes(), compress_type=ZIP_DEFLATED)
print(artifact)
