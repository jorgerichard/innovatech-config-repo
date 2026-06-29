import type { DashboardResponse, Member, Project, Task } from '../types';
import { getAuthToken } from './auth';

function authHeaders(extraHeaders: HeadersInit = {}): HeadersInit {
  const token = getAuthToken();
  return token
    ? { ...extraHeaders, Authorization: `Bearer ${token}` }
    : extraHeaders;
}

async function handleResponse<T>(response: Response): Promise<T> {
  if (!response.ok) {
    const bodyText = await response.text();
    let errorMessage = bodyText;

    try {
      const errorJson = JSON.parse(bodyText);
      if (errorJson.message) {
        errorMessage = errorJson.message;
      } else {
        errorMessage = JSON.stringify(errorJson);
      }
    } catch {
      errorMessage = bodyText || response.statusText;
    }

    throw new Error(`HTTP ${response.status}: ${errorMessage}`);
  }

  return response.json();
}

export async function fetchDashboard(): Promise<DashboardResponse> {
  const response = await fetch('/api/bff/dashboard', { headers: authHeaders() });
  return handleResponse<DashboardResponse>(response);
}

export async function fetchProjects(): Promise<Project[]> {
  const response = await fetch('/api/proyectos', { headers: authHeaders() });
  return handleResponse<Project[]>(response);
}

export async function fetchTasks(): Promise<Task[]> {
  const response = await fetch('/api/tareas', { headers: authHeaders() });
  return handleResponse<Task[]>(response);
}

export async function fetchMembers(): Promise<Member[]> {
  const response = await fetch('/api/equipos', { headers: authHeaders() });
  return handleResponse<Member[]>(response);
}

export async function createProject(request: Partial<Project>): Promise<Project> {
  const response = await fetch('/api/proyectos', {
    method: 'POST',
    headers: authHeaders({ 'Content-Type': 'application/json' }),
    body: JSON.stringify(request),
  });
  return handleResponse<Project>(response);
}

export async function createTask(request: Partial<Task>): Promise<Task> {
  const response = await fetch('/api/tareas', {
    method: 'POST',
    headers: authHeaders({ 'Content-Type': 'application/json' }),
    body: JSON.stringify(request),
  });
  return handleResponse<Task>(response);
}

export async function createMember(request: Partial<Member>): Promise<Member> {
  const response = await fetch('/api/equipos', {
    method: 'POST',
    headers: authHeaders({ 'Content-Type': 'application/json' }),
    body: JSON.stringify(request),
  });
  return handleResponse<Member>(response);
}

export async function updateTaskState(id: number, estado: string): Promise<Task> {
  const response = await fetch(`/api/tareas/${id}/estado`, {
    method: 'PATCH',
    headers: authHeaders({ 'Content-Type': 'application/json' }),
    body: JSON.stringify({ estado }),
  });
  return handleResponse<Task>(response);
}
