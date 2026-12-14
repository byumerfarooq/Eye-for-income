package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.IncomeStreamEntry
import com.example.data.WealthAssetItem
import com.example.data.XpendJsonCodec
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @Test
    fun `read string from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("xpend", appName)
    }

    @Test
    fun `json codec round trips income streams and wealth assets`() {
        val streams = listOf(
            IncomeStreamEntry(type = "Salary", label = "Employer", monthlyAmount = 180000.0),
            IncomeStreamEntry(type = "Freelancing", label = "Upwork", monthlyAmount = 45000.0)
        )
        val decodedStreams = XpendJsonCodec.decodeIncomeStreams(XpendJsonCodec.encodeIncomeStreams(streams))
        assertEquals(2, decodedStreams.size)
        assertEquals("Employer", decodedStreams[0].label)
        assertEquals(45000.0, decodedStreams[1].monthlyAmount, 0.01)

        val assets = listOf(
            WealthAssetItem(id = "a1", name = "PSX Portfolio", category = "Stocks", valuePkr = 250000.0),
            WealthAssetItem(id = "a2", name = "ETH Wallet", category = "Crypto", valuePkr = 75000.0)
        )
        val decodedAssets = XpendJsonCodec.decodeWealthAssets(XpendJsonCodec.encodeWealthAssets(assets))
        assertEquals(2, decodedAssets.size)
        assertEquals("PSX Portfolio", decodedAssets[0].name)
        assertEquals(75000.0, decodedAssets[1].valuePkr, 0.01)
    }
}
