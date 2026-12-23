package com.example.data.model

object SensixPresets {

    val characters = listOf(
        CharacterPreset(
            name = "Alok",
            role = "Rush / Suporte",
            tip = "Sensi ágil para avançar rápido e puxar capa no curto alcance durante a aura.",
            profile = SensitivityProfile(
                name = "Alok Rush Pro", description = "Equilíbrio entre movimentação veloz e capa firme.",
                source = "Personagem", playStyle = "Rush",
                general = 98, redDot = 93, scope2x = 85, scope4x = 76, awmScope = 58, freeLook = 72, dpi = 600, fireButtonSize = 50
            )
        ),
        CharacterPreset(
            name = "Kelly",
            role = "Flanco / Velocidade",
            tip = "Geral alta ajuda a acompanhar inimigos após disparar no sprint.",
            profile = SensitivityProfile(
                name = "Kelly Velocity", description = "Alta resposta para flanco e troca rápida.",
                source = "Personagem", playStyle = "Agressivo",
                general = 100, redDot = 95, scope2x = 88, scope4x = 78, awmScope = 60, freeLook = 78, dpi = 640, fireButtonSize = 48
            )
        ),
        CharacterPreset(
            name = "Tatsuya",
            role = "Rush Explosivo",
            tip = "Ideal para avanços com dash e viradas de 180° instantâneas.",
            profile = SensitivityProfile(
                name = "Tatsuya Dash Capa", description = "Movimento ultra rápido com foco em SMG e 12.",
                source = "Personagem", playStyle = "Rush",
                general = 100, redDot = 96, scope2x = 86, scope4x = 75, awmScope = 55, freeLook = 80, dpi = 680, fireButtonSize = 47
            )
        ),
        CharacterPreset(
            name = "Chrono",
            role = "Defesa / Controle",
            tip = "Miras 2x e 4x mais estáveis para segurar posição dentro e fora do escudo.",
            profile = SensitivityProfile(
                name = "Chrono Tático", description = "Precisão em média distância e mira estável.",
                source = "Personagem", playStyle = "Suporte",
                general = 92, redDot = 86, scope2x = 79, scope4x = 70, awmScope = 52, freeLook = 64, dpi = 520, fireButtonSize = 55
            )
        ),
        CharacterPreset(
            name = "Skyler",
            role = "Quebra-Gelo / Pressão",
            tip = "Boa leitura lateral para punir inimigos assim que o gelo cair.",
            profile = SensitivityProfile(
                name = "Skyler Breaker", description = "Foco em precisão com AR após quebrar gelo.",
                source = "Personagem", playStyle = "Equilibrado",
                general = 95, redDot = 89, scope2x = 83, scope4x = 74, awmScope = 54, freeLook = 69, dpi = 560, fireButtonSize = 52
            )
        ),
        CharacterPreset(
            name = "Orion",
            role = "Duelista / Curto Alcance",
            tip = "Regule a Red Dot para finalizações limpas logo após sair da forma escarlate.",
            profile = SensitivityProfile(
                name = "Orion Duel", description = "Alta resposta em combate corpo a corpo.",
                source = "Personagem", playStyle = "Rush",
                general = 99, redDot = 94, scope2x = 84, scope4x = 73, awmScope = 50, freeLook = 74, dpi = 620, fireButtonSize = 49
            )
        ),
        CharacterPreset(
            name = "Hayato",
            role = "Dano / Finalização",
            tip = "Puxada controlada com botão de tiro médio evita passar da cabeça.",
            profile = SensitivityProfile(
                name = "Hayato Samurai", description = "Estabilidade para segurar o capa sob pressão.",
                source = "Personagem", playStyle = "Agressivo",
                general = 94, redDot = 90, scope2x = 82, scope4x = 72, awmScope = 54, freeLook = 68, dpi = 550, fireButtonSize = 53
            )
        ),
        CharacterPreset(
            name = "Laura",
            role = "Precisão / Sniper",
            tip = "Aproveite o bônus de precisão com miras mais controladas e AWM firme.",
            profile = SensitivityProfile(
                name = "Laura Precision", description = "Ajuste fino para AR de longa distância e sniper.",
                source = "Personagem", playStyle = "Sniper",
                general = 88, redDot = 82, scope2x = 75, scope4x = 66, awmScope = 46, freeLook = 60, dpi = 480, fireButtonSize = 56
            )
        )
    )

