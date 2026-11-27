package com.example.jobfinder.data.remote

import com.example.jobfinder.data.SessionStore
import com.example.jobfinder.data.remote.dto.ErrorResponseDto
import com.example.jobfinder.data.remote.dto.ResumeDto
import com.example.jobfinder.data.remote.dto.ResumeRequestDto
import com.example.jobfinder.data.remote.dto.RegisterRequestDto
import com.example.jobfinder.data.remote.dto.UserDto
import com.example.jobfinder.data.remote.dto.VacancyDto
import com.example.jobfinder.data.remote.dto.VacancyRequestDto
import kotlinx.serialization.json.Json
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Response
import retrofit2.HttpException
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query
import java.io.IOException
import java.util.concurrent.TimeUnit

// описание REST API сервера (Retrofit)
interface JobApi {

    // вход
    @POST("api/register")
    suspend fun register(@Body request: RegisterRequestDto): UserDto

    @POST("api/login")
    suspend fun login(): UserDto

    @GET("api/profile")
    suspend fun profile(): UserDto

    // вакансии
    @GET("api/vacancies")
    suspend fun vacancies(
        @Query("query") query: String? = null,
        @Query("experience") experience: String? = null,
        @Query("schedule") schedule: String? = null,
        @Query("salaryFrom") salaryFrom: Int? = null
    ): List<VacancyDto>

    @GET("api/vacancies/{id}")
    suspend fun vacancy(@Path("id") id: Int): VacancyDto

    @GET("api/my/vacancies")
    suspend fun myVacancies(): List<VacancyDto>

    @POST("api/vacancies")
    suspend fun createVacancy(@Body request: VacancyRequestDto): VacancyDto

    @PUT("api/vacancies/{id}")
    suspend fun updateVacancy(@Path("id") id: Int, @Body request: VacancyRequestDto): VacancyDto

    @DELETE("api/vacancies/{id}")
    suspend fun deleteVacancy(@Path("id") id: Int): Response<Unit>

    // резюме
    @GET("api/resumes")
    suspend fun resumes(@Query("query") query: String? = null): List<ResumeDto>

    @GET("api/resumes/{id}")
    suspend fun resume(@Path("id") id: Int): ResumeDto

    @GET("api/my/resumes")
    suspend fun myResumes(): List<ResumeDto>

    @POST("api/resumes")
    suspend fun createResume(@Body request: ResumeRequestDto): ResumeDto

    @PUT("api/resumes/{id}")
    suspend fun updateResume(@Path("id") id: Int, @Body request: ResumeRequestDto): ResumeDto

    @DELETE("api/resumes/{id}")
    suspend fun deleteResume(@Path("id") id: Int): Response<Unit>
}

// достаём текст ошибки из json-ответа сервера
fun httpErrorMessage(code: Int, errorBody: String?): String {
    return try {
        errorBody?.let {
            Json { ignoreUnknownKeys = true }
                .decodeFromString<ErrorResponseDto>(it)
                .message
        } ?: "Ошибка сервера (код $code)"
    } catch (e: Exception) {
        "Ошибка сервера (код $code)"
    }
}

// ошибка сервера с понятным сообщением
class HttpError(val code: Int, val body: String?) :
    IOException(httpErrorMessage(code, body))

// сетевые ошибки переводим в понятные сообщения
fun Throwable.userMessage(): String = when (this) {
    is HttpError -> message ?: "Ошибка сервера (код $code)"
    is HttpException -> httpErrorMessage(
        code(),
        try {
            response()?.errorBody()?.string()
        } catch (e: Exception) {
            null
        }
    )
    is IOException -> "Сервер недоступен. Проверьте подключение к сети"
    else -> localizedMessage ?: "Неизвестная ошибка"
}

// вставляет логин и пароль в заголовок каждого запроса
class AuthInterceptor(private val session: SessionStore) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val builder = chain.request().newBuilder()
        val login = session.login
        val password = session.password
        if (!login.isNullOrEmpty() && !password.isNullOrEmpty()) {
            val credentials = okhttp3.Credentials.basic(login, password)
            builder.header("Authorization", credentials)
        }
        return chain.proceed(builder.build())
    }
}

// настройка Retrofit, 10.0.2.2 - сервер на хост-машине
object ApiClient {

    const val BASE_URL = "http://10.0.2.2:8080/"

    private val json = Json {
        ignoreUnknownKeys = true
        explicitNulls = false
        encodeDefaults = true
    }

    fun create(session: SessionStore): JobApi {
        val client = OkHttpClient.Builder()
            .addInterceptor(AuthInterceptor(session))
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(20, TimeUnit.SECONDS)
            .build()

        return Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(client)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
            .create(JobApi::class.java)
    }
}
