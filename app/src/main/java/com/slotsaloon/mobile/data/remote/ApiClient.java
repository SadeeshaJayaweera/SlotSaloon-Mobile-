package com.slotsaloon.mobile.data.remote;

import android.content.Context;
import com.slotsaloon.mobile.security.CertificatePinnerHelper;
import com.slotsaloon.mobile.security.auth.AuthTokenManager;
import java.util.concurrent.TimeUnit;
import okhttp3.Interceptor;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class ApiClient {
    public static final String DEFAULT_LOCAL_URL = "http://10.0.2.2:4000/";
    public static final String PRODUCTION_URL = "https://api.slotsaloon.com/";
    private static String sBaseUrl = PRODUCTION_URL;
    private static SalonApiService sApiService;

    public static synchronized void setBaseUrl(String baseUrl) {
        if (baseUrl != null && !baseUrl.trim().isEmpty()) {
            String normalized = baseUrl.endsWith("/") ? baseUrl : baseUrl + "/";
            if (!normalized.equals(sBaseUrl)) {
                sBaseUrl = normalized;
                sApiService = null;
            }
        }
    }

    public static synchronized String getBaseUrl() {
        return sBaseUrl;
    }

    public static synchronized SalonApiService getService(Context context) {
        if (sApiService == null) {
            Context appCtx = context.getApplicationContext();
            HttpLoggingInterceptor logging = new HttpLoggingInterceptor();
            logging.setLevel(HttpLoggingInterceptor.Level.BASIC);

            Interceptor authInterceptor = chain -> {
                Request original = chain.request();
                String token = new AuthTokenManager(appCtx).getAccessToken();

                Request.Builder builder = original.newBuilder()
                        .header("Accept", "application/json")
                        .header("X-Client-Platform", "SlotSaloon-Android-v3.0.0");

                if (token != null && !token.isEmpty()) {
                    builder.header("Authorization", "Bearer " + token);
                }

                return chain.proceed(builder.build());
            };

            OkHttpClient.Builder clientBuilder = new OkHttpClient.Builder()
                    .connectTimeout(10, TimeUnit.SECONDS)
                    .readTimeout(15, TimeUnit.SECONDS)
                    .addInterceptor(authInterceptor)
                    .addInterceptor(logging);

            if (sBaseUrl.startsWith("https://")) {
                clientBuilder.certificatePinner(CertificatePinnerHelper.createCertificatePinner());
            }

            Retrofit retrofit = new Retrofit.Builder()
                    .baseUrl(sBaseUrl)
                    .client(clientBuilder.build())
                    .addConverterFactory(GsonConverterFactory.create())
                    .build();

            sApiService = retrofit.create(SalonApiService.class);
        }
        return sApiService;
    }
}
