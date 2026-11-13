# BitByte {{VERSION}}

## Highlights

- Conversoes BitByte/PTNO estaveis.
- Empacotamento: JAR universal, executaveis de arquivo unico (Windows `.exe`, Debian `.run`), zips e DEB.

## Artefatos

- JAR: `BitByte-{{VERSION}}.jar` (universal, requer Java 25+).
- Latest alias: `BitByte-latest.jar`.
- Checksums: `SHA256SUMS.txt`.
- Windows 11 x64, arquivo unico: `BitByte-{{VERSION}}-w11-amd64-runtime-minimo.exe` ou `-runtime-completo.exe` (quando gerados em host Windows).
- Windows 11 x64, zip: `BitByte-{{VERSION}}-w11-amd64-runtime-minimo.zip` ou `-runtime-completo.zip`.
- Debian amd64: `BitByte-{{VERSION}}-debian-amd64.deb`; `.run` e `.zip` quando gerados em host Debian.
- macOS: `mac-amd64/` ou `mac-arm64/` quando gerado em host macOS.

## Como usar

- Windows (sem Java instalado): duplo clique no `.exe`, ou extrair o zip e executar `BitByte\BitByte.exe`.
- Debian (sem Java instalado): `chmod +x BitByte-{{VERSION}}-debian-amd64.run && ./BitByte-{{VERSION}}-debian-amd64.run`.
- Debian DEB: `sudo apt install ./BitByte-{{VERSION}}-debian-amd64.deb`.
- Java 25+ instalado: `java -jar BitByte-{{VERSION}}.jar`.
