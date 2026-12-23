package com.example.data.ai

import com.example.data.model.SensitivityProfile
import kotlinx.coroutines.delay

data class AiChatTurn(
    val role: String, // "user" or "assistant"
    val content: String
)

data class AiResponse(
    val text: String,
    val isPlaceholder: Boolean = true
)

/**
 * Single AI integration boundary for IUDI SENSIX ULTRA AI 2.0.
 *
 * Firebase setup was declined during project creation, so the app uses
 * [PlaceholderAiRepository] returning clearly labeled example responses.
 * When Firebase AI Logic is enabled later, replace the binding with a
 * Firebase.ai implementation without changing any UI or ViewModel code.
 */
interface AiRepository {
    val isLiveAiConnected: Boolean
    suspend fun chat(
        userMessage: String,
        history: List<AiChatTurn>
    ): AiResponse

    suspend fun explainSensiRecommendation(
        deviceType: String,
        refreshRateHz: Int,
        playStyle: String,
        dpi: Int,
        profile: SensitivityProfile
    ): AiResponse

    suspend fun suggestHudAdvice(
        fingers: Int,
        fireButtonSize: Int,
        style: String
    ): AiResponse
}

class PlaceholderAiRepository : AiRepository {
    override val isLiveAiConnected: Boolean = false

    override suspend fun chat(
        userMessage: String,
        history: List<AiChatTurn>
    ): AiResponse {
        delay(350)
        val q = userMessage.lowercase()
        val turnsCount = history.size
        val contextNote = if (turnsCount > 0) {
            " (contexto local: $turnsCount mensagem(ns) anterior(es))"
        } else {
            ""
        }

        val body = when {
            listOf("sensi", "sensibilidade", "capa", "dpi", "puxada").any { it in q } ->
                "Para calibrar sua sensibilidade no Free Fire, use o seguinte ponto de partida:\n" +
                "• Geral: 95–100 (agilidade para virar rápido)\n" +
                "• Ponto Vermelho: 90–95 (firmeza no capa de curto alcance)\n" +
                "• Mira 2x / 4x: 78–86 / 68–76 (controle em média distância)\n" +
                "• Botão de tiro: entre 48% e 54% para puxadas secas em J ou linha reta.\n" +
                "Dica: ajuste 2 pontos por vez no modo treinamento antes de mexer na DPI do aparelho."

            listOf("hud", "dedo", "gelo", "botão").any { it in q } ->
                "Sugestão prática de HUD:\n" +
                "• 2 dedos: mantenha o botão de tiro livre no canto inferior direito e o gelo próximo ao polegar.\n" +
                "• 3 dedos: mova o segundo botão de tiro ou gelo para o topo esquerdo e use o indicador.\n" +
                "• 4 dedos: separe agachar, gelo e pular em zonas distintas para executar gelo agachado sem travar a câmera.\n" +
                "Você pode testar os layouts interativos na aba HUD AI e avaliar o seu no Analisador de HUD."

            listOf("arma", "mp40", "m1887", "desert", "ak47", "scar", "awm", "ump").any { it in q } ->
                "Cada categoria de arma pede uma puxada diferente:\n" +
                "• SMG (MP40, UMP): puxada curta e rápida.\n" +
                "• Shotgun (M1887): puxada seca em J logo no início do disparo.\n" +
                "• AR (SCAR, AK47): puxada progressiva mais suave para segurar o recuo.\n" +
                "• Sniper (AWM): mira mais baixa para microajustes estáveis.\n" +
                "Abra a ferramenta 'Sensi por Arma' para salvar o perfil ideal."

            listOf("free fire", "ff", "ranqueada", "x1", "cs", "personagem", "alok", "kelly").any { it in q } ->
                "No competitivo mobile, consistência vale mais que velocidade extrema:\n" +
                "• Defina uma função clara (Rush, Suporte ou Sniper).\n" +
                "• Treine 5 minutos de Capa e Precisão antes da ranqueada.\n" +
                "• Mantenha o aparelho frio e com brilho equilibrado para evitar queda de FPS."

            listOf("celular", "lag", "fps", "bateria", "desempenho", "otimizar", "esquentar").any { it in q } ->
                "Para melhorar a fluidez de forma segura no Android:\n" +
                "• Feche apps pesados em segundo plano antes de abrir o jogo.\n" +
                "• Desative a economia de bateria e ative o modo Não Perturbe.\n" +
                "• Mantenha ao menos 15% de armazenamento livre.\n" +
                "• Evite jogar carregando para reduzir temperatura e throttling.\n" +
                "Confira seus dados reais no Monitor de Desempenho."

            listOf("estudo", "escola", "prova", "matemática", "história", "redação", "aprender").any { it in q } ->
                "Uma rotina eficiente de estudos combina:\n" +
                "• Blocos focados de 25 minutos com 5 minutos de pausa (técnica Pomodoro — você pode usar o Cronômetro Gamer).\n" +
                "• Revisão ativa: explique o conteúdo com suas próprias palavras.\n" +
                "• Resolução de exercícios práticos antes de reler o resumo."

            listOf("programação", "kotlin", "android", "html", "javascript", "código", "app", "tecnologia").any { it in q } ->
                "No desenvolvimento Android moderno:\n" +
                "• Kotlin + Jetpack Compose simplificam interfaces reativas.\n" +
                "• Room e DataStore guardam dados locais com segurança.\n" +
                "• Chaves de API nunca devem ficar embutidas diretamente no APK — use um backend seguro ou Firebase AI Logic."

            else ->
                "Recebi sua pergunta sobre \"$userMessage\".$contextNote\n\n" +
                "Como este app está atualmente no modo de demonstração local da IA, estou exibindo uma resposta de exemplo. " +
                "Quando você ativar o Firebase AI Logic neste projeto no AI Studio, esta mesma conversa passará a responder em tempo real com Gemini sobre qualquer assunto permitido."
        }

        return AiResponse(
            text = "[Resposta de exemplo • Firebase necessário para IA ao vivo]\n\n$body",
            isPlaceholder = true
        )
    }

