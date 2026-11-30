// Runtime validation coverage for role-based dashboard routing.
import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest';
import { getDashboardRoute } from './AuthService';

const createToken = (payload) => `header.${btoa(JSON.stringify(payload))}.signature`;

describe('getDashboardRoute', () => {
    let storage;

    beforeEach(() => {
        const values = new Map();
        storage = {
            getItem: vi.fn((key) => values.get(key) ?? null),
            setItem: vi.fn((key, value) => values.set(key, String(value))),
            removeItem: vi.fn((key) => values.delete(key)),
        };
        vi.stubGlobal('localStorage', storage);
    });

    afterEach(() => {
        vi.unstubAllGlobals();
    });

    it('sends unauthenticated users to login', () => {
        expect(getDashboardRoute()).toBe('/login');
    });

    it.each([
        ['ROLE_PATIENT', '/patient'],
        ['ROLE_DOCTOR', '/doctor/dashboard'],
        ['ROLE_ADMIN', '/admin/dashboard'],
    ])('routes %s to its dashboard', (role, route) => {
        storage.setItem('jwtToken', createToken({ role }));

        expect(getDashboardRoute()).toBe(route);
    });
});
