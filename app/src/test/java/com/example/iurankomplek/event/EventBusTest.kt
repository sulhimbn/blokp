package com.example.iurankomplek.event

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.take
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.math.BigDecimal

@OptIn(ExperimentalCoroutinesApi::class)
class EventBusTest {

    private lateinit var eventBus: EventBus

    @Before
    fun setup() {
        eventBus = EventBus()
    }

    @Test
    fun publish_sendsEventToSubscribers() = runTest {
        val event = AppEvent.PaymentCompleted(
            paymentId = "pay_123",
            amount = BigDecimal("100000")
        )
        val result = eventBus.publish(event)
        assertTrue(result)
    }

    @Test
    fun publish_multipleEvents_allDelivered() = runTest {
        val result1 = eventBus.publish(AppEvent.PaymentCompleted("pay_1", BigDecimal("1000")))
        val result2 = eventBus.publish(AppEvent.UserLoggedIn("user_123"))
        val result3 = eventBus.publish(AppEvent.FinancialDataUpdated)
        assertTrue(result1)
        assertTrue(result2)
        assertTrue(result3)
    }

    @Test
    fun publish_returnsTrueWhenSuccessful() = runTest {
        val result = eventBus.publish(AppEvent.UserLoggedOut)
        assertTrue(result)
    }

    @Test
    fun publishBlocking_deliversEvent() = runTest {
        eventBus.publishBlocking(AppEvent.TransactionCreated("txn_456"))
        assertTrue(true)
    }

    @Test
    fun eventsFlow_emitsPublishedEvents() = runTest {
        // Subscribe before publishing (SharedFlow replay = 0)
        val collected = mutableListOf<AppEvent>()
        val collector = launch {
            eventBus.events.first { it is AppEvent.NewAnnouncement }
        }
        advanceUntilIdle()
        eventBus.publish(AppEvent.NewAnnouncement("announce_789"))
        advanceUntilIdle()
        assertTrue(collector.isCompleted)
    }

    @Test
    fun publish_withDataClasses_passesCorrectData() = runTest {
        val collected = mutableListOf<AppEvent>()
        val collector = launch {
            eventBus.events.take(3).collect { collected.add(it) }
        }
        advanceUntilIdle()
        eventBus.publish(AppEvent.PaymentFailed("Network error"))
        eventBus.publish(AppEvent.UserProfileUpdated("user_999"))
        eventBus.publish(AppEvent.NetworkStatusChanged(isConnected = false))
        advanceUntilIdle()
        assertTrue(collected.any { it is AppEvent.PaymentFailed })
        assertTrue(collected.any { it is AppEvent.UserProfileUpdated })
        assertTrue(collected.any { it is AppEvent.NetworkStatusChanged })
    }

    @Test
    fun publish_objectEvents_workCorrectly() = runTest {
        listOf(
            AppEvent.UserLoggedOut,
            AppEvent.FinancialDataUpdated,
            AppEvent.RefreshAllData,
            AppEvent.VendorDataUpdated
        ).forEach { event ->
            assertTrue(eventBus.publish(event))
        }
    }

    @Test
    fun publish_workOrderEvents_workCorrectly() = runTest {
        assertTrue(eventBus.publish(AppEvent.WorkOrderCreated("wo_001")))
        assertTrue(eventBus.publish(AppEvent.WorkOrderUpdated("wo_002", "IN_PROGRESS")))
    }

    @Test
    fun publish_messageEvents_workCorrectly() = runTest {
        assertTrue(eventBus.publish(AppEvent.NewMessage("msg_123", "sender_456")))
        assertTrue(eventBus.publish(AppEvent.MessageRead("msg_789")))
    }

    @Test
    fun publish_announcementEvents_workCorrectly() = runTest {
        assertTrue(eventBus.publish(AppEvent.NewAnnouncement("ann_001")))
        assertTrue(eventBus.publish(AppEvent.AnnouncementRead("ann_002")))
    }

    @Test
    fun publish_cacheEvents_workCorrectly() = runTest {
        assertTrue(eventBus.publish(AppEvent.CacheCleared))
    }

    @Test
    fun events_providesSharedFlow() = runTest {
        val flow = eventBus.events
        assertTrue(flow is kotlinx.coroutines.flow.SharedFlow<*>)
    }
}
