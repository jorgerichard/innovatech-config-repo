import { useEffect, useMemo, useState } from 'react';
import {
  createMember,
  createProject,
  createTask,
  fetchDashboard,
  fetchMembers,
  fetchProjects,
  fetchTasks,
  updateTaskState,
} from './services/api';
import {
  forgotPassword,
  getRememberedEmail,
  getStoredSession,
  login,
  logout,
  type AuthSession,
} from './services/auth';
import type { DashboardResponse, Member, Meeting, Project, Task } from './types';

type Page = 'dashboard' | 'projects' | 'tasks' | 'members' | 'meetings';

type FormMode = 'project' | 'task' | 'member' | 'meeting' | null;

const navItems: { id: Page; label: string }[] = [
  { id: 'dashboard', label: 'Dashboard' },
  { id: 'projects', label: 'Projects' },
  { id: 'tasks', label: 'Tasks' },
  { id: 'members', label: 'Members' },
  { id: 'meetings', label: 'Meetings' },
];

const timezones = [
  'UTC',
  'Europe/Madrid',
  'Europe/Berlin',
  'Europe/London',
  'America/New_York',
  'America/Santiago',
  'America/Bogota',
  'America/Mexico_City',
  'Asia/Tokyo',
  'Asia/Shanghai',
  'Asia/Dubai',
  'Australia/Sydney',
];

