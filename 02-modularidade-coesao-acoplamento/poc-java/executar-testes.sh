#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"
export LC_ALL=C.UTF-8
mkdir -p build/classes
find src -type f -name '*.java' | sort > build/fontes.txt
javac --release 21 -encoding UTF-8 -d build/classes @build/fontes.txt
java -Dfile.encoding=UTF-8 -Dstdout.encoding=UTF-8 -cp build/classes serie.artigo02.testes.Verificacoes | tee build/resultado-testes.txt
jdeps -verbose:package -filter:none --class-path build/classes build/classes > build/dependencias-jdeps.txt
if grep -E 'serie\.artigo02\.(dominio|aplicacao)[[:space:]]+->[[:space:]]+serie\.artigo02\.infraestrutura' build/dependencias-jdeps.txt; then
  echo 'FALHOU: dependência indevida da aplicação ou do domínio para a infraestrutura' >&2
  exit 1
fi
echo 'PASSOU: jdeps não identificou dependência direta domínio/aplicação -> infraestrutura'
