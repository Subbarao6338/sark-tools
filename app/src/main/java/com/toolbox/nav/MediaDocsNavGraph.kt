package com.toolbox.nav

import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.material3.Text
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.toolbox.doctools.CompressPdfScreen
import com.toolbox.doctools.EpicDocToolsScreen
import com.toolbox.doctools.PdfToImagesScreen
import com.toolbox.documents.creator.DocumentCreationScreen
import com.toolbox.documents.pdf.PdfEditorScreen
import com.toolbox.documents.word.WordEditorScreen
import com.toolbox.media.audio.AudioEditorScreen
import com.toolbox.media.audio.SoundExposureScreen
import com.toolbox.media.image.ImageEditorScreen
import com.toolbox.media.imagesuite.ColorPaletteGenScreen
import com.toolbox.media.imagesuite.ImageFormatConverterScreen
import com.toolbox.media.imagesuite.ImageResizerScreen
import com.toolbox.media.video.VideoEditorScreen

/** Media, audio, video, image, PDF, and document tool routes. */
@OptIn(ExperimentalSharedTransitionApi::class)
internal fun NavGraphBuilder.mediaDocsNavGraph(
    navController: NavController,
    sharedTransitionScope: SharedTransitionScope,
    startDest: Any,
    isDefaultTool: Boolean,
) {
    composable<ImageEditor> { ToolScreen("Image Editor", "image_editor", navController, sharedTransitionScope, this@composable, isDefaultRoot = isDefaultTool && startDest is ImageEditor, accent = androidx.compose.ui.graphics.Color(0xFFD81B60)) { ImageEditorScreen() } }
    composable<AudioEditor> { ToolScreen("Audio Editor", "audio_editor", navController, sharedTransitionScope, this@composable, isDefaultRoot = isDefaultTool && startDest is AudioEditor, accent = androidx.compose.ui.graphics.Color(0xFF3949AB)) { AudioEditorScreen() } }
    composable<VideoEditor> { ToolScreen("Video Editor", "video_editor", navController, sharedTransitionScope, this@composable, isDefaultRoot = isDefaultTool && startDest is VideoEditor, accent = androidx.compose.ui.graphics.Color(0xFFE53935)) { VideoEditorScreen() } }
    composable<PdfEditor> { ToolScreen("PDF Editor", "pdf_editor", navController, sharedTransitionScope, this@composable, isDefaultRoot = isDefaultTool && startDest is PdfEditor, accent = androidx.compose.ui.graphics.Color(0xFF00897B)) { PdfEditorScreen() } }
    composable<WordEditor> { ToolScreen("Word Editor", "word_editor", navController, sharedTransitionScope, this@composable, isDefaultRoot = isDefaultTool && startDest is WordEditor, accent = androidx.compose.ui.graphics.Color(0xFF1E88E5)) { WordEditorScreen() } }
    composable<DocumentCreation> { ToolScreen("Document Creation", "document_creation", navController, sharedTransitionScope, this@composable, isDefaultRoot = isDefaultTool && startDest is DocumentCreation, accent = androidx.compose.ui.graphics.Color(0xFF00ACC1)) { DocumentCreationScreen() } }
    composable<ImageResizer> { ToolScreen("Image Resizer", "image_resizer", navController, sharedTransitionScope, this@composable) { ImageResizerScreen() } }
    composable<ImageFormatConverter> { ToolScreen("Image Converter", "image_format_converter", navController, sharedTransitionScope, this@composable) { ImageFormatConverterScreen() } }
    composable<PdfToImages> { ToolScreen("PDF to Images", "pdf_to_images", navController, sharedTransitionScope, this@composable) { PdfToImagesScreen() } }
    composable<CompressPdf> { ToolScreen("Compress PDF", "compress_pdf", navController, sharedTransitionScope, this@composable) { CompressPdfScreen() } }
    composable<ColorPaletteGen> { ToolScreen("Palette Generator", "color_palette_gen", navController, sharedTransitionScope, this@composable) { ColorPaletteGenScreen() } }
    composable<SoundExposure> { ToolScreen("Sound Exposure", "sound_exposure", navController, sharedTransitionScope, this@composable) { SoundExposureScreen() } }
    composable<EpicPdf> { ToolScreen("PDF Hub", "pdf", navController, sharedTransitionScope, this@composable) { com.toolbox.doctools.EpicDocToolsScreen("pdf") } }
    composable<EpicDocxMd> { ToolScreen("Word to MD Converter", "docx-md", navController, sharedTransitionScope, this@composable) { com.toolbox.doctools.EpicDocToolsScreen("docx-md") } }
    composable<EpicDocTranslator> { ToolScreen("Doc Translator", "doc-translator", navController, sharedTransitionScope, this@composable) { com.toolbox.doctools.EpicDocToolsScreen("doc-translator") } }
    composable<EpicText> { ToolScreen("Text Hub", "text", navController, sharedTransitionScope, this@composable) { com.toolbox.doctools.EpicDocToolsScreen("text") } }
    composable<EpicMdEditor> { ToolScreen("Markdown Editor", "md-editor", navController, sharedTransitionScope, this@composable) { com.toolbox.doctools.EpicDocToolsScreen("md-editor") } }
    composable<EpicFinance> { ToolScreen("Finance Hub", "finance", navController, sharedTransitionScope, this@composable) { com.toolbox.doctools.EpicDocToolsScreen("finance") } }
    composable<EpicImage> { ToolScreen("Image Hub", "image", navController, sharedTransitionScope, this@composable) { com.toolbox.doctools.EpicDocToolsScreen("image") } }
    composable<EpicImageLab> { ToolScreen("Image Lab", "image-lab", navController, sharedTransitionScope, this@composable) { com.toolbox.doctools.EpicDocToolsScreen("image-lab") } }
    composable<MorseAudioSynthDest> { ToolScreen("Morse Tone Synth", "morse_audio_synth", navController, sharedTransitionScope, this@composable) { com.toolbox.audiotools.MorseAudioSynthScreen() } }
    composable<DailyToolsPdfDest> {
        ToolScreen("DailyTools PDF Web Suite", "dailytools_pdf_hub", navController, sharedTransitionScope, this@composable) {
            com.toolbox.doctools.DailyToolsPdfHubScreen()
        }
    }
}
