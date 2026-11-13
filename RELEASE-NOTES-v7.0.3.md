# BitByte 7.0.3

Data: 2026-11-13

## Highlights

- Sem mudanca de logica em relacao a 7.0.2 (conversoes BitByte/PTNO iguais).
- CI: validacao Java e secret scan adicionados; cache GitLab ajustado.
- Restaurados os JARs legados em `release/compilacao/`.
- Nova variante Windows com runtime minimo (jlink: java.base, java.desktop, java.logging).

## Artefatos

- JAR: `BitByte-7.0.3.jar` (universal, requer Java 25+).
- Latest alias: `BitByte-latest.jar`.
- Linux DEB: `BitByte-7.0.3-debian-amd64.deb`.
- Windows app-image completo: `BitByte-7.0.3-windows-amd64-appimage.zip`.
- Windows runtime minimo: `BitByte-7.0.3-windows-amd64-minimal-runtime.zip`.
- Checksums: `SHA256SUMS.txt`.

## Como usar

- Java instalado: `java -jar BitByte-7.0.3.jar`.
- Windows (sem Java instalado): extrair um dos zips e executar `BitByte\BitByte.exe`.
- Linux DEB: `sudo dpkg -i BitByte-7.0.3-debian-amd64.deb`.
