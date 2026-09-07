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
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.Path;
import retrofit2.http.Query;

/**
 * SalonApiService — Retrofit interface corresponding 1-to-1 with
 * the SlotSaloon Next.js backend API routes.
 */
public interface SalonApiService {

    @GET("api/salons/{slug}")
    Call<Salon> getSalonProfile(@Path("slug") String slug);

    @GET("api/branches")
    Call<List<Branch>> getBranches(@Query("salonId") String salonId);

    @GET("api/staff")
    Call<List<Staff>> getStaff(@Query("branchId") String branchId);

    @GET("api/services")
    Call<List<Service>> getServices(@Query("branchId") String branchId);

    @GET("api/slots")
    Call<List<TimeSlot>> getAvailableSlots(
            @Query("branchId") String branchId,
            @Query("serviceId") String serviceId,
            @Query("stylistId") String stylistId,
            @Query("date") String dateIso
    );

    @POST("api/bookings")
    Call<Booking> createBooking(@Body Booking booking);

    @POST("api/assistant/chat")
    Call<Map<String, String>> chatWithAssistant(@Body Map<String, String> request);

    @GET("api/health")
    Call<Map<String, Object>> getHealthStatus();
}
