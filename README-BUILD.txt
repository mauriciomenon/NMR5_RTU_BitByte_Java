NMR5 RTU BITBYTE (JAVA) - BUILD, PRODUTOS E LIMPEZA
===================================================
Guia pratico de build. O README.md descreve o app; este arquivo diz onde clicar e onde fica cada coisa.
Versao: gradle.properties (projVersion). Build: Gradle wrapper + JDK Temurin fixado (jlink/jpackage).


1. REGRAS (valem para todos os comandos abaixo)
-----------------------------------------------
- Um comando por sistema e arquitetura. Ele faz tudo: baixa o JDK (e o NSIS no Windows) fixados,
  compila, roda os testes, gera os pacotes em dist/.stage/ e so no fim troca dist/<os>/<arch>/. Se algo
  falhar, os produtos anteriores ficam intactos em dist/.
- Commite antes. Com alteracao nao commitada o comando para (codigo 2) e mostra os arquivos. Ele imprime
  "Source: <tag>-<n>-g<commit>": esse e o commit que esta dentro do pacote.
- Numero e data do build: o comando imprime "Build: <N> (<AAAA-MM-DD>)" (N = git rev-list --count HEAD, data UTC)
  e grava os dois no manifest do JAR; Ajuda > Sobre mostra "Versao <x.y.z> - build <N> (<data>)". Um
  gradlew build avulso nao grava nada e o Sobre mostra "build dev".
- Sem build cruzado: cada pacote e gerado no proprio sistema/arquitetura.
- Debian pelo WSL: SEMPRE num clone no disco do Linux (ex.: ~/src/NMR5_RTU_BitByte_Java). Na pasta do Windows
  (/mnt/c/..., ou ~/git, que e um link para ela) o comando e o packageDebianDist recusam (codigo 2): la
  o JDK Linux iria para o mesmo .tools\jdk-<versao> do JDK Windows.
- Codigos de saida: 0 ok, 1 falha de build/teste, 2 maquina/pasta errada ou arvore suja,
  3 ferramenta faltando (o comando imprime a linha exata para instalar).


2. "MAKE" - BUILD COMPLETO (rodar na raiz do repo)
--------------------------------------------------
  Windows 11 amd64   .\build_w11_amd64.ps1      -> dist\w11\amd64\
  Windows 11 arm64   .\build_w11_arm64.ps1      -> dist\w11\arm64\
  Debian 13 amd64    ./build_debian_amd64.sh    -> dist/debian/amd64/
  Debian 13 amd64 a partir do Windows (WSL), um comando:
                     pwsh -NoProfile -File .\build_debian_amd64_wsl.ps1   -> dist\debian\amd64\
                     (clone em ~/src/<repo> no disco do Linux, mesmo commit, build la, copia de volta
                      conferindo o sha256 de cada arquivo)
  Debian 13 arm64    ./build_debian_arm64.sh    -> dist/debian/arm64/
  macOS arm64        ./build_macos_arm64.sh     -> dist/macos/arm64/
  macOS amd64        ./build_macos_amd64.sh     -> dist/macos/amd64/

Requisitos:
  Windows: nada instalado (JDK ~135 MB e NSIS ~2 MB vao para .tools\; Gradle e JUnit para
           %USERPROFILE%\.gradle). Se o PowerShell bloquear scripts:
           powershell -ExecutionPolicy Bypass -File .\build_w11_amd64.ps1
  Debian:  sudo apt install git curl zip fakeroot dpkg tar coreutils binutils (o comando confere).
  macOS:   nada (ditto e hdiutil sao do sistema).


3. "MAKE CLEAN" - LIMPAR
------------------------
  Windows:  .\clean.ps1          apaga build\ (menos build\release\), .gradle\, dist\.stage\
            .\clean.ps1 -Dist    idem e tambem dist\ (todos os produtos)
  Linux/mac: ./clean.sh          idem
             ./clean.sh --dist   idem e tambem dist/
  .\gradlew.bat clean / ./gradlew clean tambem limpa, mas apaga build\ inteiro (inclusive build\release\).
  .tools\ (JDK e NSIS baixados) nunca e apagado; apague a mao para forcar novo download.


4. ONDE FICA CADA PRODUTO
-------------------------
Windows - dist\w11\<arch>\
  nmr5-rtu-bitbyte-java-<versao>-w11-<arch>-runtime-minimo.exe    EXECUTAVEL unico (runtime Java minimo dentro).
  nmr5-rtu-bitbyte-java-<versao>-w11-<arch>-runtime-completo.exe  EXECUTAVEL unico (runtime Java completo).
                                                    Na 1a execucao extraem para
                                                    %LOCALAPPDATA%\NMR5_RTU_cache\nmr5-rtu-bitbyte-java-<variante>-<versao>-<hash>\
                                                    (conferida a cada execucao; versoes antigas da mesma
                                                    variante e caches com nomes antigos sao apagados
                                                    quando nao estao abertos, menos as pastas
                                                    nmr5-rtu-bitbyte-java-7.x.x-... de ate 7.3.0, que
                                                    ficam: apagar a mao com o app fechado).
                                                    Nao le o CSV externo (data\): para isso, zip ou
                                                    instalador (README, "Dados externos").
  nmr5-rtu-bitbyte-java-<versao>-w11-<arch>-installer.exe         INSTALADOR (runtime minimo): instala em
                                                    C:\Program Files\NMR5 RTU BitByte (Java)\, cria
                                                    "NMR5 RTU BitByte (Java)" no menu Iniciar e
                                                    remove sozinho um "BitByte" 7.0.x instalado;
                                                    desinstalar por Configuracoes > Apps.
  nmr5-rtu-bitbyte-java-<versao>-w11-<arch>-runtime-*.zip         pasta do app; executavel: nmr5-rtu-bitbyte-java\nmr5-rtu-bitbyte-java.exe
  nmr5-rtu-bitbyte-java-<versao>.jar                              JAR universal (precisa de Java 25+ instalado).

