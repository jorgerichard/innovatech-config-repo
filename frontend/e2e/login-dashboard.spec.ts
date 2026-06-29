import { expect, test } from '@playwright/test';

const session = {
  token: 'jwt-token-e2e',
  tokenType: 'Bearer',
  expiresIn: 86400,
  userId: 1,
  nombre: 'Administrador Innovatech',
  email: 'admin@innovatech.cl',
  rol: 'ROLE_ADMIN',
};

test.describe('Innovatech E2E - flujos criticos', () => {
  test.beforeEach(async ({ page }) => {
    await page.route('**/api/auth/login', async route => {
      const body = route.request().postDataJSON() as { email: string; password: string };
      if (body.email === 'admin@innovatech.cl' && body.password === 'Admin123') {
        return route.fulfill({ status: 200, contentType: 'application/json', body: JSON.stringify(session) });
      }

      return route.fulfill({
        status: 401,
        contentType: 'application/json',
        body: JSON.stringify({ message: 'Credenciales invalidas' }),
      });
    });

    await page.route('**/api/auth/forgot-password', async route => route.fulfill({
      status: 404,
      contentType: 'application/json',
      body: JSON.stringify({ message: 'No existe un usuario con ese email' }),
    }));

    await page.route('**/api/bff/dashboard', async route => route.fulfill({
      status: 200,
      contentType: 'application/json',
      body: JSON.stringify({
        totalProjects: 1,
        activeTasks: 2,
        teamMembers: 3,
        recentProjects: [{ id: 1, nombre: 'Portal Clientes', tipo: 'WEB', estado: 'PLANNED' }],
      }),
    }));

    await page.route('**/api/proyectos', async route => {
      if (route.request().headers().authorization !== 'Bearer jwt-token-e2e') {
        return route.fulfill({ status: 401, contentType: 'application/json', body: JSON.stringify({ message: 'Unauthorized' }) });
      }

      return route.fulfill({
        status: 200,
        contentType: 'application/json',
        body: JSON.stringify([{ id: 1, nombre: 'Portal Clientes', descripcion: 'Core negocio', tipo: 'WEB', estado: 'PLANNED' }]),
      });
    });

    await page.route('**/api/tareas', async route => route.fulfill({
      status: 200,
      contentType: 'application/json',
      body: JSON.stringify([{ id: 10, proyectoId: 1, titulo: 'Validar seguridad', prioridad: 'HIGH', estado: 'PENDING' }]),
    }));

    await page.route('**/api/equipos', async route => route.fulfill({
      status: 200,
      contentType: 'application/json',
      body: JSON.stringify([{ id: 7, proyectoId: 1, nombre: 'Ana QA', email: 'ana@innovatech.cl', rol: 'QA', timezone: 'America/Santiago' }]),
    }));
  });

  test('1. Login valido permite entrar al dashboard', async ({ page }) => {
    await page.goto('/');
    await page.getByRole('textbox', { name: 'Usuario' }).fill('admin@innovatech.cl');
    await page.getByLabel('Contrasena').fill('Admin123');
    await page.getByRole('button', { name: 'Ingresar' }).click();

    await expect(page.getByText('Sesion activa: Administrador Innovatech')).toBeVisible();
    await expect(page.getByText('Total de proyectos')).toBeVisible();
  });

  test('2. Login invalido muestra error y mantiene bloqueado el acceso', async ({ page }) => {
    await page.goto('/');
    await page.getByRole('textbox', { name: 'Usuario' }).fill('admin@innovatech.cl');
    await page.getByLabel('Contrasena').fill('incorrecta');
    await page.getByRole('button', { name: 'Ingresar' }).click();

    await expect(page.getByText('Credenciales invalidas')).toBeVisible();
    await expect(page.getByRole('button', { name: 'Ingresar' })).toBeVisible();
    await expect(page.getByText('Innovatech Platform')).not.toBeVisible();
  });

  test('3. Recuperar contrasena informa correo no registrado', async ({ page }) => {
    await page.goto('/');
    await page.getByRole('textbox', { name: 'Usuario' }).fill('nadie@innovatech.cl');
    await page.getByRole('button', { name: 'Olvide mi contrasena' }).click();

    await expect(page.getByText('No existe un usuario con ese email')).toBeVisible();
  });

  test('4. Navegacion critica muestra proyectos, tareas y miembros', async ({ page }) => {
    await page.goto('/');
    await page.getByRole('textbox', { name: 'Usuario' }).fill('admin@innovatech.cl');
    await page.getByLabel('Contrasena').fill('Admin123');
    await page.getByRole('button', { name: 'Ingresar' }).click();

    await page.getByRole('button', { name: 'Projects' }).click();
    await expect(page.getByText('Portal Clientes')).toBeVisible();
    await page.getByRole('button', { name: 'Tasks' }).click();
    await expect(page.getByText('Validar seguridad')).toBeVisible();
    await page.getByRole('button', { name: 'Members' }).click();
    await expect(page.getByText('Ana QA')).toBeVisible();
  });

  test('5. Logout protege la sesion y vuelve al formulario de login', async ({ page }) => {
    await page.goto('/');
    await page.getByRole('textbox', { name: 'Usuario' }).fill('admin@innovatech.cl');
    await page.getByLabel('Contrasena').fill('Admin123');
    await page.getByRole('button', { name: 'Ingresar' }).click();
    await page.getByRole('button', { name: 'Log out' }).click();

    await expect(page.getByRole('button', { name: 'Ingresar' })).toBeVisible();
    await expect(page.getByText('Sesion activa')).not.toBeVisible();
  });
});
