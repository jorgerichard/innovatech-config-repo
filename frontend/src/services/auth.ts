export interface AuthSession {
  token: string;
  tokenType: string;
  expiresIn: number;
  userId: number;
  nombre: string;
  email: string;
  rol: string;
}

const STORAGE_KEY = 'innovatech.auth.session';

async function handleResponse<T>(response: Response): Promise<T> {
  if (!response.ok) {
    const bodyText = await response.text();
    let errorMessage = bodyText;

    try {
      const errorJson = JSON.parse(bodyText);
      errorMessage = errorJson.message || errorJson.error || errorJson.detail || JSON.stringify(errorJson);
    } catch {
      errorMessage = bodyText || response.statusText;
    }

    throw new Error(errorMessage);
  }

  return response.json();
}

export function getStoredSession(): AuthSession | null {
  const rawSession = localStorage.getItem(STORAGE_KEY);
  if (!rawSession) {
    return null;
  }

  try {
    return JSON.parse(rawSession) as AuthSession;
  } catch {
    localStorage.removeItem(STORAGE_KEY);
    return null;
  }
}

export function getAuthToken(): string | null {
  return getStoredSession()?.token ?? null;
}

export async function login(email: string, password: string, rememberUser: boolean): Promise<AuthSession> {
  const response = await fetch('/api/auth/login', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ email, password }),
  });

  const session = await handleResponse<AuthSession>(response);
  localStorage.setItem(STORAGE_KEY, JSON.stringify(session));

  if (rememberUser) {
    localStorage.setItem('innovatech.auth.rememberedEmail', email);
  } else {
    localStorage.removeItem('innovatech.auth.rememberedEmail');
  }

  return session;
}

export function getRememberedEmail(): string {
  return localStorage.getItem('innovatech.auth.rememberedEmail') ?? '';
}

export async function forgotPassword(email: string): Promise<string> {
  const response = await fetch('/api/auth/forgot-password', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ email }),
  });

  const data = await handleResponse<{ message: string; resetToken?: string }>(response);
  return data.resetToken ? `${data.message} Token: ${data.resetToken}` : data.message;
}

export function logout(): void {
  localStorage.removeItem(STORAGE_KEY);
}
