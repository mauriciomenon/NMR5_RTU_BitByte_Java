# BiByte 7.0.0

Data: 2026-04-24

## Highlights

- Release major 7.0.0, sequencia posterior ao major 6.
- Tags historicas anteriores continuam preservadas; este e o novo major atual.
- Gradle mantido como build principal.
- Ant legado preservado para compatibilidade.
- Artefatos de release coletados em `build/release/7.0.0/`.
- Pacotes nativos preparados por host: macOS DMG, Debian DEB e Windows EXE/MSI.
- Checksums SHA-256 gerados em `build/release/7.0.0/SHA256SUMS.txt`.

## Validacao esperada

- `gradle clean prepareRelease -PjavaTarget=25`
- `ant clean jar`
- Verificacao de checksum em `build/release/7.0.0/`.
