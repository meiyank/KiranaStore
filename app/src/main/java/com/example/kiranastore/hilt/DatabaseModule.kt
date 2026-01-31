package com.example.kiranastore.hilt

import android.content.Context
import androidx.room.Room
import com.example.kiranastore.data.database.KiranaDatabase
import com.example.kiranastore.data.database.dao.ProductDao
import com.example.kiranastore.data.database.dao.SaleDao
import com.example.kiranastore.data.repositories.ProductRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    const val DB_NAME = "kirana_store_db"

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): KiranaDatabase {
        return Room.databaseBuilder(
            context,
            KiranaDatabase::class.java,
            DB_NAME
        ).fallbackToDestructiveMigration().build()
    }

    @Provides
    fun provideProductDao(db: KiranaDatabase): ProductDao = db.productDao()

    @Provides
    fun provideSaleDao(db: KiranaDatabase): SaleDao = db.saleDao()

    @Provides
    @Singleton
    fun provideProductRepository(
        @ApplicationContext context: Context,
        dao: ProductDao
    ): ProductRepository = ProductRepository(dao, context)
}
