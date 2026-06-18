# BitByte -- Checklist de Publicacao Manual

## 1. Gerar artefatos

```bash
./gradlew clean build                    # JAR em build/libs/
```

### Empacotamento por plataforma (opcional)

| Plataforma | Comando | Saida |
|------------|---------|-------|
| Windows app-image | `jpackage --type app-image ...` | `build/native/win/amd64/app-image/BitByte/` |
| Windows MSI/EXE | `./gradlew packageWinMsi` / `packageWinExe` | `build/native/win/amd64/msi/` ou `exe/` |
| Windows slim | `./gradlew packageWinSlimAll` | `build/native/win/amd64/slim/` |
| macOS DMG | `./gradlew packageMacDmg` | `build/native/mac/<arch>/` |
| Debian DEB | `./gradlew packageDeb` | `build/native/linux/<arch>/deb/` |

## 2. Coletar para upload

```bash
./gradlew prepareRelease               # build/release/<version>/
```

## 3. Criar Release no GitHub

```bash
gh release create v<version> \
  build/release/BitByte-latest.jar \
  build/release/<version>/* \
  --title "BitByte <version>"
```

## 4. Verificar

- [ ] JAR anexado: `BitByte-latest.jar`
- [ ] JAR versionado: `BitByte-<version>.jar`
- [ ] Pacotes nativos anexados (se gerados)
- [ ] Checksums: `SHA256SUMS.txt`
- [ ] Release notes visiveis
