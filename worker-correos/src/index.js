/**
 * Worker de Cloudflare que envía correos con la API de Resend (HU-04).
 *
 * POST /enviar
 *   Cabecera: x-api-key: <API_TOKEN>
 *   Cuerpo:   { "to": "correo", "subject": "asunto", "html": "<p>...</p>", "replyTo": "opcional" }
 *
 * Secretos (se configuran con `npx wrangler secret put NOMBRE`):
 *   RESEND_API_KEY  clave de https://resend.com/api-keys
 *   API_TOKEN       clave inventada por ustedes; el backend la manda en x-api-key
 */

const CORS = {
  "Access-Control-Allow-Origin": "*",
  "Access-Control-Allow-Methods": "GET, POST, OPTIONS",
  "Access-Control-Allow-Headers": "Content-Type, x-api-key",
};

const CORREO_VALIDO = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;

function json(datos, status = 200) {
  return new Response(JSON.stringify(datos), {
    status,
    headers: { "Content-Type": "application/json; charset=utf-8", ...CORS },
  });
}

export default {
  async fetch(request, env) {
    const url = new URL(request.url);

    if (request.method === "OPTIONS") {
      return new Response(null, { status: 204, headers: CORS });
    }

    if (request.method === "GET") {
      return json({ servicio: "Worker de correos de la Tienda", estado: "funcionando", enviarA: "POST /enviar" });
    }

    if (request.method !== "POST" || (url.pathname !== "/enviar" && url.pathname !== "/")) {
      return json({ ok: false, error: "Ruta no encontrada. Use POST /enviar" }, 404);
    }

    // CA-04.4: solo quien conozca la clave puede enviar correos
    if (env.API_TOKEN && request.headers.get("x-api-key") !== env.API_TOKEN) {
      return json({ ok: false, error: "Clave x-api-key inválida" }, 401);
    }

    if (!env.RESEND_API_KEY) {
      return json({ ok: false, error: "Falta configurar el secreto RESEND_API_KEY" }, 500);
    }

    let datos;
    try {
      datos = await request.json();
    } catch {
      return json({ ok: false, error: "El cuerpo debe ser JSON" }, 400);
    }

    const { to, subject, html, replyTo } = datos ?? {};
    if (!to || !CORREO_VALIDO.test(to)) {
      return json({ ok: false, error: "El campo 'to' debe ser un correo válido" }, 400);
    }
    if (!subject || !html) {
      return json({ ok: false, error: "Faltan los campos 'subject' o 'html'" }, 400);
    }

    const correo = {
      from: env.FROM_EMAIL || "Tienda <onboarding@resend.dev>",
      to: [to],
      subject: String(subject).slice(0, 200),
      html: String(html),
    };
    if (replyTo && CORREO_VALIDO.test(replyTo)) {
      correo.reply_to = replyTo;
    }

    const respuesta = await fetch("https://api.resend.com/emails", {
      method: "POST",
      headers: {
        Authorization: `Bearer ${env.RESEND_API_KEY}`,
        "Content-Type": "application/json",
      },
      body: JSON.stringify(correo),
    });

    const resultado = await respuesta.json().catch(() => ({}));
    if (!respuesta.ok) {
      console.log("Resend rechazó el correo:", respuesta.status, JSON.stringify(resultado));
      return json({ ok: false, error: resultado.message || "Resend rechazó el correo" }, 502);
    }

    return json({ ok: true, id: resultado.id });
  },
};
