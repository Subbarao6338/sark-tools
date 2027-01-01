package com.toolbox.nav

import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.material3.Text
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.toolbox.ai.AiWebViewScreen
import com.toolbox.ai.EpicAiScreen
import com.toolbox.pokedex.PokedexScreen
import com.toolbox.social.biocard.SocialBioScreen
import com.toolbox.social.hashtag.HashtagGeneratorScreen
import com.toolbox.social.preview.SocialPreviewScreen
import com.toolbox.social.quotemaker.QuoteMakerScreen
import com.toolbox.web.EpicWebToolsScreen
import com.toolbox.web.WebToolsScreen

/** AI Studio, Perchance, social, web, and Pokédex routes. */
@OptIn(ExperimentalSharedTransitionApi::class)
internal fun NavGraphBuilder.aiHubNavGraph(
    navController: NavController,
    sharedTransitionScope: SharedTransitionScope,
    startDest: Any,
    isDefaultTool: Boolean,
) {
    composable<WebToolsNav> { ToolScreen("Web Tools", "web_tools", navController, sharedTransitionScope, this@composable, isDefaultRoot = isDefaultTool && startDest is WebToolsNav, accent = androidx.compose.ui.graphics.Color(0xFF0288D1)) { WebToolsScreen() } }
    composable<Pokedex> { ToolScreen("Pokédex", "pokedex", navController, sharedTransitionScope, this@composable, isDefaultRoot = isDefaultTool && startDest is Pokedex, accent = androidx.compose.ui.graphics.Color(0xFFE53935)) { PokedexScreen() } }
    composable<HashtagGenerator> { ToolScreen("Hashtags", "hashtag_generator", navController, sharedTransitionScope, this@composable, accent = androidx.compose.ui.graphics.Color(0xFFE91E63)) { HashtagGeneratorScreen() } }
    composable<SocialBio> { ToolScreen("Bio Link Card", "social_bio", navController, sharedTransitionScope, this@composable, accent = androidx.compose.ui.graphics.Color(0xFFE91E63)) { SocialBioScreen() } }
    composable<SocialPreview> { ToolScreen("Post Previewer", "social_preview", navController, sharedTransitionScope, this@composable, accent = androidx.compose.ui.graphics.Color(0xFFE91E63)) { SocialPreviewScreen() } }
    composable<QuoteMaker> { ToolScreen("Quote Creator", "quote_maker", navController, sharedTransitionScope, this@composable, accent = androidx.compose.ui.graphics.Color(0xFFE91E63)) { QuoteMakerScreen() } }
    composable<PerchanceAi> {
        ToolScreen("Perchance AI", "perchance_ai", navController, sharedTransitionScope, this@composable) {
            com.toolbox.ai.PerchanceAiScreen(
                onLaunchWebView = { url, _, _ ->
                    when {
                        url.contains("text-generator") || url.contains("story") -> navController.navigate(PerchanceTextGen)
                        url.contains("photo-generator") || url.contains("art") || url.contains("anime") -> navController.navigate(PerchancePhotoGen)
                        url.contains("chat") -> navController.navigate(PerchanceChat)
                        else -> navController.navigate(PerchanceTextGen)
                    }
                }
            )
        }
    }
    composable<PerchanceTextGen> {
        AiWebViewScreen(
            initialUrl = "https://perchance.org/ai-text-generator",
            toolKey = "perchance_text_gen",
            toolName = "Perchance AI Text Generator",
            defaultPresets = listOf(
                "Text Gen" to "https://perchance.org/ai-text-generator",
                "Story Gen" to "https://perchance.org/ai-story-generator",
                "Character Bio" to "https://perchance.org/character-generator",
                "Writing Prompt" to "https://perchance.org/writing-prompt-generator",
            ),
            onBack = { navController.popBackStack() },
        )
    }
    composable<PerchancePhotoGen> {
        AiWebViewScreen(
            initialUrl = "https://perchance.org/ai-photo-generator",
            toolKey = "perchance_photo_gen",
            toolName = "Perchance AI Photo Generator",
            defaultPresets = listOf(
                "Photo Gen" to "https://perchance.org/ai-photo-generator",
                "Anime Gen" to "https://perchance.org/ai-anime-generator",
                "Art Gen" to "https://perchance.org/ai-art-generator",
                "Text to Image" to "https://perchance.org/text-to-image-plugin",
            ),
            onBack = { navController.popBackStack() },
        )
    }
    composable<PerchanceChat> {
        AiWebViewScreen(
            initialUrl = "https://perchance.org/ai-chat",
            toolKey = "perchance_chat",
            toolName = "Perchance AI Chat",
            defaultPresets = listOf(
                "AI Chat" to "https://perchance.org/ai-chat",
                "Character Chat" to "https://perchance.org/ai-character-chat",
                "Roleplay Hub" to "https://perchance.org/ai-rpg",
            ),
            onBack = { navController.popBackStack() },
        )
    }
    composable<PerchanceVideoGen> {
        AiWebViewScreen(
            initialUrl = "https://perchance.org/ai-video-generator",
            toolKey = "perchance_video_gen",
            toolName = "Perchance AI Video Generator",
            defaultPresets = listOf(
                "Video Gen" to "https://perchance.org/ai-video-generator",
                "Animation" to "https://perchance.org/ai-cinematic-video-generator",
                "Text-to-Video" to "https://perchance.org/text-to-video",
            ),
            onBack = { navController.popBackStack() },
        )
    }
    composable<PerchanceStoryGen> {
        AiWebViewScreen(
            initialUrl = "https://perchance.org/ai-story-generator",
            toolKey = "perchance_story_gen",
            toolName = "Perchance AI Story Generator",
            defaultPresets = listOf(
                "Story Gen" to "https://perchance.org/ai-story-generator",
                "Novel Outline" to "https://perchance.org/ai-novel-generator",
                "Plot Twist" to "https://perchance.org/plot-generator",
            ),
            onBack = { navController.popBackStack() },
        )
    }
    composable<PerchanceCharacterGen> {
        AiWebViewScreen(
            initialUrl = "https://perchance.org/character-generator",
            toolKey = "perchance_character_gen",
            toolName = "Perchance Character Generator",
            defaultPresets = listOf(
                "Character Bio" to "https://perchance.org/character-generator",
                "NPC Maker" to "https://perchance.org/npc-generator",
                "Persona" to "https://perchance.org/ai-character-profile",
            ),
            onBack = { navController.popBackStack() },
        )
    }
    composable<PerchanceAnimeGen> {
        AiWebViewScreen(
            initialUrl = "https://perchance.org/ai-anime-generator",
            toolKey = "perchance_anime_gen",
            toolName = "Perchance AI Anime Generator",
            defaultPresets = listOf(
                "Anime Gen" to "https://perchance.org/ai-anime-generator",
                "Manga Art" to "https://perchance.org/manga-generator",
                "Anime Avatar" to "https://perchance.org/anime-character-generator",
            ),
            onBack = { navController.popBackStack() },
        )
    }
    composable<PerchanceRpgGen> {
        AiWebViewScreen(
            initialUrl = "https://perchance.org/ai-rpg",
            toolKey = "perchance_rpg_gen",
            toolName = "Perchance AI RPG",
            defaultPresets = listOf(
                "RPG Hub" to "https://perchance.org/ai-rpg",
                "Text Adventure" to "https://perchance.org/ai-text-adventure",
                "Dungeon Crawl" to "https://perchance.org/dungeon-generator",
            ),
            onBack = { navController.popBackStack() },
        )
    }
    composable<PerchanceWritingPrompt> {
        AiWebViewScreen(
            initialUrl = "https://perchance.org/writing-prompt-generator",
            toolKey = "perchance_writing_prompt",
            toolName = "Perchance Writing Prompts",
            defaultPresets = listOf(
                "Writing Prompt" to "https://perchance.org/writing-prompt-generator",
                "Dialogue Prompts" to "https://perchance.org/dialogue-prompt-generator",
                "First Lines" to "https://perchance.org/first-line-generator",
            ),
            onBack = { navController.popBackStack() },
        )
    }
    composable<PerchanceLoreGen> {
        AiWebViewScreen(
            initialUrl = "https://perchance.org/fantasy-world-generator",
            toolKey = "perchance_lore_gen",
            toolName = "Perchance World & Lore",
            defaultPresets = listOf(
                "World Gen" to "https://perchance.org/fantasy-world-generator",
                "Magic System" to "https://perchance.org/magic-system-generator",
                "Faction Maker" to "https://perchance.org/faction-generator",
            ),
            onBack = { navController.popBackStack() },
        )
    }
    composable<PerchanceDialogueGen> {
        AiWebViewScreen(
            initialUrl = "https://perchance.org/dialogue-generator",
            toolKey = "perchance_dialogue_gen",
            toolName = "Perchance AI Dialogue",
            defaultPresets = listOf(
                "Dialogue Gen" to "https://perchance.org/dialogue-generator",
                "Script Banter" to "https://perchance.org/banter-generator",
                "Quotes" to "https://perchance.org/quote-generator",
            ),
            onBack = { navController.popBackStack() },
        )
    }
    composable<PerchanceVoiceActor> {
        AiWebViewScreen(
            initialUrl = "https://perchance.org/ai-voice-generator",
            toolKey = "perchance_voice_actor",
            toolName = "Perchance AI Voice & Audio",
            defaultPresets = listOf(
                "Voice Gen" to "https://perchance.org/ai-voice-generator",
                "TTS Engine" to "https://perchance.org/text-to-speech-generator",
                "Sound Effects" to "https://perchance.org/sound-effect-generator",
            ),
            onBack = { navController.popBackStack() },
        )
    }
    composable<PerchanceArtPlugin> {
        AiWebViewScreen(
            initialUrl = "https://perchance.org/text-to-image-plugin",
            toolKey = "perchance_art_plugin",
            toolName = "Perchance Art Plugin",
            defaultPresets = listOf(
                "Art Plugin" to "https://perchance.org/text-to-image-plugin",
                "AI Art Studio" to "https://perchance.org/ai-art-generator",
                "Styles" to "https://perchance.org/art-style-generator",
            ),
            onBack = { navController.popBackStack() },
        )
    }
    composable<PerchanceNameGen> {
        AiWebViewScreen(
            initialUrl = "https://perchance.org/fantasy-name-generator",
            toolKey = "perchance_name_gen",
            toolName = "Perchance Fantasy Names",
            defaultPresets = listOf(
                "Fantasy Names" to "https://perchance.org/fantasy-name-generator",
                "Sci-Fi Names" to "https://perchance.org/scifi-name-generator",
                "Town Names" to "https://perchance.org/town-name-generator",
            ),
            onBack = { navController.popBackStack() },
        )
    }
    composable<HuggingFaceAi> {
        AiWebViewScreen(
            initialUrl = "https://huggingface.co/chat",
            toolKey = "huggingface_ai",
            toolName = "Hugging Face AI",
            defaultPresets = listOf(
                "HuggingChat" to "https://huggingface.co/chat",
                "Models" to "https://huggingface.co/models",
                "Spaces" to "https://huggingface.co/spaces",
                "Datasets" to "https://huggingface.co/datasets",
            ),
            onBack = { navController.popBackStack() },
        )
    }
    composable<EpicImageGen> { ToolScreen("AI Image Gen", "image-gen", navController, sharedTransitionScope, this@composable) { com.toolbox.ai.EpicAiScreen("image-gen") } }
    composable<EpicChat> { ToolScreen("AI Chat Assistant", "chat", navController, sharedTransitionScope, this@composable) { com.toolbox.ai.EpicAiScreen("chat") } }
    composable<EpicLocal> { ToolScreen("Local AI Utilities", "local", navController, sharedTransitionScope, this@composable) { com.toolbox.ai.EpicAiScreen("local") } }
    composable<EpicSocial> { ToolScreen("Social Audit", "social", navController, sharedTransitionScope, this@composable) { com.toolbox.web.EpicWebToolsScreen("social") } }
    composable<EpicSocialDownloader> { ToolScreen("Social Downloader", "social-downloader", navController, sharedTransitionScope, this@composable) { com.toolbox.web.EpicWebToolsScreen("social-downloader") } }
    composable<EpicExtensionSources> { ToolScreen("Extension Sources", "extension-sources", navController, sharedTransitionScope, this@composable) { com.toolbox.web.EpicWebToolsScreen("extension-sources") } }
    composable<EpicArchive> { ToolScreen("Web Archive", "archive", navController, sharedTransitionScope, this@composable) { com.toolbox.web.EpicWebToolsScreen("archive") } }
    composable<EpicUrl2pdf> { ToolScreen("URL to PDF", "url2pdf", navController, sharedTransitionScope, this@composable) { com.toolbox.web.EpicWebToolsScreen("url2pdf") } }
    composable<EpicUserscripts> { ToolScreen("User Scripts", "userscripts", navController, sharedTransitionScope, this@composable) { com.toolbox.web.EpicWebToolsScreen("userscripts") } }
    composable<EpicBookmarklets> { ToolScreen("Bookmarklets", "bookmarklets", navController, sharedTransitionScope, this@composable) { com.toolbox.web.EpicWebToolsScreen("bookmarklets") } }
    composable<EpicUrl2markdown> { ToolScreen("Web URL to Markdown", "url2markdown", navController, sharedTransitionScope, this@composable) { com.toolbox.web.EpicWebToolsScreen("url2markdown") } }
}
