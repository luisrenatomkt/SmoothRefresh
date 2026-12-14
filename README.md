# SmoothRefresh 1.0 (Forge 1.8.9)

## O que faz
- **Frame pacing adaptativo:** entrega frames em intervalos regulares, no maior múltiplo da taxa do monitor que o PC sustenta (60 Hz: 60/120/180/240 FPS). Se não sustentar nem 1x, não limita.
- **Camera Smoothness:** lê o mouse de novo depois da espera, logo antes de desenhar. Sem filtro, sem mudar sensibilidade.
- **Low Latency (opcional, desligado):** `glFinish` para encurtar a fila da GPU; custa FPS.
- Sem menus, HUD, ASM, Mixins, threads novas ou bibliotecas externas. Não altera mecânicas.

## Limitações
- O monitor continua mostrando 60 imagens por segundo. Nada aqui vira 144 Hz.
- **Motion Smoothing não foi implementado.** Interpolar frames adiciona atraso e, em 60 Hz, não há quadro extra para exibir; blur por mistura gera ghosting. Por isso não existe opção falsa no config.
- O ganho é sutil: menos irregularidade e entrada mais recente. Se o seu jogo já roda liso, pode não notar.
- Limitar a FPS reduz o FPS máximo. Sem VSync pode haver tearing.
- O `partialTicks` (posição interpolada das entidades) é calculado antes da espera. Mudar isso exigiria ASM.
- A espera usa um pouco mais de CPU nos últimos 2 ms.
- Com vários monitores, a detecção usa o principal; ajuste `refreshRate` se preciso.
- OptiFine: usa só eventos do Forge, compatibilidade esperada, mas não testada.

## Instalação
1. Instale o Forge 1.8.9 (11.15.1.2318).
2. Copie `SmoothRefresh-1.0.jar` para `.minecraft/mods`.
3. Em Vídeo, coloque **Max Framerate: Unlimited** e **VSync: OFF**. Sem isso o pacing fica inativo (o jogo vem em 120 FPS por padrão).

## Configuração
`.minecraft/config/smoothrefresh.cfg`, criado na primeira execução. Reinicie o jogo após editar.
Opções: `enabled`, `advancedFramePacing`, `cameraSmoothness`, `lowLatencyMode`, `intensity` (1 a 6), `refreshRate`.

## Compilar pelo GitHub Actions
1. Crie um repositório e envie o conteúdo desta pasta para a raiz, **incluindo a pasta oculta `.github`**.
2. Na aba **Actions**, abra o workflow **Build** (roda no push ou em *Run workflow*).
3. Baixe o artifact **SmoothRefresh-1.0** no fim da execução. No runner, o JAR fica em `build/libs/SmoothRefresh-1.0.jar`.

O Java 8 compila o mod; o Java 17 é necessário só para rodar o Gradle com Architectury Loom.

## Como testar
Compare com `enabled=true` e `enabled=false`, no mesmo mundo, girando a câmera devagar e rápido.

## Estrutura
    .github/workflows/build.yml
    build.gradle.kts, settings.gradle.kts, gradle.properties
    src/main/java/com/smoothrefresh/
        SmoothRefresh.java   (mod e config)
        RenderHandler.java   (pacing, mouse, baixa latência)
        PacingGovernor.java  (adaptação)
    src/main/resources/mcmod.info
