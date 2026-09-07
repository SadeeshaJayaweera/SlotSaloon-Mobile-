package com.slotsaloon.mobile.data.remote;

import android.content.Context;
import com.slotsaloon.mobile.security.CertificatePinnerHelper;
import com.slotsaloon.mobile.security.auth.AuthTokenManager;
import java.util.concurrent.TimeUnit;
import okhttp3.Interceptor;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class ApiClient {
    public static final String BASE_URL = "https://api.slotsaloon.com/";
    private static SalonApiService sApiService;

    public static synchronized SalonApiService getService(Context context) {
        if (sApiService == null) {
            HttpLoggingInterceptor logging = new HttpLoggingInterceptor();
            logging.setLevel(HttpLoggingInterceptor.Level.BODY);

            Interceptor authInterceptor = chain -> {
                Request original = chain.request();
                String token = new AuthTokenManager(context).getAccessToken();

                Request.Builder builder = original.newBuilder()
                        .header("Accept", "application/json")
                        .header("X-Client-Platform", "SlotSaloon-Android-v3.0.0");

                if (token != null && !token.isEmpty()) {
                    builder.header("Authorization", "Bearer " + token);
                }

                return chain.proceed(builder.build());
            };

            OkHttpClient client = new OkHttpClient.Builder()
                    .connectTimeout(15, TimeUnit.SECONDS)
                    .readTimeout(20, TimeUnit.SECONDS)
                    .certificatePinner(CertificatePinnerHelper.createCertificatePinner())
                    .addInterceptor(authInterceptor)
                    .addInterceptor(logging)
                    .build();

            Retrofit retrofit = new Retrofit.Builder()
                    .baseUrl(BASE_URL)
                    .client(client)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build();

            sApiService = retrofit.create(SalonApiService.class);
        }
        return sApiService;
    }
}
