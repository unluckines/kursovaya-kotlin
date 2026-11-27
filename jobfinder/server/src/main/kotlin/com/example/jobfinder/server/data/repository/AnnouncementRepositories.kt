package com.example.jobfinder.server.data.repository

import com.example.jobfinder.server.db.DatabaseFactory
import com.example.jobfinder.server.db.table.ResumesTable
import com.example.jobfinder.server.db.table.UsersTable
import com.example.jobfinder.server.db.table.VacanciesTable
import com.example.jobfinder.server.domain.model.Experience
import com.example.jobfinder.server.domain.model.PublicationStatus
import com.example.jobfinder.server.domain.model.Resume
import com.example.jobfinder.server.domain.model.Schedule
import com.example.jobfinder.server.domain.model.Vacancy
import com.example.jobfinder.server.domain.repository.ResumeRepository
import com.example.jobfinder.server.domain.repository.VacancyRepository
import org.jetbrains.exposed.sql.Database
import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq
import org.jetbrains.exposed.sql.and
import org.jetbrains.exposed.sql.deleteWhere
import org.jetbrains.exposed.sql.insert
import org.jetbrains.exposed.sql.selectAll
import org.jetbrains.exposed.sql.transactions.transaction
import org.jetbrains.exposed.sql.update

// репозитории вакансий и резюме на sqlite (Exposed)
class VacancyRepositoryImpl(private val database: Database) : VacancyRepository {

    override fun create(vacancy: Vacancy): Vacancy = transaction(database) {
        val inserted = VacanciesTable.insert { row ->
            row.from(vacancy)
        }
        vacancy.copy(id = inserted[VacanciesTable.id])
    }

    override fun update(vacancy: Vacancy): Boolean = transaction(database) {
        VacanciesTable.update({ VacanciesTable.id eq vacancy.id }) { row ->
            row.from(vacancy)
        } > 0
    }

    override fun delete(id: Int, userId: Int): Boolean = transaction(database) {
        VacanciesTable.deleteWhere {
            (VacanciesTable.id eq id) and (VacanciesTable.userId eq userId)
        } > 0
    }

    override fun findById(id: Int): Vacancy? = transaction(database) {
        (VacanciesTable innerJoin UsersTable)
            .selectAll()
            .where { VacanciesTable.id eq id }
            .firstOrNull()
            ?.toVacancy()
    }

    override fun findPublished(): List<Vacancy> = transaction(database) {
        (VacanciesTable innerJoin UsersTable)
            .selectAll()
            .where { VacanciesTable.status eq PublicationStatus.PUBLISHED.name }
            .orderBy(VacanciesTable.id, org.jetbrains.exposed.sql.SortOrder.DESC)
            .map { it.toVacancy() }
    }

    override fun findByUser(userId: Int): List<Vacancy> = transaction(database) {
        (VacanciesTable innerJoin UsersTable)
            .selectAll()
            .where { VacanciesTable.userId eq userId }
            .orderBy(VacanciesTable.id, org.jetbrains.exposed.sql.SortOrder.DESC)
            .map { it.toVacancy() }
    }

    private fun org.jetbrains.exposed.sql.ResultRow.toVacancy() = Vacancy(
        id = this[VacanciesTable.id],
        userId = this[VacanciesTable.userId],
        authorName = this[UsersTable.username],
        title = this[VacanciesTable.title],
        company = this[VacanciesTable.company],
        city = this[VacanciesTable.city],
        salaryMin = this[VacanciesTable.salaryMin],
        salaryMax = this[VacanciesTable.salaryMax],
        experience = Experience.fromName(this[VacanciesTable.experience]) ?: Experience.NO_EXPERIENCE,
        schedule = Schedule.fromName(this[VacanciesTable.schedule]) ?: Schedule.FULL_DAY,
        description = this[VacanciesTable.description],
        status = PublicationStatus.fromName(this[VacanciesTable.status]) ?: PublicationStatus.DRAFT,
        createdAt = this[VacanciesTable.createdAt],
        updatedAt = this[VacanciesTable.updatedAt]
    )

    private fun org.jetbrains.exposed.sql.statements.InsertStatement<Number>.from(vacancy: Vacancy) {
        this[VacanciesTable.userId] = vacancy.userId
        this[VacanciesTable.title] = vacancy.title
        this[VacanciesTable.company] = vacancy.company
        this[VacanciesTable.city] = vacancy.city
        this[VacanciesTable.salaryMin] = vacancy.salaryMin
        this[VacanciesTable.salaryMax] = vacancy.salaryMax
        this[VacanciesTable.experience] = vacancy.experience.name
        this[VacanciesTable.schedule] = vacancy.schedule.name
        this[VacanciesTable.description] = vacancy.description
        this[VacanciesTable.status] = vacancy.status.name
        this[VacanciesTable.createdAt] = vacancy.createdAt
        this[VacanciesTable.updatedAt] = vacancy.updatedAt
    }