function App() {
  const [authSession, setAuthSession] = useState<AuthSession | null>(() => getStoredSession());
  const [loginEmail, setLoginEmail] = useState(() => getRememberedEmail());
  const [loginPassword, setLoginPassword] = useState('');
  const [rememberUser, setRememberUser] = useState(Boolean(getRememberedEmail()));
  const [authLoading, setAuthLoading] = useState(false);
  const [authError, setAuthError] = useState<string | null>(null);
  const [authNotice, setAuthNotice] = useState<string | null>(null);
  const [activePage, setActivePage] = useState<Page>('dashboard');
  const [dashboard, setDashboard] = useState<DashboardResponse | null>(null);
  const [projects, setProjects] = useState<Project[]>([]);
  const [tasks, setTasks] = useState<Task[]>([]);
  const [members, setMembers] = useState<Member[]>([]);
  const [meetings, setMeetings] = useState<Meeting[]>([
    {
      id: Date.now(),
      titulo: 'Global Sprint Kickoff',
      descripcion: 'Portal de Clientes',
      enlace: 'https://meet.google.com/abc-xyz',
      fecha: '2026-05-28',
      hora: '10:00',
      timezone: 'UTC',
    },
  ]);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const [formMode, setFormMode] = useState<FormMode>(null);
  const [timezonePreview, setTimezonePreview] = useState<string>('');
  const [formState, setFormState] = useState<Record<string, string | number>>({
    nombre: '',
    descripcion: '',
    tipo: '',
    estado: 'PLANNED',
    titulo: '',
    prioridad: 'MEDIUM',
    proyectoId: 0,
    rol: '',
    email: '',
    timezone: 'UTC',
    enlace: '',
    fecha: new Date().toISOString().slice(0, 10),
    hora: '10:00',
  });

  const loadDashboard = async () => {
    setLoading(true);
    setError(null);

    try {
      const data = await fetchDashboard();
      setDashboard(data);
    } catch (err) {
      console.error(err);
      setError('No se pudo cargar el dashboard. Revisa que el API Gateway y el BFF estén en ejecución.');
    } finally {
      setLoading(false);
    }
  };

  const loadProjects = async () => {
    setLoading(true);
    setError(null);

    try {
      const data = await fetchProjects();
      setProjects(data);
    } catch (err) {
      console.error(err);
      setError('No se pudieron cargar los proyectos.');
    } finally {
      setLoading(false);
    }
  };

  const loadTasks = async () => {
    setLoading(true);
    setError(null);

    try {
      const data = await fetchTasks();
      setTasks(data);
    } catch (err) {
      console.error(err);
      setError('No se pudieron cargar las tareas.');
    } finally {
      setLoading(false);
    }
  };

  const loadMembers = async () => {
    setLoading(true);
    setError(null);

    try {
      const data = await fetchMembers();
      setMembers(data);
    } catch (err) {
      console.error(err);
      setError('No se pudieron cargar los miembros del equipo.');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    if (authSession) {
      loadDashboard();
      loadProjects();
    }
  }, [authSession]);

  useEffect(() => {
    if (activePage === 'projects') {
      loadProjects();
    }
    if (activePage === 'tasks') {
      loadTasks();
      if (!projects.length) {
        loadProjects();
      }
    }
    if (activePage === 'members') {
      loadMembers();
      if (!projects.length) {
        loadProjects();
      }
    }
  }, [activePage]);

  const projectsOptions = useMemo(
    () => projects.map((project) => ({
      id: project.id ?? 0,
      label: project.nombre ?? `Project ${project.id ?? '-'}`,
    })),
    [projects]
  );

  const handleInput = (field: string, value: string | number) => {
    setFormState((prev) => ({ ...prev, [field]: value }));
  };

  const previewTimezone = () => {
    try {
      const timezone = String(formState.timezone || 'UTC');
      const meetingUtc = new Date(Date.UTC(2026, 4, 28, 10, 0));
      const formatter = new Intl.DateTimeFormat('es-ES', {
        timeZone: timezone,
        dateStyle: 'medium',
        timeStyle: 'short',
      });
      setTimezonePreview(`Horario equivalente: ${formatter.format(meetingUtc)} (${timezone})`);
    } catch (error) {
      setTimezonePreview('No se pudo generar la hora en esa zona horaria.');
    }
  };

  const openForm = (mode: FormMode) => {
    resetForm();
    setFormMode(mode);
  };

  const resetForm = () => {
    setFormState({
      nombre: '',
      descripcion: '',
      tipo: '',
      estado: 'PLANNED',
      titulo: '',
      prioridad: 'MEDIUM',
      proyectoId: projectsOptions[0]?.id ?? 0,
      rol: '',
      email: '',
      timezone: 'UTC',
      enlace: '',
      fecha: new Date().toISOString().slice(0, 10),
      hora: '10:00',
    });
  };

  const submitForm = async (event: React.FormEvent<HTMLFormElement>) => {
    event.preventDefault();

    if (formMode === 'task' || formMode === 'member') {
      if (!projectsOptions.length) {
        setError('Debes crear primero un proyecto para asociar nuevas tareas o miembros.');
        return;
      }
    }

    setLoading(true);
    setError(null);

    try {
      if (formMode === 'project') {
        await createProject({
          nombre: String(formState.nombre),
          descripcion: String(formState.descripcion || ''),
          tipo: String(formState.tipo || ''),
          estado: String(formState.estado || 'PLANNED'),
        });
        await loadProjects();
        await loadDashboard();
      }

      if (formMode === 'task') {
        await createTask({
          titulo: String(formState.titulo),
          descripcion: String(formState.descripcion || ''),
          prioridad: String(formState.prioridad || 'MEDIUM'),
          estado: String(formState.estado || 'TODO'),
          proyectoId: Number(formState.proyectoId),
        });
        await loadTasks();
        await loadDashboard();
      }

      if (formMode === 'member') {
        await createMember({
          proyectoId: Number(formState.proyectoId),
          nombre: String(formState.nombre),
          rol: String(formState.rol || ''),
          email: String(formState.email || ''),
          timezone: String(formState.timezone || 'UTC'),
        });
        await loadMembers();
        await loadDashboard();
      }

      if (formMode === 'meeting') {
        const newMeeting: Meeting = {
          id: Date.now(),
          titulo: String(formState.titulo || 'Nueva reunión'),
          descripcion: String(formState.descripcion || ''),
          enlace: String(formState.enlace || ''),
          fecha: String(formState.fecha || new Date().toISOString().slice(0, 10)),
          hora: String(formState.hora || '10:00'),
          timezone: String(formState.timezone || 'UTC'),
        };

        setMeetings((current) => [newMeeting, ...current]);
      }

      resetForm();
      setFormMode(null);
    } catch (err: unknown) {
      console.error(err);
      const message = err instanceof Error ? err.message : 'Error desconocido';
      setError(`No se pudo guardar el formulario: ${message}`);
    } finally {
      setLoading(false);
    }
  };

  const markTaskDone = async (task: Task) => {
    if (!task.id) {
      return;
    }

    setLoading(true);
    setError(null);

    try {
      await updateTaskState(task.id, 'DONE');
      await loadTasks();
      await loadDashboard();
    } catch (err) {
      console.error(err);
      setError('No se pudo actualizar el estado de la tarea.');
    } finally {
      setLoading(false);
    }
  };

  const submitLogin = async (event: React.FormEvent<HTMLFormElement>) => {
    event.preventDefault();
    setAuthLoading(true);
    setAuthError(null);
    setAuthNotice(null);

    try {
      const session = await login(loginEmail, loginPassword, rememberUser);
      setAuthSession(session);
      setLoginPassword('');
    } catch (err) {
      console.error(err);
      const message = err instanceof Error ? err.message : 'No se pudo iniciar sesion';
      setAuthError(message);
    } finally {
      setAuthLoading(false);
    }
  };

  const recoverPassword = async () => {
    if (!loginEmail) {
      setAuthError('Ingresa tu email para recuperar la contrasena.');
      return;
    }

    setAuthLoading(true);
    setAuthError(null);
    setAuthNotice(null);

    try {
      const message = await forgotPassword(loginEmail);
      setAuthNotice(message);
    } catch (err) {
      console.error(err);
      const message = err instanceof Error ? err.message : 'No se pudo generar la recuperacion.';
      setAuthError(message);
    } finally {
      setAuthLoading(false);
    }
  };

  const closeSession = () => {
    logout();
    setAuthSession(null);
    setDashboard(null);
    setProjects([]);
    setTasks([]);
    setMembers([]);
    setActivePage('dashboard');
  };

  const renderForm = () => {
    if (!formMode) {
      return null;
    }

    const projectSelection = (
      <label className="field-group">
        <span>Proyecto</span>
        <select
          value={formState.proyectoId}
          onChange={(event) => handleInput('proyectoId', Number(event.target.value))}
        >
          {projectsOptions.map((project) => (
            <option key={project.id} value={project.id}>
              {project.label}
            </option>
          ))}
        </select>
      </label>
    );

    return (
      <form className="form-panel" onSubmit={submitForm}>
        <div className="form-header">
          <h3>{formMode === 'project' ? 'New Project' : formMode === 'task' ? 'New Task' : 'New Member'}</h3>
          <button type="button" className="secondary-button" onClick={() => setFormMode(null)}>
            Cancel
          </button>
        </div>

        {formMode === 'project' && (
          <>
            <label className="field-group">
              <span>Nombre</span>
              <input
                value={String(formState.nombre)}
                onChange={(event) => handleInput('nombre', event.target.value)}
                required
              />
            </label>
            <label className="field-group">
              <span>Descripción</span>
              <textarea
                value={String(formState.descripcion)}
                onChange={(event) => handleInput('descripcion', event.target.value)}
              />
            </label>
            <label className="field-group">
              <span>Tipo</span>
              <input value={String(formState.tipo)} onChange={(event) => handleInput('tipo', event.target.value)} />
            </label>
            <label className="field-group">
              <span>Estado</span>
              <input value={String(formState.estado)} onChange={(event) => handleInput('estado', event.target.value)} />
            </label>
          </>
        )}

        {formMode === 'task' && (
          <>
            {projectsOptions.length > 0 ? projectSelection : <p className="empty-state">Crea un proyecto primero para asociar la tarea.</p>}
            <label className="field-group">
              <span>Título</span>
              <input
                value={String(formState.titulo)}
                onChange={(event) => handleInput('titulo', event.target.value)}
                required
              />
            </label>
            <label className="field-group">
              <span>Descripción</span>
              <textarea
                value={String(formState.descripcion)}
                onChange={(event) => handleInput('descripcion', event.target.value)}
              />
            </label>
            <label className="field-group">
              <span>Prioridad</span>
              <select
                value={String(formState.prioridad)}
                onChange={(event) => handleInput('prioridad', event.target.value)}
              >
                <option value="LOW">LOW</option>
                <option value="MEDIUM">MEDIUM</option>
                <option value="HIGH">HIGH</option>
              </select>
            </label>
            <label className="field-group">
              <span>Estado</span>
              <select
                value={String(formState.estado)}
                onChange={(event) => handleInput('estado', event.target.value)}
              >
                <option value="TODO">TODO</option>
                <option value="IN_PROGRESS">IN_PROGRESS</option>
                <option value="DONE">DONE</option>
              </select>
            </label>
          </>
        )}

        {formMode === 'member' && (
          <>
            {projectsOptions.length > 0 ? projectSelection : <p className="empty-state">Crea un proyecto primero para asociar el miembro.</p>}
            <label className="field-group">
              <span>Nombre</span>
              <input
                value={String(formState.nombre)}
                onChange={(event) => handleInput('nombre', event.target.value)}
                required
              />
            </label>
            <label className="field-group">
              <span>Email</span>
              <input
                type="email"
                value={String(formState.email)}
                onChange={(event) => handleInput('email', event.target.value)}
              />
            </label>
            <label className="field-group">
              <span>Rol</span>
              <input value={String(formState.rol)} onChange={(event) => handleInput('rol', event.target.value)} />
            </label>
            <label className="field-group">
              <span>Zona horaria</span>
              <div className="timezone-row">
                <select
                  value={String(formState.timezone)}
                  onChange={(event) => handleInput('timezone', event.target.value)}
                >
                  {timezones.map((zone) => (
                    <option key={zone} value={zone}>
                      {zone}
                    </option>
                  ))}
                </select>
                <button type="button" className="secondary-button small" onClick={previewTimezone}>
                  Ver horario
                </button>
              </div>
              {timezonePreview ? <p className="timezone-note">{timezonePreview}</p> : null}
            </label>
          </>
        )}

        {formMode === 'meeting' && (
          <>
            <label className="field-group">
              <span>Título</span>
              <input
                value={String(formState.titulo)}
                onChange={(event) => handleInput('titulo', event.target.value)}
                required
              />
            </label>
            <label className="field-group">
              <span>Descripción</span>
              <textarea
                value={String(formState.descripcion)}
                onChange={(event) => handleInput('descripcion', event.target.value)}
              />
            </label>
            <label className="field-group">
              <span>Enlace de reunión</span>
              <input
                value={String(formState.enlace)}
                onChange={(event) => handleInput('enlace', event.target.value)}
                placeholder="https://meet.google.com/..."
              />
            </label>
            <label className="field-group">
              <span>Fecha</span>
              <input
                type="date"
                value={String(formState.fecha)}
                onChange={(event) => handleInput('fecha', event.target.value)}
              />
            </label>
            <label className="field-group">
              <span>Hora</span>
              <input
                type="time"
                value={String(formState.hora)}
                onChange={(event) => handleInput('hora', event.target.value)}
              />
            </label>
            <label className="field-group">
              <span>Zona horaria</span>
              <div className="timezone-row">
                <select
                  value={String(formState.timezone)}
                  onChange={(event) => handleInput('timezone', event.target.value)}
                >
                  {timezones.map((zone) => (
                    <option key={zone} value={zone}>
                      {zone}
                    </option>
                  ))}
                </select>
                <button type="button" className="secondary-button small" onClick={previewTimezone}>
                  Ver horario
                </button>
              </div>
              {timezonePreview ? <p className="timezone-note">{timezonePreview}</p> : null}
            </label>
          </>
        )}

        <button className="primary-button" type="submit" disabled={loading}>
          Guardar
        </button>
      </form>
    );
  };

  const mainContent = () => {
    if (loading) {
      return <div className="empty-state">Cargando contenido...</div>;
    }

    if (error) {
      return <div className="error-banner">{error}</div>;
    }

    switch (activePage) {
      case 'dashboard':
        return (
          <>
            <section className="cards-grid">
              <article className="card card-large">
                <span>Total de proyectos</span>
                <strong>{dashboard?.totalProjects ?? 0}</strong>
              </article>
              <article className="card card-large">
                <span>Tareas activas</span>
                <strong>{dashboard?.activeTasks ?? 0}</strong>
              </article>
              <article className="card card-large">
                <span>Miembros del equipo</span>
                <strong>{dashboard?.teamMembers ?? 0}</strong>
              </article>
            </section>

            <section className="table-panel">
              <div className="table-header">
                <h2>Proyectos recientes</h2>
                <button className="secondary-button" onClick={() => setActivePage('projects')}>
                  Ver todos
                </button>
              </div>
              {dashboard?.recentProjects?.length ? (
                <div className="table-container">
                  <table>
                    <thead>
                      <tr>
                        <th>ID</th>
                        <th>Nombre</th>
                        <th>Tipo</th>
                        <th>Estado</th>
                      </tr>
                    </thead>
                    <tbody>
                      {dashboard.recentProjects.map((project, index) => (
                        <tr key={String(project.id ?? index)}>
                          <td>{project.id ?? '-'}</td>
                          <td>{project.nombre ?? 'Sin nombre'}</td>
                          <td>{project.tipo ?? '-'}</td>
                          <td>{project.estado ?? '-'}</td>
                        </tr>
                      ))}
                    </tbody>
                  </table>
                </div>
              ) : (
                <p className="empty-state">Sin proyectos recientes. Crea uno nuevo en la sección Projects.</p>
              )}
            </section>
          </>
        );

      case 'projects':
        return (
          <>
            <div className="section-header">
              <h2>Projects</h2>
              <button className="primary-button" onClick={() => openForm('project')}>
                New Project
              </button>
            </div>
            {projects.length === 0 ? (
              <p className="empty-state">No hay proyectos registrados. Crea uno para comenzar.</p>
            ) : (
              <div className="grid-list">
                {projects.map((project) => (
                  <article className="card card-small" key={String(project.id ?? project.nombre ?? Math.random())}>
                    <h3>{project.nombre ?? 'Proyecto sin nombre'}</h3>
                    <p>{project.descripcion ?? 'Sin descripción'}</p>
                    <div className="label-row">
                      <span>{project.tipo ?? 'General'}</span>
                      <strong>{project.estado ?? 'UNKNOWN'}</strong>
                    </div>
                  </article>
                ))}
              </div>
            )}
          </>
        );

      case 'tasks':
        return (
          <>
            <div className="section-header">
              <h2>Tasks</h2>
              <button
                className="primary-button"
                onClick={() => openForm('task')}
                disabled={!projectsOptions.length}
              >
                New Task
              </button>
            </div>
            {!projectsOptions.length ? (
              <p className="empty-state">Crea un proyecto primero para poder registrar tareas.</p>
            ) : tasks.length === 0 ? (
              <p className="empty-state">No hay tareas registradas. Agrega una tarea nueva.</p>
            ) : (
              <div className="grid-list">
                {tasks.map((task) => (
                  <article className="card card-small" key={String(task.id ?? task.titulo ?? Math.random())}>
                    <h3>{task.titulo ?? 'Tarea sin título'}</h3>
                    <p>{task.descripcion ?? 'Sin descripción'}</p>
                    <div className="label-row">
                      <span>{task.prioridad ?? 'MEDIUM'}</span>
                      <strong>{task.estado ?? 'TODO'}</strong>
                    </div>
                    {task.estado !== 'DONE' && task.id ? (
                      <button className="secondary-button" onClick={() => markTaskDone(task)}>
                        Mark Done
                      </button>
                    ) : null}
                  </article>
                ))}
              </div>
            )}
          </>
        );

      case 'members':
        return (
          <>
            <div className="section-header">
              <h2>Members</h2>
              <button
                className="primary-button"
                onClick={() => openForm('member')}
                disabled={!projectsOptions.length}
              >
                Add Member
              </button>
            </div>
            {!projectsOptions.length ? (
              <p className="empty-state">Crea un proyecto primero para poder registrar miembros.</p>
            ) : members.length === 0 ? (
              <p className="empty-state">No hay miembros en el equipo. Agrega uno nuevo.</p>
            ) : (
              <div className="grid-list">
                {members.map((member) => (
                  <article className="card card-small" key={String(member.id ?? member.email ?? Math.random())}>
                    <h3>{member.nombre ?? 'Miembro sin nombre'}</h3>
                    <p>{member.email ?? 'No email'}</p>
                    <div className="label-row">
                      <span>{member.rol ?? 'Rol desconocido'}</span>
                      <strong>{member.timezone ?? 'UTC'}</strong>
                    </div>
                  </article>
                ))}
              </div>
            )}
          </>
        );

      case 'meetings':
        return (
          <>
            <div className="section-header">
              <h2>Meetings</h2>
              <button className="primary-button" onClick={() => openForm('meeting')}>
                New Meeting
              </button>
            </div>
            {meetings.length === 0 ? (
              <p className="empty-state">No hay reuniones agendadas. Crea una nueva reunión.</p>
            ) : (
              <div className="grid-list">
                {meetings.map((meeting) => (
                  <article className="card card-large" key={meeting.id}>
                    <h3>{meeting.titulo ?? 'Reunión sin título'}</h3>
                    <p>{meeting.descripcion ?? 'Descripción de la reunión'}</p>
                    <dl>
                      <div>
                        <dt>Fecha</dt>
                        <dd>{meeting.fecha ?? '-'}</dd>
                      </div>
                      <div>
                        <dt>Hora</dt>
                        <dd>{meeting.hora ?? '-'} ({meeting.timezone ?? 'UTC'})</dd>
                      </div>
                      {meeting.enlace ? (
                        <div>
                          <dt>Link</dt>
                          <dd>
                            <a href={meeting.enlace} target="_blank" rel="noreferrer">
                              {meeting.enlace}
                            </a>
                          </dd>
                        </div>
                      ) : null}
                    </dl>
                  </article>
                ))}
              </div>
            )}
          </>
        );

      default:
        return null;
    }
  };

  if (!authSession) {
    return (
      <main className="login-shell">
        <section className="login-panel">
          <div className="login-brand">
            <span>Innovatech</span>
            <h1>Acceso centralizado</h1>
            <p>Ingresa con tu usuario para administrar proyectos, tareas, equipos y reuniones.</p>
          </div>

          <form className="login-form" onSubmit={submitLogin}>
            <label className="field-group">
              <span>Usuario</span>
              <input
                type="email"
                value={loginEmail}
                onChange={(event) => setLoginEmail(event.target.value)}
                placeholder="admin@innovatech.cl"
                required
              />
            </label>

            <label className="field-group">
              <span>Contrasena</span>
              <input
                type="password"
                value={loginPassword}
                onChange={(event) => setLoginPassword(event.target.value)}
                placeholder="Admin123"
                required
              />
            </label>

            <label className="remember-row">
              <input
                type="checkbox"
                checked={rememberUser}
                onChange={(event) => setRememberUser(event.target.checked)}
              />
              <span>Recordar usuario</span>
            </label>

            {authError ? <div className="error-banner">{authError}</div> : null}
            {authNotice ? <div className="success-banner">{authNotice}</div> : null}

            <button className="primary-button" type="submit" disabled={authLoading}>
              {authLoading ? 'Ingresando...' : 'Ingresar'}
            </button>

            <button className="link-button" type="button" onClick={recoverPassword} disabled={authLoading}>
              Olvide mi contrasena
            </button>
          </form>
        </section>
      </main>
    );
  }

  return (
    <div className="app-layout">
      <aside className="sidebar">
        <div className="brand">
          <span>Innovatech</span>
        </div>

        <nav>
          {navItems.map((item) => (
            <button
              key={item.id}
              className={item.id === activePage ? 'nav-button active' : 'nav-button'}
              onClick={() => {
                setActivePage(item.id);
                setFormMode(null);
              }}
            >
              {item.label}
            </button>
          ))}
        </nav>
      </aside>

      <main className="content-shell">
        <header className="topbar">
          <div>
            <h1>Innovatech Platform</h1>
            <p>Sesion activa: {authSession.nombre} ({authSession.rol})</p>
          </div>
          <div className="topbar-actions">
            <button className="secondary-button" onClick={loadDashboard}>
              Refresh
            </button>
            <button className="secondary-button" onClick={closeSession}>
              Log out
            </button>
          </div>
        </header>

        <section className="content-panel">
          {renderForm()}
          {mainContent()}
        </section>
      </main>
    </div>
  );
}

export default App;