    override suspend fun explainSensiRecommendation(
        deviceType: String,
        refreshRateHz: Int,
        playStyle: String,
        dpi: Int,
        profile: SensitivityProfile
    ): AiResponse {
        delay(220)
        return AiResponse(
            text = "[Análise de exemplo • Firebase necessário para Gemini ao vivo]\n" +
                "Perfil calculado localmente para aparelho $deviceType (${refreshRateHz}Hz), estilo $playStyle e referência de DPI $dpi:\n" +
                "• Geral ${profile.general} prioriza resposta de rotação compatível com a taxa de atualização.\n" +
                "• Ponto Vermelho ${profile.redDot} ajuda a estabilizar a puxada inicial com botão de tiro em ${profile.fireButtonSize}%.\n" +
                "• Miras 2x (${profile.scope2x}) e 4x (${profile.scope4x}) reduzem a oscilação em rajadas de média distância.",
            isPlaceholder = true
        )
    }

    override suspend fun suggestHudAdvice(
        fingers: Int,
        fireButtonSize: Int,
        style: String
    ): AiResponse {
        delay(200)
        val sizeTip = when {
            fireButtonSize < 45 -> "Seu botão está pequeno: favorece puxada rápida, mas pode gerar erros de toque em telas compactas."
            fireButtonSize > 60 -> "Seu botão está grande: ótimo conforto, mas diminui o espaço vertical para arrastar a mira."
            else -> "Tamanho equilibrado ($fireButtonSize%) para boa área de toque e espaço livre de puxada."
        }
        return AiResponse(
            text = "[Sugestão de exemplo • Firebase necessário para Gemini ao vivo]\n" +
                "Para HUD de $fingers dedos focado em $style:\n" +
                "• $sizeTip\n" +
                "• Posicione o botão de gelo onde seu polegar ou indicador alcance sem tirar o foco da mira.\n" +
                "• Reduza a transparência de botões secundários após decorar as posições.",
            isPlaceholder = true
        )
    }
}