    private fun org.jetbrains.exposed.sql.statements.UpdateStatement.from(vacancy: Vacancy) {
        this[VacanciesTable.title] = vacancy.title
        this[VacanciesTable.company] = vacancy.company
        this[VacanciesTable.city] = vacancy.city
        this[VacanciesTable.salaryMin] = vacancy.salaryMin
        this[VacanciesTable.salaryMax] = vacancy.salaryMax
        this[VacanciesTable.experience] = vacancy.experience.name
        this[VacanciesTable.schedule] = vacancy.schedule.name
        this[VacanciesTable.description] = vacancy.description
        this[VacanciesTable.status] = vacancy.status.name
        this[VacanciesTable.updatedAt] = DatabaseFactory.now()
    }
}

class ResumeRepositoryImpl(private val database: Database) : ResumeRepository {

    override fun create(resume: Resume): Resume = transaction(database) {
        val inserted = ResumesTable.insert { row ->
            row.from(resume)
        }
        resume.copy(id = inserted[ResumesTable.id])
    }

    override fun update(resume: Resume): Boolean = transaction(database) {
        ResumesTable.update({ ResumesTable.id eq resume.id }) { row ->
            row.from(resume)
        } > 0
    }

    override fun delete(id: Int, userId: Int): Boolean = transaction(database) {
        ResumesTable.deleteWhere {
            (ResumesTable.id eq id) and (ResumesTable.userId eq userId)
        } > 0
    }

    override fun findById(id: Int): Resume? = transaction(database) {
        (ResumesTable innerJoin UsersTable)
            .selectAll()
            .where { ResumesTable.id eq id }
            .firstOrNull()
            ?.toResume()
    }

    override fun findPublished(): List<Resume> = transaction(database) {
        (ResumesTable innerJoin UsersTable)
            .selectAll()
            .where { ResumesTable.status eq PublicationStatus.PUBLISHED.name }
            .orderBy(ResumesTable.id, org.jetbrains.exposed.sql.SortOrder.DESC)
            .map { it.toResume() }
    }

    override fun findByUser(userId: Int): List<Resume> = transaction(database) {
        (ResumesTable innerJoin UsersTable)
            .selectAll()
            .where { ResumesTable.userId eq userId }
            .orderBy(ResumesTable.id, org.jetbrains.exposed.sql.SortOrder.DESC)
            .map { it.toResume() }
    }

    private fun org.jetbrains.exposed.sql.ResultRow.toResume() = Resume(
        id = this[ResumesTable.id],
        userId = this[ResumesTable.userId],
        authorName = this[UsersTable.username],
        title = this[ResumesTable.title],
        fullName = this[ResumesTable.fullName],
        city = this[ResumesTable.city],
        salaryDesired = this[ResumesTable.salaryDesired],
        experienceYears = this[ResumesTable.experienceYears],
        skills = this[ResumesTable.skills],
        about = this[ResumesTable.about],
        description = this[ResumesTable.description],
        status = PublicationStatus.fromName(this[ResumesTable.status]) ?: PublicationStatus.DRAFT,
        createdAt = this[ResumesTable.createdAt],
        updatedAt = this[ResumesTable.updatedAt]
    )

    private fun org.jetbrains.exposed.sql.statements.InsertStatement<Number>.from(resume: Resume) {
        this[ResumesTable.userId] = resume.userId
        this[ResumesTable.title] = resume.title
        this[ResumesTable.fullName] = resume.fullName
        this[ResumesTable.city] = resume.city
        this[ResumesTable.salaryDesired] = resume.salaryDesired
        this[ResumesTable.experienceYears] = resume.experienceYears
        this[ResumesTable.skills] = resume.skills
        this[ResumesTable.about] = resume.about
        this[ResumesTable.description] = resume.description
        this[ResumesTable.status] = resume.status.name
        this[ResumesTable.createdAt] = resume.createdAt
        this[ResumesTable.updatedAt] = resume.updatedAt
    }

    private fun org.jetbrains.exposed.sql.statements.UpdateStatement.from(resume: Resume) {
        this[ResumesTable.title] = resume.title
        this[ResumesTable.fullName] = resume.fullName
        this[ResumesTable.city] = resume.city
        this[ResumesTable.salaryDesired] = resume.salaryDesired
        this[ResumesTable.experienceYears] = resume.experienceYears
        this[ResumesTable.skills] = resume.skills
        this[ResumesTable.about] = resume.about
        this[ResumesTable.description] = resume.description
        this[ResumesTable.status] = resume.status.name
        this[ResumesTable.updatedAt] = DatabaseFactory.now()
    }
}
