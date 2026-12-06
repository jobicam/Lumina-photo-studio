package com.example.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.model.ProjectRecipe
import com.example.model.SavedProject
import com.example.processing.BitmapProcessor
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.io.BufferedOutputStream
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

@Entity(tableName = "projects")
data class ProjectEntity(
    @PrimaryKey val id: String,
    val title: String,
    val createdAtMillis: Long,
    val updatedAtMillis: Long,
    val sourceName: String,
    val width: Int,
    val height: Int,
    val originalPath: String,
    val workingPath: String,
    val thumbnailPath: String,
    val activeLookLabel: String,
    val isAutoDraft: Boolean,
    val recipeJson: String
)

@Dao
interface ProjectDao {
    @Query("SELECT * FROM projects ORDER BY isAutoDraft DESC, updatedAtMillis DESC")
    fun getAllProjects(): Flow<List<ProjectEntity>>

    @Query("SELECT * FROM projects WHERE id = :id LIMIT 1")
    suspend fun getProjectById(id: String): ProjectEntity?

    @Query("SELECT * FROM projects WHERE isAutoDraft = 1 ORDER BY updatedAtMillis DESC LIMIT 1")
    suspend fun getLatestAutoDraft(): ProjectEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProject(entity: ProjectEntity)

    @Query("UPDATE projects SET title = :title, isAutoDraft = 0, updatedAtMillis = :updatedAtMillis WHERE id = :id")
    suspend fun renameProject(id: String, title: String, updatedAtMillis: Long)

    @Query("DELETE FROM projects WHERE id = :id")
    suspend fun deleteProjectById(id: String)
}

@Database(entities = [ProjectEntity::class], version = 1, exportSchema = false)
abstract class StudioDatabase : RoomDatabase() {
    abstract fun projectDao(): ProjectDao

    companion object {
        @Volatile
        private var INSTANCE: StudioDatabase? = null

        fun getInstance(context: Context): StudioDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    StudioDatabase::class.java,
                    "lumina_studio.db"
                )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}

