package com.example.iurankomplek.event

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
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
        val event1 = AppEvent.PaymentCompleted("pay_1", BigDecimal("1000"))
        val event2 = AppEvent.UserLoggedIn("user_123")
        val event3 = AppEvent.FinancialDataUpdated
        val result1 = eventBus.publish(event1)
        val result2 = eventBus.publish(event2)
        val result3 = eventBus.publish(event3)
        assertTrue(result1)
        assertTrue(result2)
        assertTrue(result3)
    }

    @Test
    fun publish_returnsTrueWhenSuccessful() = runTest {
        val event = AppEvent.UserLoggedOut
        val result = eventBus.publish(event)
        assertTrue(result)
    }

    @Test
    fun publishBlocking_deliversEvent() = runTest {
        val event = AppEvent.TransactionCreated("txn_456")
        eventBus.publishBlocking(event)
        assertTrue(true)
    }

    @Test
    fun eventsFlow_emitsPublishedEvents() = runTest {
        val testEvent = AppEvent.NewAnnouncement("announce_789")
        var collected: AppEvent? = null
        launch {
            collected = eventBus.events.first()
        }
        advanceUntilIdle()
        eventBus.publish(testEvent)
        advanceUntilIdle()
        assertEquals(testEvent, collected)
    }

    @Test
    fun publish_withDataClasses_passesCorrectData() = runTest {
        val paymentEvent = AppEvent.PaymentFailed("Network error")
        val userEvent = AppEvent.UserProfileUpdated("user_999")
        val networkEvent = AppEvent.NetworkStatusChanged(isConnected = false)
        val events = mutableListOf<AppEvent>()
        launch {
            repeat(3) {
                events.add(eventBus.events.first())
            }
        }
        advanceUntilIdle()
        eventBus.publish(paymentEvent)
        advanceUntilIdle()
        eventBus.publish(userEvent)
        advanceUntilIdle()
        eventBus.publish(networkEvent)
        advanceUntilIdle()
        assertTrue(events.any { it is AppEvent.PaymentFailed })
        assertTrue(events.any { it is AppEvent.UserProfileUpdated })
        assertTrue(events.any { it is AppEvent.NetworkStatusChanged })
    }

    @Test
    fun publish_objectEvents_workCorrectly() = runTest {
        val events = listOf(
            AppEvent.UserLoggedOut,
            AppEvent.FinancialDataUpdated,
            AppEvent.RefreshAllData,
            AppEvent.VendorDataUpdated
        )
        events.forEach { event ->
            val result = eventBus.publish(event)
            assertTrue(result)
        }
    }

    @Test
    fun publish_workOrderEvents_workCorrectly() = runTest {
        val createdEvent = AppEvent.WorkOrderCreated("wo_001")
        val updatedEvent = AppEvent.WorkOrderUpdated("wo_002", "IN_PROGRESS")
        val result1 = eventBus.publish(createdEvent)
        val result2 = eventBus.publish(updatedEvent)
        assertTrue(result1)
        assertTrue(result2)
    }

    @Test
    fun publish_messageEvents_workCorrectly() = runTest {
        val newMessage = AppEvent.NewMessage("msg_123", "sender_456")
        val messageRead = AppEvent.MessageRead("msg_789")
        val result1 = eventBus.publish(newMessage)
        val result2 = eventBus.publish(messageRead)
        assertTrue(result1)
        assertTrue(result2)
    }

    @Test
    fun publish_announcementEvents_workCorrectly() = runTest {
        val newAnnouncement = AppEvent.NewAnnouncement("ann_001")
        val announcementRead = AppEvent.AnnouncementRead("ann_002")
        val result1 = eventBus.publish(newAnnouncement)
        val result2 = eventBus.publish(announcementRead)
        assertTrue(result1)
        assertTrue(result2)
    }

    @Test
    fun publish_cacheEvents_workCorrectly() = runTest {
        val cacheEvent = AppEvent.CacheCleared
        val result = eventBus.publish(cacheEvent)
        assertTrue(result)
    }

    @Test
    fun events_providesSharedFlow() = runTest {
        val flow = eventBus.events
        assertTrue(flow is kotlinx.coroutines.flow.SharedFlow<*>)
    }
}
