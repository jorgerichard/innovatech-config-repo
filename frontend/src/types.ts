export interface Project {
  id?: number;
  nombre?: string;
  descripcion?: string;
  tipo?: string;
  estado?: string;
  fecha_creacion?: string;
  fecha_actualizacion?: string;
}

export interface Task {
  id?: number;
  proyectoId?: number;
  titulo?: string;
  descripcion?: string;
  prioridad?: string;
  estado?: string;
  fecha_creacion?: string;
}

export interface Member {
  id?: number;
  proyectoId?: number;
  nombre?: string;
  rol?: string;
  email?: string;
  timezone?: string;
}

export interface Meeting {
  id: number;
  titulo?: string;
  descripcion?: string;
  enlace?: string;
  fecha?: string;
  hora?: string;
  timezone?: string;
}

export interface DashboardResponse {
  totalProjects: number;
  activeTasks: number;
  teamMembers: number;
  recentProjects: Project[];
}
