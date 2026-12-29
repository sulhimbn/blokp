import { test, expect } from '@playwright/test';

const BASE_URL = 'http://127.0.0.1:5000';

test.describe('Mock API Contract Tests', () => {
    test('GET /users returns user data with correct structure', async ({ request }) => {
        const response = await request.get(`${BASE_URL}/data/QjX6hB1ST2IDKaxB/users`);
        
        expect(response.ok()).toBeTruthy();
        expect(response.status()).toBe(200);
        expect(response.headers()['content-type']).toContain('application/json');
        
        const body = await response.json();
        expect(body).toHaveProperty('data');
        expect(Array.isArray(body.data)).toBeTruthy();
        expect(body.data.length).toBeGreaterThan(0);
        
        // Verify first user structure
        const firstUser = body.data[0];
        expect(firstUser).toHaveProperty('first_name');
        expect(firstUser).toHaveProperty('last_name');
        expect(firstUser).toHaveProperty('email');
        expect(firstUser).toHaveProperty('alamat');
        expect(firstUser).toHaveProperty('iuran_perwarga');
        expect(firstUser).toHaveProperty('total_iuran_rekap');
        expect(firstUser).toHaveProperty('pemanfaatan_iuran');
        expect(firstUser).toHaveProperty('avatar');
    });

    test('GET /pemanfaatan returns financial data with correct structure', async ({ request }) => {
        const response = await request.get(`${BASE_URL}/data/QjX6hB1ST2IDKaxB/pemanfaatan`);
        
        expect(response.ok()).toBeTruthy();
        expect(response.status()).toBe(200);
        expect(response.headers()['content-type']).toContain('application/json');
        
        const body = await response.json();
        expect(body).toHaveProperty('data');
        expect(Array.isArray(body.data)).toBeTruthy();
        expect(body.data.length).toBeGreaterThan(0);
        
        // Verify pemanfaatan item structure
        const item = body.data[0];
        expect(item).toHaveProperty('first_name');
        expect(item).toHaveProperty('iuran_perwarga');
        expect(item).toHaveProperty('total_iuran_rekap');
        expect(item).toHaveProperty('pemanfaatan_iuran');
    });

    test('GET /users returns expected user count and names', async ({ request }) => {
        const response = await request.get(`${BASE_URL}/data/QjX6hB1ST2IDKaxB/users`);
        const body = await response.json();
        
        expect(body.data.length).toBe(2);
        expect(body.data[0].first_name).toBe('John');
        expect(body.data[0].last_name).toBe('Doe');
        expect(body.data[1].first_name).toBe('Jane');
        expect(body.data[1].last_name).toBe('Smith');
    });

    test('GET /pemanfaatan returns expected pemanfaatan values', async ({ request }) => {
        const response = await request.get(`${BASE_URL}/data/QjX6hB1ST2IDKaxB/pemanfaatan`);
        const body = await response.json();
        
        expect(body.data.length).toBe(2);
        expect(body.data[0].pemanfaatan_iuran).toBe('Perbaikan jalan komplek');
        expect(body.data[1].pemanfaatan_iuran).toBe('Pembangunan taman');
    });

    test('GET unknown endpoint returns 404', async ({ request }) => {
        const response = await request.get(`${BASE_URL}/data/QjX6hB1ST2IDKaxB/nonexistent`);
        expect(response.status()).toBe(404);
    });
});
