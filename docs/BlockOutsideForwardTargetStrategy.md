# BlockOutsideForwardTargetStrategy

Este documento explica a estratégia usada em `app/src/main/java/com/example/mycoachmark/tourtip/targetclick/BlockOutsideForwardTargetStrategy.kt`. O objetivo é descrever por que ela existe, como ela se apoia no *Strategy Pattern* e o papel de cada parte do fluxo de gestos Compose.

## Por que um Strategy

`TargetClickStrategy` define uma interface simples (`handle`) para decidir como o coachmark responde a toques. `BlockOutsideForwardTargetStrategy` é uma implementação concreta dessa interface que:

- bloqueia todos os toques que ocorrem fora do `Rect` alvo (`localTarget`), impedindo-os de vazarem para camadas subjacentes;
- quando o toque está dentro do alvo, encaminha o clique (`onTargetClick`) e o dismiss (`onDismiss`) e garante que o gesto atual termine completamente antes de liberar o ponteiro.

Esse isolamento do comportamento numa classe separada segue o *Strategy Pattern* porque o coachmark pode trocar essa política sem mudar o restante do código que gera o overlay.

## PointerInputScope e a API de gestos

- `PointerInputScope` é o contexto onde você descreve como reagir a eventos no Compose. Ele provê helpers suspensos como `awaitEachGesture`, `awaitFirstDown` e `awaitPointerEvent`, além do `currentEvent`, que representa o evento mais recente ainda não processado.
- `awaitEachGesture` cria um loop contínuo: dentro dele você recebe cada toque completo (down + move(s) + up). Quando o gesto termina, o bloco termina e o Compose aguarda o próximo gesto.
- `awaitFirstDown(requireUnconsumed = false)` pausa até o primeiro ponteiro tocar a tela — mesmo que outro componente já tenha consumido o evento. Isso garante que o coachmark veja o toque inicial para decidir se está dentro ou fora do target.
- `awaitPointerEvent()` dentro dos loops subsequentes retorna os eventos seguintes daquele gesto (movimentação, subida do dedo, etc.).

## Passo a passo do código

1. **`awaitEachGesture { ... }`** (linhas 14-34) – a cada gesto:
   - chama `awaitFirstDown` e guarda o evento inicial em `down`.
   - calcula `insideTarget` checando se a posição do toque está dentro de `localTarget`.
2. **Caso dentro do target**:
   - consome o evento inicial (`currentEvent.changes.forEach { it.consume() }`) para evitar que camadas inferiores processem o clique.
   - dispara `onTargetClick` e `onDismiss`, porque o coachmark quer reagir imediatamente.
   - entra num loop (`var e = awaitPointerEvent(); while (e.changes.any { it.pressed }) { ... }`) para seguir consumindo todos os eventos até o usuário soltar o dedo. Cada `awaitPointerEvent` atualiza `e`, e `e.changes.forEach { it.consume() }` garante que o Compose não repasse eventos parciais.
3. **Caso fora do target**:
   - consome o evento inicial da mesma forma.
   - usa um `do/while` que chama `awaitPointerEvent` até não haver mais ponteiros pressionados (`e.changes.any { it.pressed }` é falso). Esse bloco bloqueia o toque na tela inteira enquanto o usuário está fora do highlight, mas sem disparar callbacks.

## Resumo

O retorno desse comportamento é um overlay que:

- aceita cliques apenas quando o usuário toca exatamente no objetivo (`within target`);
- consome todos os eventos daquele gesto para evitar efeitos colaterais;
- se adapta à API de gestos do Compose graças ao `PointerInputScope` e aos helpers `awaitEachGesture` / `awaitPointerEvent`.

Esse documento complementa o código e pode ser atualizado sempre que o comportamento de toque mudar ou outra estratégia for adicionada.
