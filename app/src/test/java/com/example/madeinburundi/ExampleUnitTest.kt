package com.example.madeinburundi

import android.app.Application
import android.content.Context
import io.ktor.utils.io.core.toByteArray
import io.ktor.utils.io.core.use
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.junit.Test
import com.example.madeinburundi.data.Company
import org.junit.Assert.*
import com.example.madeinburundi.R

/**
 * Example local unit test, which will execute on the development machine (host).
 *
 * See [testing documentation](http://d.android.com/tools/testing).
 */
class ExampleUnitTest {
	
	@Test
	fun showName() {
		println("We are Made In Burundi")
	}
}
