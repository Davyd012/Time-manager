package no.timnor.app.shared.data.backup

import kotlinx.serialization.Serializable
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlin.time.Clock
import no.timnor.app.shared.data.persistence.StoredProject
import no.timnor.app.shared.domain.project.MAX_HOURLY_RATE_ORE
import no.timnor.app.shared.data.persistence.StoredWork
import no.timnor.app.shared.data.persistence.SharedHoursBackupRecord
import no.timnor.app.core.repository.SharedWorkBaseline
import no.timnor.app.core.repository.SharedWorkIntent
import no.timnor.app.shared.features.shared_hours.domain.PlannorProjectSelection
import no.timnor.app.shared.features.shared_hours.domain.SharedTimeOutboxItem

const val TIMNOR_BACKUP_V2_VERSION = 2
const val TIMNOR_BACKUP_V3_VERSION = 3
private const val MAX_SHARED_HOURS_RECORDS = 400_000
private const val MAX_SHARED_HOURS_PAYLOAD_BYTES = 1_000_000
private val BACKUP_SHARED_HOURS_TYPES = setOf(
    "plannor_project",
    "shared_work_intent",
    "shared_work_baseline",
    "shared_time_outbox",
)

@Serializable
data class TimnorBackupV2(
    val format: String,
    val version: Int,
    val createdAt: String,
    val projects: List<TimnorBackupProject>,
    val works: List<TimnorBackupWork>,
    val sharedHoursRecords: List<SharedHoursBackupRecord> = emptyList(),
)

data class TimnorBackupImport(
    val projects: List<TimnorBackupProject>,
    val works: List<TimnorBackupWork>,
    val sharedHoursRecords: List<SharedHoursBackupRecord>,
    val createdAt: String,
    val version: Int,
)

private val backupV2Json = Json { ignoreUnknownKeys = false; isLenient = false }

fun encodeTimnorBackup(
    projects: List<StoredProject>,
    works: List<StoredWork>,
    sharedHoursRecords: List<SharedHoursBackupRecord>,
    createdAt: String = Clock.System.now().toString(),
): String = encodeTimnorBackupEnvelope(
    version = if (projects.any { it.weeklySchedule != null }) TIMNOR_BACKUP_V3_VERSION else TIMNOR_BACKUP_V2_VERSION,
    projects = projects,
    works = works,
    sharedHoursRecords = sharedHoursRecords,
    createdAt = createdAt,
)

fun encodeTimnorBackupV2(
    projects: List<StoredProject>,
    works: List<StoredWork>,
    sharedHoursRecords: List<SharedHoursBackupRecord>,
    createdAt: String = Clock.System.now().toString(),
): String {
    return encodeTimnorBackupEnvelope(TIMNOR_BACKUP_V2_VERSION, projects, works, sharedHoursRecords, createdAt)
}

private fun encodeTimnorBackupEnvelope(
    version: Int,
    projects: List<StoredProject>,
    works: List<StoredWork>,
    sharedHoursRecords: List<SharedHoursBackupRecord>,
    createdAt: String,
): String {
    val backup = TimnorBackupV2(
        format = TIMNOR_BACKUP_FORMAT,
        version = version,
        createdAt = createdAt,
        projects = projects.map {
            TimnorBackupProject(it.id, it.description, it.name, it.hourlyRateOre, it.weekendHourlyRateOre, it.weeklySchedule)
        },
        works = works.map { work ->
            TimnorBackupWork(
                id = work.id,
                description = work.description,
                date = no.timnor.app.shared.domain.time.utcLocalDateTimeFromEpochSeconds(work.dateEpochSeconds).toString(),
                project = work.project,
                task = work.task,
                time = work.time,
                appliedHourlyRateOre = work.appliedHourlyRateOre,
                enteredEndMinute = work.enteredEndMinute,
            )
        },
        sharedHoursRecords = sharedHoursRecords,
    )
    validateTimnorBackupEnvelope(backup)
    return backupV2Json.encodeToString(backup).also { encoded ->
        require(encoded.encodeToByteArray().size <= TIMNOR_BACKUP_MAX_BYTES)
    }
}

