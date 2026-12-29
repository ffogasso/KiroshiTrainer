"""Confere o instalador usando o descritor do instalador oficial do Forge, sem iniciar o jogo."""
import json
import sys
import tempfile
from pathlib import Path
from subprocess import run
from zipfile import ZipFile

with ZipFile(sys.argv[1]) as forge:
    profile = json.loads(forge.read("install_profile.json"))["versionInfo"]
with tempfile.TemporaryDirectory(prefix="Kiroshi Test ") as temp:
    root = Path(temp)
    base = root / "versions" / profile["id"]
    base.mkdir(parents=True)
    config = base / (profile["id"] + ".json")
    info = root / "versions/Kiroshi-1.8.9/Kiroshi-1.8.9.json"

    def install(name, success):
        proc = run(["java", "-jar", name, "--install", root], text=True, capture_output=True)
        assert (proc.returncode == 0) == success, proc.stderr

    exe = Path("dist/KiroshiSetup.exe")
    jar = Path("dist/KiroshiSetup.jar")
    assert exe.read_bytes()[:2] == b"MZ"
    assert exe.read_bytes().endswith(jar.read_bytes())
    install(jar, False)
    assert not info.exists()
    config.write_text(json.dumps(profile), encoding="utf-8")
    for file in [jar, exe]:
        install(file, True)
        data = json.loads(info.read_text(encoding="utf-8"))
        assert data["id"] == "Kiroshi-1.8.9"
        assert data["inheritsFrom"] == "1.8.9"
        assert data["libraries"] == profile["libraries"]
        args, extra = data["minecraftArguments"].split(" --mods ")
        assert args == profile["minecraftArguments"]
        mod = root / extra
        with ZipFile(mod) as payload:
            assert "kiroshi/Kiroshi.class" in payload.namelist()
            for name in payload.namelist():
                assert name.startswith("kiroshi/") and name.endswith(".class")
                assert payload.read(name)[6:8] == b"\x00\x34"
        assert json.loads(config.read_text(encoding="utf-8")) == profile
    info.write_text("{}", encoding="utf-8")
    install(jar, False)
    assert info.read_text(encoding="utf-8") == "{}"
print("Perfil, instalação, reinstalação e conflito OK")
