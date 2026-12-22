# madrugachan

Mod Fabric client-side para Minecraft 1.21.1 que mantém um totem na
offhand automaticamente. Feito pra server de anarquia.

Fica sempre ativo, inclusive com inventário ou baú aberto, e substitui
qualquer item que estiver na offhand (inclusive escudo).

## Teclas
- R — força resync de inventário (use se o totem "sumir")

## Config
`config/madrugachan.json`

| campo | padrão | função |
|---|---|---|
| showHud | true | overlay |
| hudX / hudY | 6 / 6 | posição do overlay |
| warnWhenEmpty | true | avisa quando zera os totens |

## Build
`gradle build` — o jar sai em `build/libs/`.

## Licença
MIT
