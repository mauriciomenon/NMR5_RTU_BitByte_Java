# BitByte {{VERSION}}

## Highlights

- Conversoes BitByte/PTNO estaveis.
- Empacotamento: JAR universal, app-image auto-contido, DEB.

## Artefatos

- JAR: `BitByte-{{VERSION}}.jar` (universal, multiplataforma).
- Latest alias: `BitByte-latest.jar`.
- Checksums: `SHA256SUMS.txt`.
- Windows: `win-amd64/` (app-image auto-contido) quando gerado em host Windows.
- macOS: `mac-amd64/` ou `mac-arm64/` quando gerado em host macOS.
- Linux: `linux-amd64/` ou `linux-arm64/` quando gerado em host Linux.

## Como usar

- Java instalado: `java -jar BitByte-{{VERSION}}.jar`.
- Windows (auto-contido): executar `BitByte.exe` da pasta `win-amd64/BitByte/`.
- Linux DEB: `sudo dpkg -i BitByte-{{VERSION}}-debian-*.deb`.
