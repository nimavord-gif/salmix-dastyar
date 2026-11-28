package ir.yar.assistant.assistant

import android.service.voice.VoiceInteractionService

/**
 * Registers the app as an Android Default Digital Assistant.
 * Triggered by the system when the user holds the Home or Power button.
 */
class YarVoiceInteractionService : VoiceInteractionService()
