import { defineConfig, devices } from '@playwright/test';

export default defineConfig({
    testDir: './tests/browser',
    fullyParallel: true,
    forbidOnly: !!process.env.CI,
    retries: process.env.CI ? 2 : 0,
    workers: process.env.CI ? 2 : undefined,
    reporter: 'html',
    use: {
        baseURL: 'http://127.0.0.1:5000',
        trace: 'on-first-retry',
    },
    projects: [
        {
            name: 'chromium',
            use: { ...devices['Desktop Chrome'] },
        },
    ],
    webServer: {
        command: 'node mock-api/server.js',
        url: 'http://127.0.0.1:5000/data/QjX6hB1ST2IDKaxB/users',
        timeout: 120 * 1000,
        reuseExistingServer: !process.env.CI,
    },
});
