#!/usr/bin/env bash
# Demonstração guiada da Plataforma de Caronas (versão para Linux, Mac e GitHub Codespaces).
#
# Sobe o sistema, faz as requisições do fluxo principal e explica cada passo em português.
# Entre um passo e outro, espera você apertar Enter, para dar tempo de explicar.
#
# Como rodar, na pasta do projeto:
#   bash scripts/demonstracao.sh
#
# Com --sem-pausa, roda tudo direto, sem esperar o Enter.

set -u

API="http://localhost:7070"
PROJETO="$(cd "$(dirname "$0")/.." && pwd)"
SEM_PAUSA="${1:-}"
CIANO=$'\e[36m'; CINZA=$'\e[90m'; VERDE=$'\e[32m'; AMARELO=$'\e[33m'; VERMELHO=$'\e[31m'; FIM=$'\e[0m'

titulo() {
    echo
    echo "${CIANO}======================================================================${FIM}"
    echo "${CIANO} $1${FIM}"
    echo "${CIANO}======================================================================${FIM}"
}

explica() {
    echo " $1"
}

pausa() {
    [ "$SEM_PAUSA" = "--sem-pausa" ] && return
    echo
    read -r -p " [Enter para continuar] " _
}

# Faz a requisição e mostra a resposta. Uso: chama METODO CAMINHO [CORPO_JSON]
chama() {
    local metodo="$1" caminho="$2" corpo="${3:-}" saida codigo
    if [ -n "$corpo" ]; then
        # O corpo vai pela entrada padrão para os acentos chegarem em UTF-8 em qualquer sistema.
        saida=$(printf '%s' "$corpo" | curl -s -w $'\n%{http_code}' -X "$metodo" "$API$caminho" \
            -H "Content-Type: application/json; charset=utf-8" --data-binary @-)
    else
        saida=$(curl -s -w $'\n%{http_code}' -X "$metodo" "$API$caminho")
    fi
    codigo="${saida##*$'\n'}"
    RESPOSTA="${saida%$'\n'*}"
    echo
    if [ "$codigo" -ge 400 ]; then
        echo "${AMARELO} O sistema RECUSOU (HTTP $codigo):${FIM}"
        echo "${AMARELO}   $RESPOSTA${FIM}"
    else
        echo "${CINZA} Resposta do sistema:${FIM}"
        echo "${VERDE}   $RESPOSTA${FIM}"
    fi
}

# Pega um campo de texto do JSON da última resposta. Uso: campo id
campo() {
    echo "$RESPOSTA" | sed -E "s/.*\"$1\":\"([^\"]*)\".*/\1/"
}

desligar() {
    echo
    explica "Desligando o sistema..."
    [ -n "${SERVIDOR:-}" ] && kill "$SERVIDOR" 2>/dev/null
    pkill -f "br.edu.ifmg.caronas.Main" 2>/dev/null
}

# ----------------------------------------------------------------------
titulo "Subindo o sistema"
explica "Apaga o banco da demonstração anterior e sobe a API na porta 7070."
cd "$PROJETO" || exit 1
rm -f caronas.db
mvn -q compile exec:java > /tmp/caronas-servidor.log 2>&1 &
SERVIDOR=$!
trap desligar EXIT

for _ in $(seq 1 120); do
    curl -s "$API/saude" > /dev/null && break
    sleep 1
done
if ! curl -s "$API/saude" > /dev/null; then
    echo "${VERMELHO} O sistema não subiu em 2 minutos. Veja /tmp/caronas-servidor.log${FIM}"
    exit 1
fi
explica "Sistema no ar."

# ----------------------------------------------------------------------
titulo "1. Ana publica uma carona com 1 vaga"
explica "Rota: Ribeirão das Neves -> Venda Nova -> Centro, saindo em 20/11 às 7h."
explica "A carona nasce no estado ABERTA, com todas as vagas livres."
pausa
chama POST /caronas '{"motoristaId":"ana","paradas":["Ribeirão das Neves","Venda Nova","Centro"],"saida":"2026-11-20T07:00","vagas":1}'
CARONA=$(campo id)
pausa

# ----------------------------------------------------------------------
titulo "2. Bruno pede uma vaga"
explica "Bruno vai de Venda Nova ao Centro. O pedido fica PENDENTE até a Ana responder."
pausa
chama POST "/caronas/$CARONA/solicitacoes" '{"passageiroId":"bruno"}'
PEDIDO=$(campo id)
pausa

# ----------------------------------------------------------------------
titulo "3. Regra: o motorista não pode pedir vaga na própria carona"
explica "A Ana tenta pedir vaga na carona dela. O sistema deve recusar."
pausa
chama POST "/caronas/$CARONA/solicitacoes" '{"passageiroId":"ana"}'
pausa

# ----------------------------------------------------------------------
titulo "4. Regra: só o motorista da carona aprova"
explica "A Carla, que não é a motorista, tenta aprovar o pedido do Bruno. O sistema deve recusar."
pausa
chama POST "/solicitacoes/$PEDIDO/aprovar" '{"motoristaId":"carla"}'
pausa

# ----------------------------------------------------------------------
titulo "5. Ana aprova o pedido do Bruno"
explica "Aprovar ocupa a vaga. Como era a única, a carona passa para LOTADA."
pausa
chama POST "/solicitacoes/$PEDIDO/aprovar" '{"motoristaId":"ana"}'
pausa

# ----------------------------------------------------------------------
titulo "6. Conferindo a carona"
explica "Agora ela deve estar LOTADA, com 0 vagas livres."
pausa
chama GET "/caronas/$CARONA"
pausa

# ----------------------------------------------------------------------
titulo "7. Regra: não dá para pedir vaga em carona lotada"
explica "A Carla tenta pedir vaga. O sistema deve recusar e dizer por quê."
pausa
chama POST "/caronas/$CARONA/solicitacoes" '{"passageiroId":"carla"}'
pausa

# ----------------------------------------------------------------------
titulo "Fim da demonstração"
explica "Tudo isso ficou salvo no banco SQLite (arquivo caronas.db)."
explica "As mesmas regras têm testes automáticos: rode 'mvn verify' para ver os 60 passando."
