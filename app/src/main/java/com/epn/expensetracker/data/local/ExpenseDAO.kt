package com.epn.expensetracker.data.local
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update

import kotlinx.coroutines.flow.Flow

@Dao
interface ExpenseDao {
    @Query(value = "SELECT * FROM gastos ORDER BY fecha DESC")
    fun obtenerTodos(): Flow<List<ExpenseEntity>>

    @Query(value = "SELECT SUM(monto) FROM gastos WHERE categoria = :categoria")
    fun totalPorCategoria(categoria: String): Flow<Double?>

    @Query(value = "SELECT SUM(monto) FROM gastos")
    fun totalGeneral():Flow<Double?>

    @Insert
    suspend fun insertar(gastos: ExpenseEntity)

    @Update
    suspend fun actualizar(gastos: ExpenseEntity)

    @Delete
    suspend fun eliminar(gastos: ExpenseEntity)
}