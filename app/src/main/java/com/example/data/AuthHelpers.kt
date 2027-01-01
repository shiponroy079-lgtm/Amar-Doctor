package com.example.data

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.util.Log
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.MedicalServices
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.NoCredentialException
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.MintContainer
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.auth
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull

private const val AUTO_SIGN_IN_TIMEOUT_MS = 5000L

tailrec fun Context?.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

fun isFirebaseInitialized(context: Context): Boolean {
    val appContext = context.applicationContext
    if (appContext is com.example.NoakhaliHealthApp) {
        return appContext.ensureFirebaseInitialized(appContext)
    }
    return try {
        FirebaseApp.getApps(appContext).isNotEmpty() || FirebaseApp.initializeApp(appContext) != null
    } catch (_: Throwable) {
        false
    }
}

fun getFirebaseAuthResult(context: Context): Result<FirebaseAuth> {
    val appContext = context.applicationContext
    val ready = isFirebaseInitialized(appContext)
    if (!ready) {
        val reason = (appContext as? com.example.NoakhaliHealthApp)?.firebaseInitError
            ?: com.example.NoakhaliHealthApp.inspectFirebaseResources(appContext)
        return Result.failure(IllegalStateException(reason))
    }
    return try {
        Result.success(Firebase.auth)
    } catch (t: Throwable) {
        val msg = "FirebaseAuth চালু হয়নি (${t::class.java.simpleName}: ${t.localizedMessage ?: t.message})"
        Log.e("AuthHelper", msg, t)
        Result.failure(IllegalStateException(msg))
    }
}

fun safeFirebaseAuth(context: Context): FirebaseAuth? = getFirebaseAuthResult(context).getOrNull()

private fun resolveWebClientId(context: Context): String? {
    val resId = context.resources.getIdentifier("default_web_client_id", "string", context.packageName)
    if (resId == 0) return null
    return runCatching { context.getString(resId) }.getOrNull()?.takeIf { it.isNotBlank() }
}

private fun formatCredentialError(e: GetCredentialException): String {
    val msg = e.errorMessage?.toString()?.trim()
        ?.takeIf { it.isNotBlank() }
        ?: e.localizedMessage?.trim()
        ?.takeIf { it.isNotBlank() }
        ?: e.message?.trim()
        ?.takeIf { it.isNotBlank() }
        ?: e::class.java.simpleName
    return "কোড: ${e.type} — $msg"
}

suspend fun attemptAutoSignIn(context: Context): Boolean {
    val auth = safeFirebaseAuth(context) ?: return false
    if (runCatching { auth.currentUser }.getOrNull() != null) return true
    val activity = context.findActivity() ?: return false
    val serverClientId = resolveWebClientId(context)
    if (serverClientId.isNullOrBlank()) return false

    return try {
        withTimeoutOrNull(AUTO_SIGN_IN_TIMEOUT_MS) {
            val credentialManager = CredentialManager.create(context)
            val autoOption = GetGoogleIdOption.Builder()
                .setServerClientId(serverClientId)
                .setFilterByAuthorizedAccounts(true)
                .setAutoSelectEnabled(true)
                .build()
            val request = GetCredentialRequest.Builder()
                .addCredentialOption(autoOption)
                .build()

            val result = credentialManager.getCredential(activity, request)
            val credential = result.credential
            if (credential is CustomCredential &&
                credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
            ) {
                val googleIdToken = GoogleIdTokenCredential.createFrom(credential.data).idToken
                auth.signInWithCredential(
                    GoogleAuthProvider.getCredential(googleIdToken, null)
                ).await()
                true
            } else {
                false
            }
        } ?: false
    } catch (_: NoCredentialException) {
        false
    } catch (e: GetCredentialCancellationException) {
        Log.w("AuthHelper", "Auto sign-in cancelled/rejected: ${formatCredentialError(e)}")
        false
    } catch (e: CancellationException) {
        throw e
    } catch (t: Throwable) {
        Log.w("AuthHelper", "Auto sign-in skipped: ${t::class.java.simpleName} - ${t.message}")
        false
    }
}

