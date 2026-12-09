package com.example.roomdemo

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.launch

class ProductRepository(private val productDao: ProductDao) {

    // 1. Переменная для получения всех продуктов из базы (LiveData)
    val allProducts: LiveData<List<Product>> = productDao.getAllProducts()

    // 2. Переменная для хранения результатов поиска (должна быть объявлена ТОЛЬКО ОДИН РАЗ)
    val searchResults = MutableLiveData<List<Product>>()

    // 3. Скоуп для запуска корутин
    private val coroutineScope = CoroutineScope(Dispatchers.Main)

    // Метод для вставки (выполняется в фоновом потоке IO)
    fun insertProduct(newproduct: Product) {
        coroutineScope.launch(Dispatchers.IO) {
            productDao.insertProduct(newproduct)
        }
    }

    // Метод для удаления (выполняется в фоновом потоке IO)
    fun deleteProduct(name: String) {
        coroutineScope.launch(Dispatchers.IO) {
            productDao.deleteProduct(name)
        }
    }

    // Метод для поиска
    fun findProduct(name: String) {
        coroutineScope.launch(Dispatchers.Main) {
            // Ждем результат асинхронного поиска и записываем в LiveData
            searchResults.value = asyncFind(name).await()
        }
    }

    // Приватный метод, который делает запрос в БД в фоне и возвращает Deferred
    private fun asyncFind(name: String): Deferred<List<Product>> =
        coroutineScope.async(Dispatchers.IO) {
            productDao.findProduct(name)
        }
}