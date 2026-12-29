"""Exercita o arquivo final em uma pasta de jogo vazia, sem perfil do Forge."""
import io
import json
import shutil
import tempfile
import subprocess
from pathlib import Path
from zipfile import ZipFile
from urllib.parse import urlparse

artifact = Path("dist/Kiroshi-1.8.9.jar")
with tempfile.TemporaryDirectory(prefix="Kiroshi teste ç ") as tmp:
    root = Path(tmp).resolve()
    versions = root / ".minecraft/versions"
    versions.mkdir(parents=True)
    jar = Path(shutil.copyfile(artifact, root / artifact.name))

    def run(success):
        proc = subprocess.run(["java", "-Djava.awt.headless=true", "-jar", str(jar)],
                              cwd=root, capture_output=True, text=True, timeout=20)
        assert (proc.returncode == 0) == success, (proc.stdout, proc.stderr)

    run(False)
    assert not list(versions.iterdir())
    jar = jar.rename(versions / jar.name)
    run(True)
    profile = versions / "Kiroshi-1.8.9"
    info = profile / "Kiroshi-1.8.9.json"
    data = json.loads(info.read_text(encoding="utf-8"))
    assert data["id"] == profile.name and data["inheritsFrom"] == "1.8.9"
    assert data["mainClass"] == "net.minecraft.launchwrapper.Launch"
    for lib in data["libraries"]:
        item = lib["downloads"]["artifact"]
        url = urlparse(item["url"])
        assert url.scheme == "https" and url.hostname in ("maven.minecraftforge.net", "libraries.minecraft.net")
        assert len(item["sha1"]) == 40 and item["size"] > 0
    mod = versions.parent / data["minecraftArguments"].split(" --mods ")[1]
    contents = mod.read_bytes()
    with ZipFile(io.BytesIO(contents)) as client:
        assert "kiroshi/Kiroshi.class" in client.namelist()
        assert all(n.startswith("kiroshi/") and client.read(n)[6:8]==b"\x00\x34" for n in client.namelist())
    assert contents == Path("installer/src/main/resources/kiroshi-client-0.3.0.jar").read_bytes()
    run(True)
    mod.unlink()
    run(True)
    assert mod.read_bytes() == contents
    info.write_text("{}",encoding="utf-8")
    run(False)
    assert info.read_text() == "{}" and mod.read_bytes() == contents
    assert set(versions.iterdir()) == {jar,profile}
    print("OK: diretório vazio, repetição, reparo, conflito e",len(data["libraries"]),"bibliotecas.")
