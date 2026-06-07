package com.example.myapplication

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.test.core.app.ApplicationProvider
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class AuthRepositoryImplTest {

    private lateinit var context: Context
    private lateinit var repo: AuthRepositoryImpl

    @Before
    fun setup() {
        context = ApplicationProvider.getApplicationContext()
        clearDataStore(context)
        repo = AuthRepositoryImpl(context)
    }

    @After
    fun tearDown() {
        clearDataStore(context)
    }

    @Test
    fun `login with valid credentials returns success`() = runTest {
        val pass = SecureString.fromString("pass")
        val result = repo.login("user", pass)

        assertTrue(result.isSuccess)
        assertEquals(true, result.getOrNull())
    }

    @Test
    fun `login with invalid username returns failure`() = runTest {
        val pass = SecureString.fromString("pass")
        val result = repo.login("wrong", pass)

        assertTrue(result.isFailure)
        assertEquals("Invalid credentials", result.exceptionOrNull()?.message)
    }

    @Test
    fun `login with invalid password returns failure`() = runTest {
        val pass = SecureString.fromString("wrong")
        val result = repo.login("user", pass)

        assertTrue(result.isFailure)
        assertEquals("Invalid credentials", result.exceptionOrNull()?.message)
    }

    @Test
    fun `saveRememberMe persists credentials to DataStore`() = runTest {
        val secret = SecureString.fromString("secret")
        repo.saveRememberMe("alice", secret)

        val repo2 = AuthRepositoryImpl(context)
        val creds = repo2.getRememberedCredentials()

        assertNotNull(creds)
        assertEquals("alice", creds!!.first)
        assertTrue(creds.second.contentEquals("secret"))
        
        creds.second.clear()
    }

    @Test
    fun `getRememberedCredentials returns null when nothing saved`() = runTest {
        val creds = repo.getRememberedCredentials()
        assertNull(creds)
    }

    private fun clearDataStore(context: Context) = runBlocking {
        context.dataStore.edit { it.clear() }
    }
}
