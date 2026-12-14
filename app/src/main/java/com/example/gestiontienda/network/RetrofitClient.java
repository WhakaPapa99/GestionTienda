package com.example.gestiontienda.network;

import android.content.Context;

import java.util.concurrent.TimeUnit;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public final class RetrofitClient {

    private static Retrofit retrofit;
    private static String currentBaseUrl = "";

    private RetrofitClient() {
    }

    public static synchronized ApiService getApiService(Context context) {
        SessionManager session = new SessionManager(context);
        String baseUrl = session.getBaseUrl();

        if (retrofit == null || !baseUrl.equals(currentBaseUrl)) {
            OkHttpClient client = new OkHttpClient.Builder()
                    .connectTimeout(10, TimeUnit.SECONDS)
                    .readTimeout(15, TimeUnit.SECONDS)
                    .writeTimeout(15, TimeUnit.SECONDS)
                    .addInterceptor(chain -> {
                        Request original = chain.request();
                        Request.Builder builder = original.newBuilder()
                                .header("Accept", "application/json")
                                .header("Accept-Language", session.getIdioma());

                        String token = session.getToken();
                        if (token != null && !token.isEmpty()) {
                            builder.header("Authorization", "Bearer " + token);
                        }
                        return chain.proceed(builder.build());
                    })
                    .build();

            retrofit = new Retrofit.Builder()
                    .baseUrl(baseUrl)
                    .client(client)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build();
            currentBaseUrl = baseUrl;
        }

        return retrofit.create(ApiService.class);
    }

    public static synchronized void reset() {
        retrofit = null;
        currentBaseUrl = "";
    }
}