    val weapons = listOf(
        WeaponPreset(
            name = "MP40", category = "SMG", dragStyle = "Puxada curta e rápida",
            profile = SensitivityProfile(
                name = "MP40 Full Capa", description = "Puxada leve para cadência altíssima.",
                source = "Arma", playStyle = "Rush",
                general = 100, redDot = 96, scope2x = 84, scope4x = 72, awmScope = 50, freeLook = 72, dpi = 640, fireButtonSize = 48
            )
        ),
        WeaponPreset(
            name = "UMP", category = "SMG", dragStyle = "Puxada média em linha reta",
            profile = SensitivityProfile(
                name = "UMP Control", description = "Alta taxa de acerto em curta e média distância.",
                source = "Arma", playStyle = "Equilibrado",
                general = 96, redDot = 91, scope2x = 82, scope4x = 74, awmScope = 52, freeLook = 68, dpi = 580, fireButtonSize = 51
            )
        ),
        WeaponPreset(
            name = "M1887 (Doze Velha)", category = "Shotgun", dragStyle = "Puxada seca em J",
            profile = SensitivityProfile(
                name = "M1887 One Tap", description = "Resposta imediata para um tiro na cabeça.",
                source = "Arma", playStyle = "Rush",
                general = 99, redDot = 95, scope2x = 80, scope4x = 70, awmScope = 48, freeLook = 76, dpi = 650, fireButtonSize = 46
            )
        ),
        WeaponPreset(
            name = "Desert Eagle", category = "Pistola", dragStyle = "Arrasto rápido e curto",
            profile = SensitivityProfile(
                name = "Desert Headshot", description = "Equilíbrio preciso para X1 e CS Rank.",
                source = "Arma", playStyle = "Agressivo",
                general = 97, redDot = 93, scope2x = 81, scope4x = 71, awmScope = 50, freeLook = 70, dpi = 600, fireButtonSize = 49
            )
        ),
        WeaponPreset(
            name = "SCAR", category = "AR", dragStyle = "Puxada progressiva suave",
            profile = SensitivityProfile(
                name = "SCAR Estável", description = "Controle excelente em rajadas médias e longas.",
                source = "Arma", playStyle = "Equilibrado",
                general = 92, redDot = 87, scope2x = 80, scope4x = 72, awmScope = 52, freeLook = 64, dpi = 530, fireButtonSize = 54
            )
        ),
        WeaponPreset(
            name = "AK47", category = "AR", dragStyle = "Puxada firme compensando recuo",
            profile = SensitivityProfile(
                name = "AK47 Laser", description = "Segura o recuo vertical para tiros precisos.",
                source = "Arma", playStyle = "Agressivo",
                general = 90, redDot = 84, scope2x = 76, scope4x = 68, awmScope = 50, freeLook = 62, dpi = 500, fireButtonSize = 56
            )
        ),
        WeaponPreset(
            name = "Woodpecker", category = "Rifle Tático", dragStyle = "Puxada precisa no primeiro tiro",
            profile = SensitivityProfile(
                name = "Woodpecker Tap", description = "Dano alto com mira 2x/4x calibrada.",
                source = "Arma", playStyle = "Suporte",
                general = 91, redDot = 86, scope2x = 78, scope4x = 69, awmScope = 48, freeLook = 63, dpi = 520, fireButtonSize = 55
            )
        ),
        WeaponPreset(
            name = "AWM", category = "Sniper", dragStyle = "Microajuste e quick switch",
            profile = SensitivityProfile(
                name = "AWM QuickScope", description = "Firmeza absoluta no zoom de longo alcance.",
                source = "Arma", playStyle = "Sniper",
                general = 86, redDot = 79, scope2x = 72, scope4x = 64, awmScope = 42, freeLook = 58, dpi = 460, fireButtonSize = 58
            )
        )
    )