Debian - dist/debian/<arch>/
  nmr5-rtu-bitbyte-java-<versao>-debian-<arch>.run   EXECUTAVEL unico: chmod +x e rodar.
                                       Extrai para ~/.cache/nmr5_rtu/nmr5-rtu-bitbyte-java-<versao>-runtime-minimo-<hash>/
  nmr5-rtu-bitbyte-java-<versao>-debian-<arch>.zip   pasta do app com o runtime minimo.
  nmr5-rtu-bitbyte-java-<versao>-debian-<arch>.deb   PACOTE "nmr5-rtu-bitbyte-java": sudo apt install ./<arquivo>.deb
                                       instala /opt/nmr5-rtu-bitbyte-java/, o comando
                                       /usr/bin/nmr5-rtu-bitbyte-java e o atalho de menu;
                                       remove os pacotes antigos "bibyte" e "bitbyte".
  nmr5-rtu-bitbyte-java-<versao>.jar                 JAR universal.

macOS - dist/macos/<arch>/   nmr5-rtu-bitbyte-java.app em .dmg e .zip (sem assinatura Developer ID), JAR.


5. PASTAS DE TRABALHO (o atalho apaga build\ e .gradle\ ao terminar; sobram so dist\ e .tools\)
-------------------------------------------------------------------------------------------
  build\libs\            JAR compilado (nmr5-rtu-bitbyte-java-<versao>.jar)
  build\native\          runtimes jlink, app-images do jpackage e trabalho dos pacotes
  build\release\         so o fluxo antigo prepareRelease usa; o build da secao 2 nao mexe
  .gradle\               cache do Gradle deste projeto (apagado no fim do atalho, como build\)
  dist\.stage\           pacotes sendo montados antes de irem para dist\<os>\<arch>\
  .tools\                JDK (e NSIS no Windows) fixados em tools/versions.env
  %USERPROFILE%\.gradle  distribuicao do Gradle e JUnit (fora do repo)


6. ONDE ESTA A CHAMADA DO COMPILADOR (cadeia de scripts)
--------------------------------------------------------
Windows:
  build_w11_<arch>.ps1
   -> scripts\build-dist.ps1         confere host e arvore, limpa
   -> scripts\bootstrap-tools.ps1    baixa/confere JDK e NSIS em .tools\ (JAVA_HOME so neste processo)
   -> gradlew.bat build packageWinDist -PdistDir=dist/.stage/w11-<arch>
        build.gradle                 javac (toolchain = JDK de .tools), testes JUnit, JAR
        distribution.gradle          tarefa packageWinDist
   -> scripts\package-win-dist.ps1   jlink (scripts\jlink-win.ps1), jpackage app-image, zip,
                                     exe unico (tools\sfx\make_single_exe.ps1), instalador
                                     (tools\nsis\installer.nsi)
Debian / macOS:
  build_<os>_<arch>.sh
   -> scripts/build-dist.sh          mesmo papel; JDK por scripts/bootstrap-tools.sh
   -> ./gradlew build packageDebianDist | packageMacDist
   -> scripts/package-debian-dist.sh (jlink-unix.sh, jpackage, tools/sfx/make_run.sh, dpkg-deb)
      scripts/package-macos-dist.sh
  Versoes fixadas (JDK, Gradle, NSIS): tools/versions.env e gradle/wrapper/gradle-wrapper.properties.


7. SCRIPTS DE DESENVOLVIMENTO (nao usar para release)
-----------------------------------------------------
  .\gradlew.bat build / ./gradlew build   compila e testa (JAR em build\libs\)
  scripts\variants\bitbyte.ps1, scripts/variants/bitbyte.sh
                                          roda o JAR mais novo de build\libs\ (fora da raiz: na raiz ficam
                                          so os atalhos build_<os>_<arch> e clean)
  Tarefas Gradle antigas (packageWinExe, packageWinMsi, packageDeb, packageMacDmg, prepareRelease) e os
  workflows manuais do GitHub geram pacotes por outro caminho; o release usa so a secao 2.
  tools\sfx\build_launcher.ps1            recompila o launcher do exe unico (so quando
                                          tools\sfx\sfx_launcher.cpp mudar; precisa do Visual Studio)


8. RELEASE
----------
  Passo a passo completo (Windows + Debian pelo WSL + SHA256SUMS.txt): RELEASE-DISTRIBUTION.md,
  secao "Manual (gh CLI)". Anexar so nmr5-rtu-bitbyte-java-<versao>* de cada dist/<os>/<arch>/.
  O GitHub Actions so roda verificacoes leves; nenhum pacote e gerado la.
