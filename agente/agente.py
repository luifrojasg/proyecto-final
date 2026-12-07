"""
Agente de IA de la tienda hecho con CrewAI + Gemini (HU-06).

Tiene 3 herramientas y todas consultan el backend por HTTP:
  1. consultar_inventario  -> GET /api/productos
  2. buscar_producto       -> GET /api/productos?buscar=
  3. consultar_ventas      -> GET /api/resumen y GET /api/pedidos

Prueba rápida en la consola:
    python agente.py "¿Qué productos tienen poco stock?"
"""
import os
import sys

# Silenciar telemetría y preguntas interactivas de CrewAI (deben ir antes del import)
os.environ.setdefault("CREWAI_DISABLE_TELEMETRY", "true")
os.environ.setdefault("OTEL_SDK_DISABLED", "true")
os.environ.setdefault("CREWAI_TRACING_ENABLED", "false")

from dotenv import load_dotenv  # noqa: E402

load_dotenv()

from crewai import LLM, Agent, Crew, Task  # noqa: E402
from crewai.tools import tool  # noqa: E402

import herramientas  # noqa: E402

MODELO_POR_DEFECTO = "gemini-3.5-flash-lite"


# ---------------------------------------------------------------- herramientas
@tool("consultar_inventario")
def consultar_inventario(criterio: str) -> str:
    """Consulta el inventario completo de la tienda: id, nombre, precio y stock de cada producto.
    Usa criterio='todos' para ver todos los productos o criterio='bajo' para ver solo los que tienen
    menos de 5 unidades."""
    return herramientas.inventario(criterio)


@tool("buscar_producto")
def buscar_producto(nombre: str) -> str:
    """Busca productos por nombre o parte del nombre (por ejemplo 'teclado' o 'monitor') y devuelve
    su precio, stock y descripción. Úsala cuando pregunten por un producto específico."""
    return herramientas.buscar(nombre)


@tool("consultar_ventas")
def consultar_ventas(cantidad_pedidos: int) -> str:
    """Consulta el total vendido, el número de pedidos, los productos con stock bajo y los últimos
    pedidos. cantidad_pedidos indica cuántos pedidos recientes mostrar (entre 1 y 20)."""
    return herramientas.ventas(cantidad_pedidos)


# ---------------------------------------------------------------- agente
def _crear_llm() -> LLM:
    api_key = os.getenv("GEMINI_API_KEY")
    if not api_key:
        raise RuntimeError("Falta la variable GEMINI_API_KEY")
    modelo = os.getenv("GEMINI_MODEL", MODELO_POR_DEFECTO).strip()
    if not modelo.startswith("gemini/"):
        modelo = "gemini/" + modelo
    # Sin temperature: los modelos Gemini 3.6+ ya no aceptan ese parámetro
    return LLM(model=modelo, api_key=api_key)


def responder(pregunta: str) -> str:
    asistente = Agent(
        role="Asistente de la Tienda",
        goal="Responder preguntas sobre productos, inventario y ventas usando los datos reales de la tienda.",
        backstory=(
            "Trabajas en una tienda de tecnología en Colombia. Tienes acceso al sistema de la tienda "
            "mediante herramientas. Nunca inventas productos, precios ni cifras: siempre consultas las "
            "herramientas antes de responder. Si una herramienta no encuentra nada, lo dices con claridad. "
            "Los precios están en pesos colombianos."
        ),
        tools=[consultar_inventario, buscar_producto, consultar_ventas],
        llm=_crear_llm(),
        allow_delegation=False,
        max_iter=5,
        verbose=False,
    )

    tarea = Task(
        description=(
            "Pregunta del usuario: {pregunta}\n\n"
            "Usa la herramienta adecuada para obtener los datos reales y responde la pregunta. "
            "Si la pregunta no tiene relación con la tienda, responde amablemente que solo puedes "
            "ayudar con productos, inventario y ventas."
        ),
        expected_output="Una respuesta corta y amable en español, con los datos reales consultados.",
        agent=asistente,
    )

    equipo = Crew(agents=[asistente], tasks=[tarea], verbose=False)
    resultado = equipo.kickoff(inputs={"pregunta": pregunta})
    return getattr(resultado, "raw", None) or str(resultado)


if __name__ == "__main__":
    pregunta = " ".join(sys.argv[1:]) or "¿Qué productos hay en la tienda?"
    print(responder(pregunta))
