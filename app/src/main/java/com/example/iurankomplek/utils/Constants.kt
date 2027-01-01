package com.example.iurankomplek.utils

/**
 * Centralized constants for the application
 */
object Constants {
    
    // Network Constants
    object Network {
        const val CONNECT_TIMEOUT = 30L
        const val READ_TIMEOUT = 30L
        const val WRITE_TIMEOUT = 30L
        const val MAX_RETRIES = 3
        const val INITIAL_RETRY_DELAY_MS = 1000L
        const val MAX_RETRY_DELAY_MS = 30000L
    }
    
    // Security Constants
    object Security {
        // Primary certificate pin for api.apispreadsheets.com
        // Expiration: 2028-12-31
        const val CERTIFICATE_PINNER = "sha256/PIdO5FV9mQyEclv5rMC4oGNTya7Q9S5/Sn1KTWpQov0="

        // NOTE: Only one pin is embedded. A previous duplicate "backup" pin was
        // the same SPKI and provided no rotation redundancy. Add a distinct
        // backup pin from the CA when one is available for certificate rotation.
        val ALL_CERTIFICATE_PINS = arrayOf(CERTIFICATE_PINNER)

        // Webhook Security Constants
        // PRODUCTION: MUST set BuildConfig.WEBHOOK_SECRET via CI/CD secrets.
        // There is intentionally no placeholder fallback; WebhookSecurityUtil fails closed.
        const val WEBHOOK_SIGNATURE_HEADER = "X-Webhook-Signature"
        const val WEBHOOK_TIMESTAMP_HEADER = "X-Webhook-Timestamp"
        const val WEBHOOK_TIMESTAMP_TOLERANCE_MS = 5 * 60 * 1000L // 5 minutes
    }
    
    // Financial Constants
    object Financial {
        const val IURAN_MULTIPLIER = 3
    }
    
    // Validation Constants
    object Validation {
        const val MAX_NAME_LENGTH = 50
        const val MAX_EMAIL_LENGTH = 100
        const val MAX_ADDRESS_LENGTH = 200
        const val MAX_PEMANFAATAN_LENGTH = 100
    }
    
    // Logging Tags
    object Tags {
        const val WEBHOOK_RECEIVER = "WebhookReceiver"
        const val SECURITY_MANAGER = "SecurityManager"
        const val BASE_ACTIVITY = "BaseActivity"
        const val USER_VIEW_MODEL = "UserViewModel"
        const val FINANCIAL_VIEW_MODEL = "FinancialViewModel"
        const val MAIN_ACTIVITY = "MainActivity"
        const val LAPORAN_ACTIVITY = "LaporanActivity"
    }
    
    // Toast Duration Constants
    object Toast {
        const val DURATION_SHORT = android.widget.Toast.LENGTH_SHORT
        const val DURATION_LONG = android.widget.Toast.LENGTH_LONG
    }
    
    // Payment Constants
    object Payment {
        const val DEFAULT_REFUND_AMOUNT_MIN = 1000
        const val REFUND_AMOUNT_RANGE_MIN = 1000
        const val REFUND_AMOUNT_RANGE_MAX = 9999
    }
    
    // Payment Status Threshold Constants
    // Used in DashboardViewModel to determine payment status based on balance vs total due
    object PaymentStatusThreshold {
        const val EXCELLENT_RATIO = 0.8  // 80% of total due
        const val GOOD_RATIO = 0.5       // 50% of total due
        const val FAIR_RATIO = 0.2       // 20% of total due
    }
    
    // Image Loading Constants
    object ImageLoader {
        const val DEFAULT_IMAGE_SIZE = 80
        const val TIMEOUT_MS = 10000
    }
}