suspend fun signInWithGoogleInteractive(context: Context): Result<String> {
    val authResult = getFirebaseAuthResult(context)
    val auth = authResult.getOrElse { err ->
        return Result.failure(err)
    }
    val activity = context.findActivity()
        ?: return Result.failure(IllegalStateException("অ্যাক্টিভিটি পাওয়া যায়নি"))
    val serverClientId = resolveWebClientId(context)
    if (serverClientId.isNullOrBlank()) {
        return Result.failure(
            IllegalStateException("Google Sign-In কনফিগারেশন পাওয়া যায়নি (default_web_client_id অনুপস্থিত)")
        )
    }

    return try {
        val credentialManager = CredentialManager.create(context)
        val signInOption = GetSignInWithGoogleOption.Builder(serverClientId).build()
        val request = GetCredentialRequest.Builder()
            .addCredentialOption(signInOption)
            .build()

        val result = credentialManager.getCredential(activity, request)
        val credential = result.credential
        if (credential is CustomCredential &&
            credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
        ) {
            val googleIdToken = GoogleIdTokenCredential.createFrom(credential.data).idToken
            val authResult = auth.signInWithCredential(
                GoogleAuthProvider.getCredential(googleIdToken, null)
            ).await()
            val uid = authResult.user?.uid
                ?: return Result.failure(IllegalStateException("ব্যবহারকারীর আইডি পাওয়া যায়নি"))
            Result.success(uid)
        } else {
            Result.failure(
                IllegalStateException("সঠিক Google ক্রেডেনশিয়াল পাওয়া যায়নি (type: ${credential.type})")
            )
        }
    } catch (e: GetCredentialCancellationException) {
        val detail = formatCredentialError(e)
        Log.e("AuthHelper", "Sign-in cancelled/rejected: $detail", e)
        Result.failure(IllegalStateException("Google সাইন ইন সম্পন্ন হয়নি ($detail)"))
    } catch (e: GetCredentialException) {
        val detail = formatCredentialError(e)
        Log.e("AuthHelper", "Credential error: $detail", e)
        Result.failure(IllegalStateException("Google সাইন ইন ব্যর্থ ($detail)"))
    } catch (e: FirebaseAuthException) {
        val msg = e.localizedMessage ?: e.message ?: "অজানা Firebase ত্রুটি"
        Log.e("AuthHelper", "FirebaseAuth error: code=${e.errorCode}, msg=$msg", e)
        Result.failure(IllegalStateException("Firebase লগইন ব্যর্থ (কোড: ${e.errorCode} — $msg)"))
    } catch (e: CancellationException) {
        throw e
    } catch (t: Throwable) {
        val msg = t.localizedMessage ?: t.message ?: "ইন্টারনেট সংযোগ পরীক্ষা করুন"
        Log.e("AuthHelper", "Auth error: ${t::class.java.simpleName} - $msg", t)
        Result.failure(IllegalStateException("লগইন ব্যর্থ (${t::class.java.simpleName}: $msg)"))
    }
}

suspend fun signOutUser(context: Context) {
    withContext(NonCancellable) {
        try {
            CredentialManager.create(context).clearCredentialState(ClearCredentialStateRequest())
        } catch (t: Throwable) {
            Log.w("AuthHelper", "clearCredentialState warning: ${t.message}")
        } finally {
            runCatching { safeFirebaseAuth(context)?.signOut() }
        }
    }
}

@Composable
fun GoogleSignInGateScreen(
    title: String,
    subtitle: String,
    isAdminMode: Boolean = false,
    isLoading: Boolean,
    errorMessage: String?,
    onSignInClick: () -> Unit,
    onBackClick: (() -> Unit)? = null,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(EmeraldDark, EmeraldPrimary, Color(0xFF119956))
                )
            )
            .statusBarsPadding()
            .padding(24.dp),
        contentAlignment = Alignment.Center,
    ) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 28.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .clip(CircleShape)
                        .background(MintContainer),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = if (isAdminMode) Icons.Rounded.AdminPanelSettings else Icons.Rounded.MedicalServices,
                        contentDescription = title,
                        tint = EmeraldPrimary,
                        modifier = Modifier.size(38.dp),
                    )
                }

                Spacer(Modifier.height(16.dp))

                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center,
                )

                Spacer(Modifier.height(8.dp))

                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )

                Spacer(Modifier.height(18.dp))

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MintContainer.copy(alpha = 0.65f),
                    border = BorderStroke(1.dp, EmeraldPrimary.copy(alpha = 0.25f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.VerifiedUser,
                            contentDescription = null,
                            tint = EmeraldPrimary,
                            modifier = Modifier.size(20.dp),
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = if (isAdminMode) {
                                "নিরাপদ অনলাইন ডেটাবেস অ্যাক্সেসের জন্য অ্যাডমিন Google অ্যাকাউন্ট দিয়ে সাইন ইন করুন"
                            } else {
                                "রিয়েল-টাইম সিরিয়াল বুকিং ও আপনার তথ্য সুরক্ষিত রাখতে Google দিয়ে সাইন ইন করুন"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = EmeraldDark,
                        )
                    }
                }

                if (!errorMessage.isNullOrBlank()) {
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = errorMessage,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                        textAlign = TextAlign.Center,
                    )
                }

                Spacer(Modifier.height(22.dp))

                Button(
                    onClick = onSignInClick,
                    enabled = !isLoading,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = EmeraldPrimary,
                        contentColor = Color.White,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("google_sign_in_button"),
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(
                            color = Color.White,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(22.dp),
                        )
                    } else {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AccountCircle,
                                contentDescription = null,
                                modifier = Modifier.size(22.dp),
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "Google দিয়ে সাইন ইন করুন",
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.titleSmall,
                            )
                        }
                    }
                }

                if (onBackClick != null) {
                    Spacer(Modifier.height(10.dp))
                    androidx.compose.material3.TextButton(
                        onClick = onBackClick,
                        modifier = Modifier.testTag("auth_back_button"),
                    ) {
                        Text("ফিরে যান", color = EmeraldPrimary)
                    }
                }
            }
        }
    }
}
