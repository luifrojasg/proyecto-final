// Spec 003: pruebas unitarias del Worker de correos. Ejecutar con: npm test
import { test, beforeEach } from "node:test";
import assert from "node:assert/strict";
import worker from "../src/index.js";

const env = { RESEND_API_KEY: "re_prueba", API_TOKEN: "clave-secreta", FROM_EMAIL: "Tienda <onboarding@resend.dev>" };
let llamadaAResend;

function peticion(metodo, ruta, cuerpo, clave) {
  return new Request("https://tienda-correos.test" + ruta, {
    method: metodo,
    headers: { "Content-Type": "application/json", ...(clave ? { "x-api-key": clave } : {}) },
    body: cuerpo === undefined ? undefined : typeof cuerpo === "string" ? cuerpo : JSON.stringify(cuerpo),
  });
}

function simularResend(status, respuesta) {
  globalThis.fetch = async (url, opciones) => {
    llamadaAResend = { url, opciones, cuerpo: JSON.parse(opciones.body) };
    return new Response(JSON.stringify(respuesta), { status });
  };
}

const correoValido = { to: "admin@correo.com", subject: "Nuevo pedido #1", html: "<p>Hola</p>", replyTo: "cliente@correo.com" };

beforeEach(() => {
  llamadaAResend = null;
  simularResend(200, { id: "email_123" });
});

test("GET responde que el Worker está funcionando", async () => {
  const respuesta = await worker.fetch(peticion("GET", "/"), env);
  assert.equal(respuesta.status, 200);
  assert.equal((await respuesta.json()).estado, "funcionando");
});

test("sin la clave x-api-key responde 401 y no llama a Resend", async () => {
  const respuesta = await worker.fetch(peticion("POST", "/enviar", correoValido), env);
  assert.equal(respuesta.status, 401);
  assert.equal(llamadaAResend, null);
});

test("con un destinatario inválido responde 400", async () => {
  const respuesta = await worker.fetch(peticion("POST", "/enviar", { ...correoValido, to: "malo" }, "clave-secreta"), env);
  assert.equal(respuesta.status, 400);
  assert.equal(llamadaAResend, null);
});

test("con un cuerpo que no es JSON responde 400", async () => {
  const respuesta = await worker.fetch(peticion("POST", "/enviar", "{esto no es json", "clave-secreta"), env);
  assert.equal(respuesta.status, 400);
});

test("sin asunto o sin contenido responde 400", async () => {
  const respuesta = await worker.fetch(peticion("POST", "/enviar", { to: "admin@correo.com" }, "clave-secreta"), env);
  assert.equal(respuesta.status, 400);
});

test("una ruta desconocida responde 404", async () => {
  const respuesta = await worker.fetch(peticion("POST", "/otra", correoValido, "clave-secreta"), env);
  assert.equal(respuesta.status, 404);
});

test("una petición correcta envía el correo por Resend y responde 200", async () => {
  const respuesta = await worker.fetch(peticion("POST", "/enviar", correoValido, "clave-secreta"), env);

  assert.equal(respuesta.status, 200);
  assert.deepEqual(await respuesta.json(), { ok: true, id: "email_123" });
  assert.equal(llamadaAResend.url, "https://api.resend.com/emails");
  assert.equal(llamadaAResend.opciones.headers.Authorization, "Bearer re_prueba");
  assert.deepEqual(llamadaAResend.cuerpo, {
    from: "Tienda <onboarding@resend.dev>",
    to: ["admin@correo.com"],
    subject: "Nuevo pedido #1",
    html: "<p>Hola</p>",
    reply_to: "cliente@correo.com",
  });
});

test("si Resend rechaza el correo responde 502 con su mensaje", async () => {
  simularResend(403, { message: "You can only send testing emails to your own email address" });

  const respuesta = await worker.fetch(peticion("POST", "/enviar", correoValido, "clave-secreta"), env);

  assert.equal(respuesta.status, 502);
  assert.match((await respuesta.json()).error, /own email address/);
});
