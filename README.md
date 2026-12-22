# madrugachan

Mod Fabric client-side para Minecraft 1.21.1 que mantém um totem na
offhand automaticamente. Feito pra server de anarquia.

## Teclas
- T — liga/desliga
- R — força resync de inventário (use se o totem "sumir")

## Config
`config/madrugachan.json`

| campo | padrão | função |
|---|---|---|
| enabled | true | liga o mod |
| emptyOnly | false | só troca se a offhand estiver vazia (use com escudo) |
| delayTicks | 1 | ticks entre trocas; suba pra 2 ou 3 se der desync |
| allowInScreens | false | funciona com tela aberta |
| showHud | true | overlay |
| hudX / hudY | 6 / 6 | posição do overlay |
| warnWhenEmpty | true | avisa no chat quando zera os totens |

## Build
`gradle build` — o jar sai em `build/libs/`.

## Licença
MIT