/** Reads supported backups, including version 3 with weekly project schedules. */
fun decodeTimnorBackup(contents: String): TimnorBackupImport {
    require(contents.encodeToByteArray().size <= TIMNOR_BACKUP_MAX_BYTES)
    val root = backupV2Json.parseToJsonElement(contents).jsonObject
    val version = root["version"]?.jsonPrimitive?.intOrNull
        ?: throw IllegalArgumentException("Missing backup version")
    if (version > TIMNOR_BACKUP_V3_VERSION) throw UnsupportedTimnorBackupVersionException(version)
    return when (version) {
        TIMNOR_BACKUP_VERSION -> decodeTimnorBackupV1(contents).let { backup ->
            TimnorBackupImport(backup.projects, backup.works, emptyList(), backup.createdAt, backup.version)
        }
        TIMNOR_BACKUP_V2_VERSION, TIMNOR_BACKUP_V3_VERSION -> {
            val backup = backupV2Json.decodeFromString<TimnorBackupV2>(contents).also(::validateTimnorBackupEnvelope)
            TimnorBackupImport(backup.projects, backup.works, backup.sharedHoursRecords, backup.createdAt, backup.version)
        }
        else -> throw IllegalArgumentException("Unsupported backup version")
    }
}

fun TimnorBackupImport.toStoredProjects(): List<StoredProject> =
    projects.map { StoredProject(it.description, it.name, it.id, it.hourlyRateOre, it.weekendHourlyRateOre, it.weeklySchedule) }

fun TimnorBackupImport.toStoredWorks(): List<StoredWork> = works.map { backupWork ->
    val date = kotlinx.datetime.LocalDateTime.parse(backupWork.date)
    StoredWork(
        description = backupWork.description,
        dateEpochSeconds = no.timnor.app.shared.domain.time.utcEpochSecondsFromLocalDateTime(date),
        project = backupWork.project,
        task = backupWork.task,
        time = backupWork.time,
        id = backupWork.id,
        appliedHourlyRateOre = backupWork.appliedHourlyRateOre,
        enteredEndMinute = backupWork.enteredEndMinute,
    )
}

private fun validateTimnorBackupEnvelope(value: TimnorBackupV2) {
    require(value.format == TIMNOR_BACKUP_FORMAT)
    if (value.version == TIMNOR_BACKUP_V2_VERSION) require(value.projects.all { it.weeklySchedule == null })
    require(value.projects.size <= 100_000 && value.works.size <= 100_000)
    require(value.projects.map(TimnorBackupProject::id).toSet().size == value.projects.size)
    require(value.projects.all { it.hourlyRateOre == null || it.hourlyRateOre in 0..MAX_HOURLY_RATE_ORE })
    require(value.projects.all { it.weekendHourlyRateOre == null || it.weekendHourlyRateOre in 0..MAX_HOURLY_RATE_ORE })
    require(value.works.map(TimnorBackupWork::id).toSet().size == value.works.size)
    require(value.sharedHoursRecords.size <= MAX_SHARED_HOURS_RECORDS)
    require(value.sharedHoursRecords.map { Triple(it.accountId, it.type, it.key) }.toSet().size == value.sharedHoursRecords.size)
    value.works.forEach {
        kotlinx.datetime.LocalDateTime.parse(it.date)
        require(it.appliedHourlyRateOre == null || it.appliedHourlyRateOre in 0..MAX_HOURLY_RATE_ORE)
        require(it.enteredEndMinute == null || it.enteredEndMinute in 0 until 24 * 60)
    }
    kotlin.time.Instant.parse(value.createdAt)
    value.sharedHoursRecords.forEach { record ->
        require(record.accountId > 0 && record.type in BACKUP_SHARED_HOURS_TYPES && record.key.isNotBlank())
        require(record.payloadJson.encodeToByteArray().size <= MAX_SHARED_HOURS_PAYLOAD_BYTES)
        validateSharedRecord(record)
    }
}

private fun validateSharedRecord(record: SharedHoursBackupRecord) {
    when (record.type) {
        "plannor_project" -> {
            val value = backupV2Json.decodeFromString(PlannorProjectSelection.serializer(), record.payloadJson)
            require(value.accountId == record.accountId && value.projectId.toString() == record.key)
        }
        "shared_work_intent" -> {
            val value = backupV2Json.decodeFromString(SharedWorkIntent.serializer(), record.payloadJson)
            require(value.accountId == record.accountId)
            require(record.key == value.localWorkId.toString() || record.key == "detached:${value.sourceId}")
        }
        "shared_work_baseline" -> {
            backupV2Json.decodeFromString(SharedWorkBaseline.serializer(), record.payloadJson)
            require(record.key.toIntOrNull() != null || record.key.startsWith("detached:"))
        }
        "shared_time_outbox" -> {
            val value = backupV2Json.decodeFromString(SharedTimeOutboxItem.serializer(), record.payloadJson)
            val commandKey = value.atomicIdempotencyKey ?: value.allocationIdempotencyKey ?:
                value.entryIdempotencyKey ?: value.allocationId ?: value.entryId.orEmpty()
            require(value.accountId == record.accountId && commandKey == record.key)
        }
    }
}