    val hudPresets = listOf(
        HudPreset(
            id = "hud2", title = "Clássico 2 Dedos Pro", fingers = 2, style = "Equilibrado",
            description = "Layout confortável para celulares compactos e iniciantes evoluírem rápido.",
            fireButtonSize = 54,
            controls = listOf(
                HudControlPoint("MOV", 0.16f, 0.72f, 52f),
                HudControlPoint("TIRO", 0.84f, 0.70f, 44f),
                HudControlPoint("GELO", 0.72f, 0.78f, 34f),
                HudControlPoint("MIRA", 0.88f, 0.45f, 32f),
                HudControlPoint("PULO", 0.90f, 0.58f, 30f),
                HudControlPoint("AGACH", 0.78f, 0.85f, 30f),
                HudControlPoint("CORR", 0.18f, 0.44f, 30f)
            )
        ),
        HudPreset(
            id = "hud3", title = "Híbrido 3 Dedos Rush", fingers = 3, style = "Rush / Gelo Agachado",
            description = "Usa indicador esquerdo para atirar ou colocar gelo enquanto mira com liberdade.",
            fireButtonSize = 50,
            controls = listOf(
                HudControlPoint("MOV", 0.16f, 0.72f, 50f),
                HudControlPoint("TIRO+", 0.18f, 0.24f, 38f),
                HudControlPoint("GELO", 0.12f, 0.42f, 34f),
                HudControlPoint("TIRO", 0.84f, 0.72f, 40f),
                HudControlPoint("MIRA", 0.88f, 0.44f, 32f),
                HudControlPoint("PULO", 0.91f, 0.57f, 30f),
                HudControlPoint("AGACH", 0.74f, 0.80f, 32f),
                HudControlPoint("ARMA", 0.78f, 0.22f, 34f)
            )
        ),
        HudPreset(
            id = "hud4", title = "Competitivo 4 Dedos Ultra", fingers = 4, style = "X1 / Campeonato",
            description = "Separa totalmente movimentação, mira, gelo agachado e troca rápida de armas.",
            fireButtonSize = 46,
            controls = listOf(
                HudControlPoint("MOV", 0.15f, 0.74f, 48f),
                HudControlPoint("TIRO+", 0.17f, 0.20f, 36f),
                HudControlPoint("GELO", 0.28f, 0.24f, 32f),
                HudControlPoint("AGACH", 0.72f, 0.22f, 32f),
                HudControlPoint("MIRA", 0.86f, 0.24f, 34f),
                HudControlPoint("PULO", 0.89f, 0.54f, 30f),
                HudControlPoint("TIRO", 0.83f, 0.72f, 38f),
                HudControlPoint("ARMA", 0.74f, 0.44f, 30f),
                HudControlPoint("CORR", 0.14f, 0.45f, 28f)
            )
        )
    )

    val tutorialSteps = listOf(
        TutorialStep(
            1, "Bem-vindo ao IUDI SENSIX 2.0",
            "Sua central completa em preto e roxo neon com geradores de sensibilidade, HUD, treinos gamer, monitor de hardware e IA integrada.",
            "Explore as abas inferiores ou abra o menu lateral para acessar todas as 20 opções."
        ),
        TutorialStep(
            2, "Calibre sua Sensibilidade",
            "Comece em Sensi AI Pro ou escolha seu personagem/arma favorita. Todos os perfis são salvos automaticamente no histórico.",
            "Marque seus melhores perfis com estrela para encontrá-los em Favoritos."
        ),
        TutorialStep(
            3, "Use a Calculadora de DPI com segurança",
            "A DPI altera o tamanho de elementos do Android. O app sugere faixas seguras para evitar que a tela fique pequena demais.",
            "Anote sua DPI original antes de testar valores novos nas Opções do Desenvolvedor."
        ),
        TutorialStep(
            4, "Monte e avalie seu HUD",
            "Visualize layouts 2, 3 e 4 dedos no HUD AI e use o Analisador de HUD para receber uma nota de 0 a 100 com dicas práticas.",
            "Ajuste o tamanho do botão de tiro aos poucos e teste em partidas casuais."
        ),
        TutorialStep(
            5, "Treine todos os dias",
            "Use Treino de Capa, Reflexo, Precisão e Movimentação para evoluir sua coordenação e desbloquear medalhas em Conquistas.",
            "Acompanhe seus recordes e use o Cronômetro Gamer para sessões de treino."
        ),
        TutorialStep(
            6, "IA IUDI ULTRA & Free Fire",
            "A IA IUDI ULTRA conversa sobre Free Fire, tecnologia, estudos e jogos (requer internet e ativação do Firebase para respostas ao vivo via Gemini). Use o botão Abrir Free Fire quando quiser ir direto ao jogo.",
            "No menu lateral você pode ativar a tentativa de abertura automática ao iniciar o app."
        )
    )

