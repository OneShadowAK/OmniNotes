package com.example.data.local

import com.example.data.model.AIMetadata
import com.example.data.model.AttachmentEntity
import com.example.data.model.ChecklistItem
import com.example.data.model.FolderEntity
import com.example.data.model.NoteVersionEntity
import com.example.data.model.OCRMetadata
import com.example.data.model.TranslationMetadata
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory

object JsonHelper {
    val moshi: Moshi = Moshi.Builder()
        .add(KotlinJsonAdapterFactory())
        .build()

    private val checklistType = Types.newParameterizedType(List::class.java, ChecklistItem::class.java)
    private val checklistAdapter = moshi.adapter<List<ChecklistItem>>(checklistType)

    private val translationAdapter = moshi.adapter(TranslationMetadata::class.java)
    private val aiMetadataAdapter = moshi.adapter(AIMetadata::class.java)
    private val ocrMetadataAdapter = moshi.adapter(OCRMetadata::class.java)

    private val attachmentsListType = Types.newParameterizedType(List::class.java, AttachmentEntity::class.java)
    private val attachmentsListAdapter = moshi.adapter<List<AttachmentEntity>>(attachmentsListType)

    private val foldersListType = Types.newParameterizedType(List::class.java, FolderEntity::class.java)
    private val foldersListAdapter = moshi.adapter<List<FolderEntity>>(foldersListType)

    private val versionsListType = Types.newParameterizedType(List::class.java, NoteVersionEntity::class.java)
    private val versionsListAdapter = moshi.adapter<List<NoteVersionEntity>>(versionsListType)

    fun checklistToJson(items: List<ChecklistItem>): String {
        return try {
            checklistAdapter.toJson(items)
        } catch (e: Exception) {
            "[]"
        }
    }

    fun jsonToChecklist(json: String?): List<ChecklistItem> {
        if (json.isNullOrBlank()) return emptyList()
        return try {
            checklistAdapter.fromJson(json) ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }
    }

    fun translationToJson(meta: TranslationMetadata?): String? {
        if (meta == null) return null
        return try {
            translationAdapter.toJson(meta)
        } catch (e: Exception) {
            null
        }
    }

    fun jsonToTranslation(json: String?): TranslationMetadata? {
        if (json.isNullOrBlank()) return null
        return try {
            translationAdapter.fromJson(json)
        } catch (e: Exception) {
            null
        }
    }

    fun aiMetadataToJson(meta: AIMetadata?): String? {
        if (meta == null) return null
        return try {
            aiMetadataAdapter.toJson(meta)
        } catch (e: Exception) {
            null
        }
    }

    fun jsonToAIMetadata(json: String?): AIMetadata? {
        if (json.isNullOrBlank()) return null
        return try {
            aiMetadataAdapter.fromJson(json)
        } catch (e: Exception) {
            null
        }
    }

    fun ocrMetadataToJson(meta: OCRMetadata?): String? {
        if (meta == null) return null
        return try {
            ocrMetadataAdapter.toJson(meta)
        } catch (e: Exception) {
            null
        }
    }

    fun jsonToOCRMetadata(json: String?): OCRMetadata? {
        if (json.isNullOrBlank()) return null
        return try {
            ocrMetadataAdapter.fromJson(json)
        } catch (e: Exception) {
            null
        }
    }

    fun attachmentsToJson(attachments: List<AttachmentEntity>): String {
        return try {
            attachmentsListAdapter.toJson(attachments)
        } catch (e: Exception) {
            "[]"
        }
    }

    fun jsonToAttachments(json: String?): List<AttachmentEntity> {
        if (json.isNullOrBlank()) return emptyList()
        return try {
            attachmentsListAdapter.fromJson(json) ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }
    }
}
