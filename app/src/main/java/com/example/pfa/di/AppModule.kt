
package com.example.pfa.di

import com.example.pfa.data.repository.AuthRepository
import com.example.pfa.data.repository.MemeRepository
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

object AppModule {

    fun provideFirebaseAuth(): FirebaseAuth {
        return FirebaseAuth.getInstance()
    }

    fun provideFirebaseFirestore(): FirebaseFirestore {
        return FirebaseFirestore.getInstance()
    }

    fun provideMemeRepository(): MemeRepository {
        return MemeRepository(provideFirebaseAuth(), provideFirebaseFirestore())
    }

    fun provideAuthRepository(): AuthRepository {
        return AuthRepository(
            provideFirebaseAuth(),
            provideFirebaseFirestore()
        )
    }
}
