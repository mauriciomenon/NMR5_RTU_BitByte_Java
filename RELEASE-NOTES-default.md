# NMR5 RTU BitByte (Java) {{VERSION}}

## Highlights

- Conversoes BitByte/PTNO estaveis.
- Empacotamento: JAR universal, executaveis de arquivo unico (Windows `.exe`, Debian `.run`), instalador Windows,
  zips, DEB e macOS (`.dmg` / `.zip`).

## Artefatos

`<arch>` = `amd64` (x64 / Intel) ou `arm64`. Os arquivos nativos de cada plataforma existem quando foram
gerados em um host daquele sistema (atalho `build_<os>_<arch>`) e anexados ao release.

- JAR: `nmr5-rtu-bitbyte-java-{{VERSION}}.jar` (universal, requer Java 25+).
- Latest alias: `nmr5-rtu-bitbyte-java-latest.jar`.
- Checksums: `SHA256SUMS.txt`.
- Windows 11, arquivo unico: `nmr5-rtu-bitbyte-java-{{VERSION}}-w11-<arch>-runtime-minimo.exe` ou `-runtime-completo.exe`.
- Windows 11, zip: `nmr5-rtu-bitbyte-java-{{VERSION}}-w11-<arch>-runtime-minimo.zip` ou `-runtime-completo.zip`.
- Windows 11, instalador: `nmr5-rtu-bitbyte-java-{{VERSION}}-w11-<arch>-installer.exe` (Arquivos de Programas, menu Iniciar, desinstalador).
- Debian 13: `nmr5-rtu-bitbyte-java-{{VERSION}}-debian-<arch>.run`, `.zip` e `.deb`.
- macOS: `nmr5-rtu-bitbyte-java-{{VERSION}}-macos-<arch>.dmg` e `.zip` (`nmr5-rtu-bitbyte-java.app`, `arm64` = Apple Silicon, `amd64` = Intel).

## Como usar

- Windows (sem Java instalado): duplo clique no `.exe`, ou extrair o zip e executar `nmr5-rtu-bitbyte-java\nmr5-rtu-bitbyte-java.exe`, ou rodar o instalador.
- Debian (sem Java instalado): `chmod +x nmr5-rtu-bitbyte-java-{{VERSION}}-debian-<arch>.run && ./nmr5-rtu-bitbyte-java-{{VERSION}}-debian-<arch>.run`.
- Debian DEB: `sudo apt install ./nmr5-rtu-bitbyte-java-{{VERSION}}-debian-<arch>.deb`.
- macOS (sem Java instalado): abrir o `.dmg` e arrastar `nmr5-rtu-bitbyte-java.app` para Aplicativos, ou extrair o `.zip`.
- Java 25+ instalado: `java -jar nmr5-rtu-bitbyte-java-{{VERSION}}.jar`.

## Avisos

- macOS: o app NAO tem assinatura Developer ID nem notarizacao da Apple (so assinatura ad hoc). Na primeira
  abertura o Gatekeeper bloqueia: botao direito > Abrir, ou `xattr -dr com.apple.quarantine /Applications/nmr5-rtu-bitbyte-java.app`.
- Windows: os `.exe` nao tem assinatura de codigo; o SmartScreen pode pedir "Mais informacoes > Executar assim mesmo".
- Conferir os downloads: `sha256sum -c SHA256SUMS.txt` (Windows: `Get-FileHash <arquivo> -Algorithm SHA256`).
