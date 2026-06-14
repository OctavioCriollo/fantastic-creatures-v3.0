package com.mythica.creatures.data.local

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Relation

@Entity(
    tableName = "tales",
    foreignKeys = [
        ForeignKey(
            entity = CreatureEntity::class,
            parentColumns = ["id"],
            childColumns = ["creatureId"],
            onDelete = ForeignKey.CASCADE,
        )
    ],
    indices = [Index("creatureId")],
)
data class TaleEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val creatureId: Long,
    val title: String,
    val theme: String,
    val language: String,
    val aiEnriched: Boolean,
    val createdAt: String,
)

@Entity(
    tableName = "tale_pages",
    foreignKeys = [
        ForeignKey(
            entity = TaleEntity::class,
            parentColumns = ["id"],
            childColumns = ["taleId"],
            onDelete = ForeignKey.CASCADE,
        )
    ],
    indices = [Index("taleId")],
)
data class TalePageEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val taleId: Long,
    val idx: Int,
    val text: String,
    val illustrationPrompt: String,
    val illustrationUrl: String?,
)

data class TaleWithPages(
    @Embedded val tale: TaleEntity,
    @Relation(parentColumn = "id", entityColumn = "taleId")
    val pages: List<TalePageEntity>,
)
