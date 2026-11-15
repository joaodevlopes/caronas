# Demonstração guiada da Plataforma de Caronas.
#
# Sobe o sistema, faz as requisições do fluxo principal e explica cada passo em português.
# Entre um passo e outro, espera você apertar Enter, para dar tempo de explicar.
#
# Como rodar, na pasta do projeto:
#   powershell -ExecutionPolicy Bypass -File scripts\demonstracao.ps1
#
# Precisa de JDK 21 e Maven instalados.
# Com -SemPausa, roda tudo direto, sem esperar o Enter.

param([switch]$SemPausa)

$ErrorActionPreference = "Stop"
$api = "http://localhost:7070"
$projeto = Split-Path -Parent $PSScriptRoot

function Titulo($texto) {
    Write-Host ""
    Write-Host ("=" * 70) -ForegroundColor DarkCyan
    Write-Host " $texto" -ForegroundColor Cyan
    Write-Host ("=" * 70) -ForegroundColor DarkCyan
}

function Explica($texto) {
    Write-Host " $texto" -ForegroundColor Gray
}

function Pausa {
    if ($SemPausa) { return }
    Write-Host ""
    Read-Host " [Enter para continuar]" | Out-Null
}

function Mostra($objeto) {
    Write-Host ""
    Write-Host " Resposta do sistema:" -ForegroundColor DarkGray
    ($objeto | ConvertTo-Json -Depth 5) -split "`n" | ForEach-Object { Write-Host "   $_" -ForegroundColor Green }
}

function Chama($metodo, $caminho, $corpo) {
    $parametros = @{ Method = $metodo; Uri = "$api$caminho"; ContentType = "application/json; charset=utf-8" }
    if ($corpo) {
        $parametros.Body = [System.Text.Encoding]::UTF8.GetBytes(($corpo | ConvertTo-Json -Depth 5))
    }
    try {
        # Lê a resposta como UTF-8, para os acentos aparecerem certos no PowerShell 5.
        $resposta = Invoke-WebRequest @parametros -UseBasicParsing
        $texto = [System.Text.Encoding]::UTF8.GetString($resposta.RawContentStream.ToArray())
        return $texto | ConvertFrom-Json
    } catch {
        $codigo = [int]$_.Exception.Response.StatusCode
        $mensagem = $_.ErrorDetails.Message
        Write-Host ""
        Write-Host " O sistema RECUSOU (HTTP $codigo):" -ForegroundColor Yellow
        Write-Host "   $mensagem" -ForegroundColor Yellow
        return $null
    }
}

# ----------------------------------------------------------------------
Titulo "Subindo o sistema"
Explica "Apaga o banco da demonstração anterior e sobe a API na porta 7070."
Remove-Item (Join-Path $projeto "caronas.db") -ErrorAction SilentlyContinue
$servidor = Start-Process -FilePath "mvn.cmd" -ArgumentList "-q", "compile", "exec:java" `
    -WorkingDirectory $projeto -PassThru -WindowStyle Minimized

$noAr = $false
for ($i = 0; $i -lt 90; $i++) {
    try { Invoke-RestMethod "$api/saude" | Out-Null; $noAr = $true; break } catch { Start-Sleep -Seconds 1 }
}
if (-not $noAr) {
    Write-Host " O sistema não subiu em 90 segundos. Confira se o Java 21 e o Maven estão instalados." -ForegroundColor Red
    exit 1
}
Explica "Sistema no ar."

try {
    # ------------------------------------------------------------------
    Titulo "1. Ana publica uma carona com 1 vaga"
    Explica "Rota: Ribeirão das Neves -> Venda Nova -> Centro, saindo em 20/11 às 7h."
    Explica "A carona nasce no estado ABERTA, com todas as vagas livres."
    Pausa
    $carona = Chama "POST" "/caronas" @{
        motoristaId = "ana"
        paradas = @("Ribeirão das Neves", "Venda Nova", "Centro")
        saida = "2026-11-20T07:00"
        vagas = 1
    }
    Mostra $carona
    $caronaId = $carona.id
    Pausa

    # ------------------------------------------------------------------
    Titulo "2. Bruno pede uma vaga"
    Explica "Bruno vai de Venda Nova ao Centro. O pedido fica PENDENTE até a Ana responder."
    Pausa
    $pedido = Chama "POST" "/caronas/$caronaId/solicitacoes" @{ passageiroId = "bruno" }
    Mostra $pedido
    $pedidoId = $pedido.id
    Pausa

    # ------------------------------------------------------------------
    Titulo "3. Regra: o motorista não pode pedir vaga na própria carona"
    Explica "A Ana tenta pedir vaga na carona dela. O sistema deve recusar."
    Pausa
    Chama "POST" "/caronas/$caronaId/solicitacoes" @{ passageiroId = "ana" } | Out-Null
    Pausa

    # ------------------------------------------------------------------
    Titulo "4. Regra: só o motorista da carona aprova"
    Explica "A Carla, que não é a motorista, tenta aprovar o pedido do Bruno. O sistema deve recusar."
    Pausa
    Chama "POST" "/solicitacoes/$pedidoId/aprovar" @{ motoristaId = "carla" } | Out-Null
    Pausa

    # ------------------------------------------------------------------
    Titulo "5. Ana aprova o pedido do Bruno"
    Explica "Aprovar ocupa a vaga. Como era a única, a carona passa para LOTADA."
    Pausa
    Mostra (Chama "POST" "/solicitacoes/$pedidoId/aprovar" @{ motoristaId = "ana" })
    Pausa

    # ------------------------------------------------------------------
    Titulo "6. Conferindo a carona"
    Explica "Agora ela deve estar LOTADA, com 0 vagas livres."
    Pausa
    Mostra (Chama "GET" "/caronas/$caronaId" $null)
    Pausa

    # ------------------------------------------------------------------
    Titulo "7. Regra: não dá para pedir vaga em carona lotada"
    Explica "A Carla tenta pedir vaga. O sistema deve recusar e dizer por quê."
    Pausa
    Chama "POST" "/caronas/$caronaId/solicitacoes" @{ passageiroId = "carla" } | Out-Null
    Pausa

    # ------------------------------------------------------------------
    Titulo "Fim da demonstração"
    Explica "Tudo isso ficou salvo no banco SQLite (arquivo caronas.db)."
    Explica "As mesmas regras têm testes automáticos: rode 'mvn verify' para ver os 60 passando."
} finally {
    Write-Host ""
    Explica "Desligando o sistema..."
    $porta = Get-NetTCPConnection -LocalPort 7070 -State Listen -ErrorAction SilentlyContinue
    if ($porta) { Stop-Process -Id $porta.OwningProcess -Force -ErrorAction SilentlyContinue }
    if ($servidor -and -not $servidor.HasExited) { Stop-Process -Id $servidor.Id -Force -ErrorAction SilentlyContinue }
}