class ProjectRepository(
    context: Context,
    private val dao: ProjectDao = StudioDatabase.getInstance(context).projectDao()
) {
    private val appContext = context.applicationContext
    private val projectsRootDir = File(appContext.filesDir, "projects").apply { mkdirs() }

    private val moshi: Moshi by lazy {
        Moshi.Builder()
            .addLast(KotlinJsonAdapterFactory())
            .build()
    }

    private val recipeAdapter by lazy {
        moshi.adapter(ProjectRecipe::class.java)
    }

    val projectsFlow: Flow<List<SavedProject>> = dao.getAllProjects().map { list ->
        list.map { it.toSavedProject() }
    }

    suspend fun saveProject(
        projectId: String? = null,
        title: String,
        sourceName: String,
        originalBitmap: Bitmap,
        workingBitmap: Bitmap,
        thumbnailBitmap: Bitmap,
        activeLookLabel: String,
        isAutoDraft: Boolean,
        recipe: ProjectRecipe
    ): SavedProject = withContext(Dispatchers.IO) {
        val now = System.currentTimeMillis()
        val id = projectId ?: if (isAutoDraft) AUTO_DRAFT_ID else "proj_${UUID.randomUUID().toString().take(12)}"
        val existing = dao.getProjectById(id)
        val projectDir = File(projectsRootDir, id).apply { mkdirs() }

        val origFile = File(projectDir, "original.jpg")
        val workFile = File(projectDir, "working.png")
        val thumbFile = File(projectDir, "thumb.jpg")

        writeBitmapToFile(originalBitmap, origFile, Bitmap.CompressFormat.JPEG, 94)
        // Store working bitmap losslessly only if retouch strokes modified it; otherwise share JPEG path or write PNG
        if (recipe.hasRetouchEdits || recipe.hasGeometryEdits) {
            writeBitmapToFile(workingBitmap, workFile, Bitmap.CompressFormat.PNG, 100)
        } else {
            writeBitmapToFile(workingBitmap, workFile, Bitmap.CompressFormat.JPEG, 94)
        }

        val thumbScaled = BitmapProcessor.downscaleIfNeeded(thumbnailBitmap, 360)
        try {
            writeBitmapToFile(thumbScaled, thumbFile, Bitmap.CompressFormat.JPEG, 85)
        } finally {
            if (thumbScaled !== thumbnailBitmap && !thumbScaled.isRecycled) {
                thumbScaled.recycle()
            }
        }

        val entity = ProjectEntity(
            id = id,
            title = title.trim().ifBlank { if (isAutoDraft) "Auto Draft" else "Lumina Project" },
            createdAtMillis = existing?.createdAtMillis ?: now,
            updatedAtMillis = now,
            sourceName = sourceName,
            width = workingBitmap.width,
            height = workingBitmap.height,
            originalPath = origFile.absolutePath,
            workingPath = workFile.absolutePath,
            thumbnailPath = thumbFile.absolutePath,
            activeLookLabel = activeLookLabel,
            isAutoDraft = isAutoDraft,
            recipeJson = recipeAdapter.toJson(recipe)
        )
        dao.upsertProject(entity)
        entity.toSavedProject()
    }

    suspend fun getProjectById(id: String): SavedProject? = withContext(Dispatchers.IO) {
        dao.getProjectById(id)?.toSavedProject()
    }

    suspend fun loadProjectBitmaps(project: SavedProject): Pair<Bitmap, Bitmap>? = withContext(Dispatchers.IO) {
        val orig = decodeFileSafe(project.originalPath) ?: return@withContext null
        val work = decodeFileSafe(project.workingPath) ?: orig.copy(Bitmap.Config.ARGB_8888, true)
        orig to work
    }

    suspend fun renameProject(id: String, newTitle: String) = withContext(Dispatchers.IO) {
        val clean = newTitle.trim().take(48)
        if (clean.isNotEmpty()) {
            dao.renameProject(id, clean, System.currentTimeMillis())
        }
    }

    suspend fun duplicateProject(id: String, copyTitleSuffix: String = "Copy"): SavedProject? =
        withContext(Dispatchers.IO) {
            val source = dao.getProjectById(id) ?: return@withContext null
            val newId = "proj_${UUID.randomUUID().toString().take(12)}"
            val srcDir = File(projectsRootDir, source.id)
            val dstDir = File(projectsRootDir, newId).apply { mkdirs() }
            listOf("original.jpg", "working.png", "thumb.jpg").forEach { name ->
                val f = File(srcDir, name)
                if (f.exists()) {
                    f.copyTo(File(dstDir, name), overwrite = true)
                }
            }
            val now = System.currentTimeMillis()
            val copyEntity = source.copy(
                id = newId,
                title = "${source.title.take(36)} ($copyTitleSuffix)",
                createdAtMillis = now,
                updatedAtMillis = now,
                originalPath = File(dstDir, "original.jpg").absolutePath,
                workingPath = File(dstDir, "working.png").absolutePath,
                thumbnailPath = File(dstDir, "thumb.jpg").absolutePath,
                isAutoDraft = false
            )
            dao.upsertProject(copyEntity)
            copyEntity.toSavedProject()
        }

    suspend fun deleteProject(id: String) = withContext(Dispatchers.IO) {
        dao.deleteProjectById(id)
        val dir = File(projectsRootDir, id)
        if (dir.exists()) {
            runCatching { dir.deleteRecursively() }
        }
    }

    private fun writeBitmapToFile(
        bitmap: Bitmap,
        dest: File,
        format: Bitmap.CompressFormat,
        quality: Int
    ) {
        BufferedOutputStream(FileOutputStream(dest), 32 * 1024).use { out ->
            bitmap.compress(format, quality, out)
            out.flush()
        }
    }

    private fun decodeFileSafe(path: String): Bitmap? {
        val file = File(path)
        if (!file.exists()) return null
        val opts = BitmapFactory.Options().apply {
            inPreferredConfig = Bitmap.Config.ARGB_8888
            inMutable = true
        }
        return BitmapFactory.decodeFile(file.absolutePath, opts)
    }

    private fun ProjectEntity.toSavedProject(): SavedProject {
        val parsedRecipe = runCatching {
            recipeAdapter.fromJson(recipeJson)
        }.getOrNull() ?: ProjectRecipe()

        return SavedProject(
            id = id,
            title = title,
            createdAtMillis = createdAtMillis,
            updatedAtMillis = updatedAtMillis,
            sourceName = sourceName,
            width = width,
            height = height,
            originalPath = originalPath,
            workingPath = workingPath,
            thumbnailPath = thumbnailPath,
            activeLookLabel = activeLookLabel,
            isAutoDraft = isAutoDraft,
            recipe = parsedRecipe
        )
    }

    companion object {
        const val AUTO_DRAFT_ID = "auto_draft_active"
    }
}
