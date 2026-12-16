package com.example.viewmodel

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.ai.AiRepository
import com.example.data.ai.FirebaseAiRepository
import com.example.data.model.ClassLevel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class TutorChatMessage(
    val id: String,
    val isUser: Boolean,
    val text: String,
    val attachedBitmap: Bitmap? = null,
    val isStreaming: Boolean = false
)

class AiTeacherViewModel(
    private val aiRepository: AiRepository
) : ViewModel() {

    val isLiveGeminiEnabled: Boolean = aiRepository.isLiveGeminiEnabled

    private val _messages = MutableStateFlow(
        listOf(
            TutorChatMessage(
                id = "welcome",
                isUser = false,
                text = "नमस्ते! मैं आपका ज्ञान साथी AI शिक्षक हूँ।\n" +
                    "आप हिंदी या अंग्रेजी में कोई भी गणित, विज्ञान या बिहार बोर्ड प्रश्न पूछ सकते हैं, फ़ोटो जोड़ सकते हैं या माइक से बोल सकते हैं।\n\n" +
                    "Hello! Ask any Class 9 or Class 10 doubt by text, voice, or photo."
            )
        )
    )
    val messages: StateFlow<List<TutorChatMessage>> = _messages.asStateFlow()

    private val _attachedImage = MutableStateFlow<Bitmap?>(null)
    val attachedImage: StateFlow<Bitmap?> = _attachedImage.asStateFlow()

    private val _isSending = MutableStateFlow(false)
    val isSending: StateFlow<Boolean> = _isSending.asStateFlow()

    fun attachPhotoFromUri(context: Context, uri: Uri) {
        viewModelScope.launch {
            val bmp = withContext(Dispatchers.IO) {
                try {
                    context.contentResolver.openInputStream(uri)?.use { stream ->
                        val raw = BitmapFactory.decodeStream(stream)
                        raw?.let {
                            val scale = minOf(1024f / it.width, 1024f / it.height, 1f)
                            if (scale < 1f) {
                                Bitmap.createScaledBitmap(
                                    it,
                                    (it.width * scale).toInt().coerceAtLeast(1),
                                    (it.height * scale).toInt().coerceAtLeast(1),
                                    true
                                )
                            } else it
                        }
                    }
                } catch (e: Exception) {
                    Log.e(TAG, "Failed to decode attached image", e)
                    null
                }
            }
            _attachedImage.value = bmp
        }
    }

    fun clearAttachedPhoto() {
        _attachedImage.value = null
    }

    fun sendMessage(prompt: String, classLevel: ClassLevel, hindiFirst: Boolean) {
        val clean = prompt.trim()
        val photo = _attachedImage.value
        if (clean.isEmpty() && photo == null) return
        if (_isSending.value) return

        val effectivePrompt = clean.ifEmpty {
            "कृपया इस प्रश्न की फ़ोटो का चरणबद्ध हल समझाएँ। Please solve this photo question."
        }
        val userMsg = TutorChatMessage(
            id = "u_${System.currentTimeMillis()}",
            isUser = true,
            text = effectivePrompt,
            attachedBitmap = photo
        )
        val botId = "b_${System.currentTimeMillis() + 1}"
        val botPlaceholder = TutorChatMessage(
            id = botId,
            isUser = false,
            text = "...",
            isStreaming = true
        )

        _attachedImage.value = null
        _messages.value = _messages.value + userMsg + botPlaceholder
        _isSending.value = true

        viewModelScope.launch {
            try {
                aiRepository.streamTutorReply(
                    prompt = effectivePrompt,
                    attachedImage = photo,
                    classLevel = classLevel,
                    hindiFirst = hindiFirst
                ).collect { chunk ->
                    _messages.value = _messages.value.map { msg ->
                        if (msg.id == botId) msg.copy(text = chunk, isStreaming = true) else msg
                    }
                }
                _messages.value = _messages.value.map { msg ->
                    if (msg.id == botId) msg.copy(isStreaming = false) else msg
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "AI Teacher request timed out", e)
                updateBotError(
                    botId,
                    "समय सीमा समाप्त हो गई। कृपया इंटरनेट जाँचें और पुनः प्रयास करें।\nRequest timed out after 60 seconds. Please try again."
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "AI Teacher request failed", e)
                updateBotError(
                    botId,
                    e.localizedMessage ?: "AI उत्तर प्राप्त करने में त्रुटि हुई। कृपया पुनः प्रयास करें।"
                )
            } finally {
                _isSending.value = false
            }
        }
    }

    private fun updateBotError(botId: String, errorText: String) {
        _messages.value = _messages.value.map { msg ->
            if (msg.id == botId) msg.copy(text = errorText, isStreaming = false) else msg
        }
    }

    companion object {
        private const val TAG = "AiTeacherViewModel"

        fun factory(): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return AiTeacherViewModel(FirebaseAiRepository()) as T
            }
        }
    }
}
