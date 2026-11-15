# runtimes - instaladores do Java (Temurin JRE 25)

Os executaveis de arquivo unico (`.exe`, `.run`), os zips e o `.deb` JA incluem o Java: nao precisam de nada daqui.
Esta pasta so e necessaria para rodar o JAR universal (`java -jar nmr5-rtu-bitbyte-java-<versao>.jar`), que exige Java 25 ou mais novo.

## Arquivos

Baixados da fonte oficial (API Adoptium, `https://api.adoptium.net/v3/assets/latest/25/hotspot?image_type=jre&vendor=eclipse`)
em 2026-11-13. SHA-256 conferido contra o checksum publicado pela API.
Versao: Eclipse Temurin JRE 25.0.5+8 (mesma 25.0.x do JDK usado no build).
Licenca: GPL-2.0 com Classpath Exception (https://adoptium.net/about/).

| SO / arch | Arquivo | Tamanho | SHA-256 |
|-----------|---------|---------|---------|
| Windows x64 | `windows-amd64/OpenJDK25U-jre_x64_windows_hotspot_25.0.5_8.msi` | 42799104 bytes (40.8 MB) | `503f1c8ce75378b1dfe89485abdbc2cb1588600937cff87e8a63d70ca5873139` |
| Linux x64 | `linux-amd64/OpenJDK25U-jre_x64_linux_hotspot_25.0.5_8.tar.gz` | 61736206 bytes (58.9 MB) | `6fac98f0c8202efc3135a9e9e42aa61963ec42d1c5cbb40caf231e7b14a24ef6` |
| Linux aarch64 | `linux-arm64/OpenJDK25U-jre_aarch64_linux_hotspot_25.0.5_8.tar.gz` | 60517419 bytes (57.7 MB) | `963931723891302ebb2687178532c3d793d71e2577cd058061c7efb396140a86` |

URLs de origem (release `jdk-25.0.5+8` de https://github.com/adoptium/temurin25-binaries/releases):

- https://github.com/adoptium/temurin25-binaries/releases/download/jdk-25.0.5%2B8/OpenJDK25U-jre_x64_windows_hotspot_25.0.5_8.msi
- https://github.com/adoptium/temurin25-binaries/releases/download/jdk-25.0.5%2B8/OpenJDK25U-jre_x64_linux_hotspot_25.0.5_8.tar.gz
- https://github.com/adoptium/temurin25-binaries/releases/download/jdk-25.0.5%2B8/OpenJDK25U-jre_aarch64_linux_hotspot_25.0.5_8.tar.gz

Todos os arquivos tem menos de 90 MB, por isso estao commitados. Windows arm64 nao esta aqui:
baixar em https://adoptium.net/temurin/releases/?version=25&os=windows&arch=aarch64&package=jre.

## Como usar

Windows: duplo clique no `.msi` (instala o Java 25) e depois duplo clique no JAR ou `java -jar nmr5-rtu-bitbyte-java-<versao>.jar`.

Linux (sem instalar nada no sistema):

```bash
tar -xzf OpenJDK25U-jre_x64_linux_hotspot_25.0.5_8.tar.gz
./jdk-25.0.5+8-jre/bin/java -jar nmr5-rtu-bitbyte-java-<versao>.jar
```

Debian 13 (pacote do sistema, alternativa ao tar.gz):

```bash
sudo apt install openjdk-25-jre
```

## Como conferir

```bash
sha256sum runtimes/*/*
```

```powershell
Get-FileHash -Algorithm SHA256 runtimes\*\*
```

## Como atualizar

1. Consultar a API Adoptium (URL acima) e anotar nome, link e checksum de cada pacote.
2. Baixar, conferir o SHA-256, substituir os arquivos e esta tabela.
3. Manter a mesma linha 25.0.x do JDK fixado no README principal ("Ferramentas e versoes").
