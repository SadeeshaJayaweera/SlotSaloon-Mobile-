package com.slotsaloon.mobile.data.remote;

import com.slotsaloon.mobile.data.model.Booking;
import com.slotsaloon.mobile.data.model.Branch;
import com.slotsaloon.mobile.data.model.Salon;
import com.slotsaloon.mobile.data.model.Service;
import com.slotsaloon.mobile.data.model.Staff;
import com.slotsaloon.mobile.scheduling.model.TimeSlot;
import java.util.List;
import java.util.Map;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.PATCH;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Path;
import retrofit2.http.Query;

/**
 * SalonApiService — Retrofit interface matching 1-to-1 with
 * the SlotSaloon backend REST API (`backend/src/server.js`).
 */
public interface SalonApiService {

    // Health
    @GET("api/health")
    Call<Map<String, Object>> getHealthStatus();

    // Auth
    @POST("api/auth/login")
    Call<Map<String, Object>> login(@Body Map<String, String> credentials);

    @POST("api/auth/register")
    Call<Map<String, Object>> register(@Body Map<String, Object> payload);

    // Salons & Branches
    @GET("api/salons/{slug}")
    Call<Salon> getSalonProfile(@Path("slug") String slug);

    @PUT("api/salons/{slug}")
    Call<Salon> updateSalonProfile(@Path("slug") String slug, @Body Salon salon);

    @GET("api/branches")
    Call<List<Branch>> getBranches(@Query("salonId") String salonId);

    @POST("api/branches")
    Call<Branch> createBranch(@Body Branch branch);

    // Staff
    @GET("api/staff")
    Call<List<Staff>> getStaff(@Query("branchId") String branchId);

    @POST("api/staff")
    Call<Staff> createStaff(@Body Staff staff);

    @PUT("api/staff/{id}")
    Call<Staff> updateStaff(@Path("id") String id, @Body Staff staff);

    @DELETE("api/staff/{id}")
    Call<Map<String, Object>> deleteStaff(@Path("id") String id);

    // Services
    @GET("api/services")
    Call<List<Service>> getServices(@Query("branchId") String branchId);

    @POST("api/services")
    Call<Service> createService(@Body Service service);

    @PUT("api/services/{id}")
    Call<Service> updateService(@Path("id") String id, @Body Service service);

    @DELETE("api/services/{id}")
    Call<Map<String, Object>> deleteService(@Path("id") String id);

    // Slots & Bookings
    @GET("api/slots")
    Call<List<TimeSlot>> getAvailableSlots(
            @Query("branchId") String branchId,
            @Query("serviceId") String serviceId,
            @Query("stylistId") String stylistId,
            @Query("date") String dateIso
    );

    @GET("api/bookings")
    Call<List<Booking>> getBookings(@Query("branchId") String branchId);

    @POST("api/bookings")
    Call<Booking> createBooking(@Body Booking booking);

    @PATCH("api/bookings/{id}/status")
    Call<Booking> updateBookingStatus(@Path("id") String id, @Body Map<String, String> statusBody);

    @DELETE("api/bookings/{id}")
    Call<Map<String, Object>> deleteBooking(@Path("id") String id);

    // Ledger, Triage, Audit & AI
    @GET("api/ledger")
    Call<Map<String, Object>> getLedger();

    @POST("api/triage")
    Call<Map<String, Object>> submitTriage(@Body Map<String, Object> triagePayload);

    @GET("api/audit")
    Call<Map<String, Object>> getAuditLog();

    @POST("api/assistant/chat")
    Call<Map<String, String>> chatWithAssistant(@Body Map<String, String> request);
}