    val changelog = listOf(
        "Versão 2.0.0 — Lançamento Ultra" to listOf(
            "Visual renovado em preto OLED e roxo neon com bordas luminosas",
            "20 ferramentas completas de sensibilidade, HUD, treinos e sistema",
            "Integração nativa Kotlin para verificar e abrir o Free Fire / Free Fire MAX",
            "Monitor de desempenho lendo RAM, armazenamento, bateria, Hz e CPU reais",
            "Sistema de favoritos, histórico automático, busca global e conquistas",
            "Backup e restauração JSON + exportação de perfis em TXT e JSON",
            "Personalização Ultra com 4 paletas neon, brilho ajustável e animações"
        ),
        "Versão 1.0 — Base Conceitual" to listOf(
            "Conceito inicial de sensibilidade e dicas para jogadores mobile",
            "Estrutura de perfis básicos e orientações de treino"
        )
    )

    val toolCatalog: List<ToolEntry> = listOf(
        ToolEntry("t1", 1, "Sensi AI Pro", "Recomendações inteligentes por aparelho e estilo", "Sensi", "sensi_ai_pro", requiresInternet = true),
        ToolEntry("t2", 2, "Sensi por Personagem", "Perfis dedicados para Alok, Kelly, Tatsuya e mais", "Sensi", "sensi_character"),
        ToolEntry("t3", 3, "Sensi por Arma", "Configurações por categoria: SMG, Shotgun, AR e Sniper", "Sensi", "sensi_weapon"),
        ToolEntry("t4", 4, "HUD AI", "Sugestões visuais de HUD para 2, 3 e 4 dedos", "HUD", "hud_ai"),
        ToolEntry("t5", 5, "Analisador de HUD", "Avalie sua configuração atual e ganhe dicas", "HUD", "hud_analyzer"),
        ToolEntry("t6", 6, "Calculadora de DPI", "Calcule referências seguras de menor largura", "Sensi", "dpi_calculator"),
        ToolEntry("t7", 7, "Comparador Pro", "Compare dois perfis de sensibilidade lado a lado", "Sensi", "comparator"),
        ToolEntry("t8", 8, "Sensi Aleatória", "Gere combinações balanceadas instantâneas", "Sensi", "sensi_random"),
        ToolEntry("t9", 9, "Sensi Personalizada", "Ajuste fino com controles individuais", "Sensi", "sensi_custom"),
        ToolEntry("t10", 10, "Gerador de Perfil", "Crie perfis completos com nome e descrição", "Sensi", "profile_generator"),
        ToolEntry("t11", 11, "Treino de Capa", "Exercício interativo de puxada vertical", "Treinos", "train_capa"),
        ToolEntry("t12", 12, "Treino de Reflexo", "Minigame de reação medido em milissegundos", "Treinos", "train_reflex"),
        ToolEntry("t13", 13, "Treino de Precisão", "Acerte alvos móveis em 20 segundos", "Treinos", "train_precision"),
        ToolEntry("t14", 14, "Treino de Movimentação", "Sequências interativas de gelo, pulo e tiro", "Treinos", "train_movement"),
        ToolEntry("t15", 15, "Cronômetro Gamer", "Temporizador, contagem regressiva e voltas", "Sistema", "gamer_timer"),
        ToolEntry("t16", 16, "Monitor de Desempenho", "RAM, bateria, Hz, CPU e armazenamento reais", "Sistema", "performance_monitor"),
        ToolEntry("t17", 17, "Game Booster Informativo", "Checklist seguro para otimizar suas partidas", "Sistema", "game_booster"),
        ToolEntry("t18", 18, "Central de Notificações", "Avisos, dicas e novidades do aplicativo", "Sistema", "notifications"),
        ToolEntry("t19", 19, "Sistema de Conquistas", "Desbloqueie medalhas jogando os treinos", "Sistema", "achievements"),
        ToolEntry("t20", 20, "Personalização Ultra", "Cores neon, efeitos de luz e animações", "Sistema", "ultra_customize")
    )
}
