package com.example.collegeevents.network;

import com.example.collegeevents.models.Event;
import com.example.collegeevents.models.EventRegistration;
import com.example.collegeevents.models.User;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Path;
import retrofit2.http.Query;

public interface ApiInterface {

    // ----------------- USER APIs -----------------
    @POST("api/users/register")
    Call<User> registerUser(@Body User user);

    // Login user; backend returns User object on success
    @POST("api/users/login")
    Call<User> loginUser(@Body User user);


    // ----------------- EVENT APIs -----------------

    // Fetch all events
    @GET("api/events/all")
    Call<List<Event>> getAllEvents();

    // Add a new event (admin)
    @POST("api/events/add")
    Call<Event> addEvent(@Body Event event);

    // ----------------- EVENT REGISTRATION APIs -----------------

    @POST("api/registrations/register")
    Call<EventRegistration> registerForEvent(@Query("studentId") Long studentId,
                                             @Query("eventId") Long eventId);

    @GET("api/registrations/all")
    Call<List<EventRegistration>> getAllRegistrations();

    @GET("api/registrations/student/{studentId}")
    Call<List<Event>> getRegisteredEvents(@Path("studentId") Long studentId);

    @GET("api/registrations/check")
    Call<Boolean> hasRegistered(@Query("studentId") Long studentId,
                                @Query("eventId") Long eventId);


    @DELETE("api/registrations/cancel")
    Call<Void> cancelRegistration(@Query("studentId") Long studentId, @Query("eventId") Long eventId);

    @PUT("api/users/update/{id}")
    Call<User> updateUserProfile(@Path("id") Long id, @Body User updatedUser);

    @GET("api/users/{id}")
    Call<User> getUserById(@Path("id") Long id);

}
