package com.shubxfocus.app.data

import com.shubxfocus.app.BuildConfig
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.createSupabaseClient
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Creates the Supabase client only when URL and anon key were provided at build time.
 * If not, [client] is null and the app keeps working in guest mode instead of crashing.
 */
@Singleton
class SupabaseProvider @Inject constructor() {
    val isConfigured: Boolean =
        BuildConfig.SUPABASE_URL.isNotBlank() && BuildConfig.SUPABASE_ANON_KEY.isNotBlank()

    val client: SupabaseClient? by lazy {
        if (!isConfigured) null
        else createSupabaseClient(BuildConfig.SUPABASE_URL, BuildConfig.SUPABASE_ANON_KEY) {
            install(Auth)
        }
    }
}
