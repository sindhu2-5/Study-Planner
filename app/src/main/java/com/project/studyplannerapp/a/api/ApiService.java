package com.project.studyplannerapp.a.api;
import com.project.studyplannerapp.a.models.LoginResponse;
import com.project.studyplannerapp.a.models.Subject;
import java.util.List;
import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.http.*;
public interface ApiService {
    @FormUrlEncoded
    @POST("login.php")
    Call<LoginResponse> login(
            @Field("email") String email,
            @Field("password") String password
    );
    @FormUrlEncoded
    @POST("add_subject.php")
    Call<ResponseBody> addSubject(
            @Field("subject_name") String name,
            @Field("exam_date") String date,
            @Field("difficulty") String difficulty,
            @Field("user_id") String userId
    );
    @FormUrlEncoded
    @POST("register.php")
    Call<ResponseBody> register(
            @Field("name") String name,
            @Field("username") String username,
            @Field("email") String email,
            @Field("password") String password
    );

    @FormUrlEncoded
    @POST("get_subjects.php")
    Call<List<Subject>> getSubjects(@Field("user_id") String userId);
    @FormUrlEncoded
    @POST("delete_subject.php")
    Call<ResponseBody> deleteSubject(@Field("id") int id);
    @FormUrlEncoded
    @POST("update_subject.php")
    Call<ResponseBody> updateSubject(
            @Field("id") String id,
            @Field("name") String name,
            @Field("difficulty") String difficulty,
            @Field("date") String date
    );
    @FormUrlEncoded
    @POST("deleteExpiredSubjects.php")
    Call<ResponseBody>
    deleteExpiredSubjects(@Field("user_id") String userId);
}
