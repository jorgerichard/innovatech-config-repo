import { describe, expect, it, vi } from 'vitest';
import {
  forgotPassword,
  getAuthToken,
  getRememberedEmail,
  getStoredSession,
  login,
  logout,
} from '../auth';

const session = {
  token: 'jwt-token',
  tokenType: 'Bearer',
  expiresIn: 86400,
  userId: 1,
  nombre: 'Administrador Innovatech',
  email: 'admin@innovatech.cl',
  rol: 'ROLE_ADMIN',
};

function mockFetch(response: unknown, ok = true, status = 200) {
  vi.stubGlobal('fetch', vi.fn().mockResolvedValue({
    ok,
    status,
    statusText: ok ? 'OK' : 'Unauthorized',
    json: async () => response,
    text: async () => JSON.stringify(response),
  }));
}

describe('auth service - pruebas unitarias criticas', () => {
  it('login valido guarda sesion, token y usuario recordado', async () => {
    mockFetch(session);

    const result = await login('admin@innovatech.cl', 'Admin123', true);

    expect(result.email).toBe('admin@innovatech.cl');
    expect(getAuthToken()).toBe('jwt-token');
    expect(getRememberedEmail()).toBe('admin@innovatech.cl');
  });

  it('login invalido propaga mensaje del backend y no crea sesion', async () => {
    mockFetch({ message: 'Credenciales invalidas' }, false, 401);

    await expect(login('admin@innovatech.cl', 'mala', false)).rejects.toThrow('Credenciales invalidas');
    expect(getStoredSession()).toBeNull();
  });

  it('sesion corrupta se limpia para evitar errores de carga', () => {
    localStorage.setItem('innovatech.auth.session', '{json-invalido');

    expect(getStoredSession()).toBeNull();
    expect(localStorage.getItem('innovatech.auth.session')).toBeNull();
  });

  it('recuperacion de password expone mensaje y token temporal de desarrollo', async () => {
    mockFetch({ message: 'Token generado.', resetToken: 'reset-123' });

    await expect(forgotPassword('admin@innovatech.cl')).resolves.toContain('reset-123');
  });

  it('logout elimina sesion sin borrar usuario recordado', async () => {
    mockFetch(session);
    await login('admin@innovatech.cl', 'Admin123', true);

    logout();

    expect(getStoredSession()).toBeNull();
    expect(getRememberedEmail()).toBe('admin@innovatech.cl');
  });
});
